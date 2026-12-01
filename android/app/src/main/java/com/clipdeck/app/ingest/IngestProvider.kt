package com.clipdeck.app.ingest

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.util.Log
import androidx.core.os.BundleCompat
import com.clipdeck.app.ClipdeckApplication
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.net.URI
import java.util.concurrent.TimeUnit
import kotlin.concurrent.thread
import kotlinx.coroutines.runBlocking

// Signature-guarded provider: android:permission=com.clipdeck.app.permission.INGEST (protectionLevel=signature).
// Only system_server (uid 1000) holds it. Never widen. docs/ARCHITECTURE.md sec 3.
class IngestProvider : ContentProvider() {

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle {
        val result = Bundle().apply { putBoolean(KEY_OK, false) }
        if (method != METHOD_INGEST) return result

        val app = context?.applicationContext as? ClipdeckApplication ?: return result
        val repository = app.container.clipRepository

        val sourcePackage = extras?.getString(KEY_SOURCE_PACKAGE)
        val self = extras?.getBoolean(KEY_SELF, false) ?: false
        val sensitive = extras?.getBoolean(KEY_SENSITIVE, false) ?: false
        val sourceId = extras?.getLong(KEY_SOURCE_ID, -1L)?.takeIf { it > 0 }
        val timestamp = extras?.getLong(KEY_TIMESTAMP, System.currentTimeMillis()) ?: System.currentTimeMillis()
        val items = extras?.let { BundleCompat.getParcelableArrayList(it, KEY_ITEMS, Bundle::class.java) }.orEmpty()

        try {
            runBlocking {
                for (item in items) {
                    val text = item.getString(KEY_TEXT).orEmpty()
                    val uriValue = item.getString(KEY_URI)
                    val mime = item.getString(KEY_MIME)
                    val htmlValue = item.getString(KEY_HTML)
                    val labelValue = extras?.getString(KEY_LABEL)
                    // The hook puts a descriptor on the item for file:// and large payloads.
                    val pfd = BundleCompat.getParcelable(item, KEY_PFD, ParcelFileDescriptor::class.java)
                    var imageBytes: ByteArray? = when {
                        // A copy made from inside Clipdeck only bumps its existing row.
                        sourceId != null -> null
                        pfd != null -> runCatching { ParcelFileDescriptor.AutoCloseInputStream(pfd).use { it.readImage() } }.getOrNull()
                        // mime is often null: system_server cannot ask a frozen provider for the type.
                        uriValue != null && (mime == null || mime.startsWith("image/")) -> readUri(uriValue)
                        else -> null
                    }
                    pfd?.let { runCatching { it.close() } }
                    // Only real images are kept; the bytes decide, not the reported type.
                    val bounds = imageBytes?.let { bytes ->
                        BitmapFactory.Options().apply {
                            inJustDecodeBounds = true
                            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, this)
                        }.takeIf { it.outWidth > 0 && it.outMimeType != null }
                    }
                    if (bounds == null) imageBytes = null
                    val title = if (bounds != null) {
                        "Image · ${bounds.outWidth}×${bounds.outHeight}"
                    } else {
                        text.lineSequence().firstOrNull().orEmpty().ifEmpty { uriValue.orEmpty() }.take(TITLE_MAX)
                    }
                    repository.ingest(
                        kind = if (bounds != null) TYPE_IMAGE else item.getString(KEY_TYPE, TYPE_TEXT) ?: TYPE_TEXT,
                        title = title,
                        preview = if (bounds != null) "" else text.take(PREVIEW_MAX),
                        fullText = text.ifEmpty { uriValue.orEmpty() },
                        sourcePackage = sourcePackage,
                        self = self,
                        sourceId = sourceId,
                        isSensitive = sensitive,
                        createdAt = timestamp,
                        html = htmlValue,
                        uri = uriValue,
                        mime = bounds?.outMimeType ?: mime,
                        label = labelValue,
                        sourceLabel = sourcePackage,
                        imageBytes = imageBytes,
                    )
                    if (!self) {
                        app.container.notifier.show(title.ifEmpty { uriValue.orEmpty() }, sourcePackage)
                    }
                }
            }
            result.putBoolean(KEY_OK, true)
        } catch (t: Throwable) {
            Log.e(TAG, "ingest failed", t)
            result.putString(KEY_ERROR, t.message)
        }
        return result
    }

    /**
     * Reads a copied content:// or file:// URI. The source app's grant never reaches us
     * (system_server may not issue it), so a refused read falls back to root.
     */
    private fun readUri(value: String): ByteArray? {
        val uri = Uri.parse(value)
        runCatching { context?.contentResolver?.openInputStream(uri)?.use { it.readImage() } }.getOrNull()?.let { return it }
        val command = rootReadCommand(value) ?: return null
        return runCatching {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            // A pending root prompt must not hold the capture queue: kill the read after the timeout.
            thread(isDaemon = true, name = "clipdeck-root-read") {
                if (!process.waitFor(ROOT_READ_TIMEOUT_S, TimeUnit.SECONDS)) process.destroyForcibly()
            }
            try {
                val bytes = process.inputStream.use { it.readImage() }
                if (process.waitFor(1, TimeUnit.SECONDS) && process.exitValue() == 0) bytes else null
            } finally {
                process.destroyForcibly()
            }
        }.getOrNull()
    }

    /**
     * Reads an image of at most [MAX_IMAGE_BYTES]. Once [SNIFF_BYTES] are in, a stream whose
     * header is not an image is dropped, so a copied PDF or video is never read in full.
     */
    private fun InputStream.readImage(): ByteArray? {
        val out = ByteArrayOutputStream()
        val buffer = ByteArray(64 * 1024)
        var sniffed = false
        while (true) {
            val n = read(buffer)
            if (n < 0) break
            out.write(buffer, 0, n)
            if (!sniffed && out.size() >= SNIFF_BYTES) {
                if (!isImage(out.toByteArray())) return null
                sniffed = true
            }
            if (out.size() > MAX_IMAGE_BYTES) return null
        }
        return out.toByteArray().takeIf { it.isNotEmpty() }
    }

    private fun isImage(head: ByteArray): Boolean = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
        BitmapFactory.decodeByteArray(head, 0, head.size, this)
    }.outWidth > 0

    override fun onCreate(): Boolean = true
    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    companion object {
        const val AUTHORITY = "com.clipdeck.app.ingest"
        const val METHOD_INGEST = "ingest"
        const val PERMISSION_INGEST = "com.clipdeck.app.permission.INGEST"
        const val TAG = "clipdeck"
        const val KEY_OK = "ok"
        const val KEY_ERROR = "error"
        const val KEY_SOURCE_PACKAGE = "sourcePackage"
        const val KEY_LABEL = "label"
        const val KEY_TIMESTAMP = "timestamp"
        const val KEY_SENSITIVE = "sensitive"
        const val KEY_SELF = "self"
        const val KEY_SOURCE_ID = "sourceId"
        const val KEY_ITEMS = "items"
        const val KEY_TYPE = "type"
        const val KEY_TEXT = "text"
        const val KEY_HTML = "html"
        const val KEY_URI = "uri"
        const val KEY_MIME = "mime"
        const val TYPE_TEXT = "text"
        const val TYPE_IMAGE = "image"
        const val KEY_PFD = "pfd"
        const val MAX_IMAGE_BYTES = 40 * 1024 * 1024
        // Covers a full JPEG EXIF block (max 64 KB) before the size marker.
        private const val SNIFF_BYTES = 128 * 1024
        private const val ROOT_READ_TIMEOUT_S = 5L

        // The URI comes from whatever app copied it, and lands in a root shell inside
        // single quotes: only characters that are inert there. Tested in IngestProviderTest.
        private val SHELL_SAFE = Regex("[A-Za-z0-9._~:/%=+,@-]+")

        /** The root shell command that reads [uri], or null when it is not safe to run. */
        internal fun rootReadCommand(uri: String): String? {
            val scheme = uri.substringBefore("://", "")
            val target = when (scheme) {
                "content" -> uri
                "file" -> runCatching { URI(uri).path }.getOrNull() ?: return null
                else -> return null
            }
            if (!SHELL_SAFE.matches(target)) return null
            return if (scheme == "content") "content read --uri '$target'" else "cat '$target'"
        }
        const val TITLE_MAX = 120
        const val PREVIEW_MAX = 500
    }
}
