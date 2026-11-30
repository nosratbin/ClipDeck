package com.clipdeck.app.ingest

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.net.Uri
import android.os.Bundle
import android.util.Log
import androidx.core.os.BundleCompat
import com.clipdeck.app.ClipdeckApplication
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
                    var imageBytes: ByteArray? = null
                    val pfd = extras?.let { BundleCompat.getParcelable(it, "pfd", android.os.ParcelFileDescriptor::class.java) }
                    if (pfd != null) {
                        imageBytes = runCatching { java.io.FileInputStream(pfd.fileDescriptor).use { it.readBytes() } }.getOrNull()
                        pfd.close()
                    } else if (mime?.startsWith("image/") == true && uriValue != null) {
                        imageBytes = runCatching {
                            context?.contentResolver?.openInputStream(Uri.parse(uriValue))?.use { it.readBytes() }
                        }.getOrNull()
                    }
                    val title = text.lineSequence().firstOrNull().orEmpty().ifEmpty { uriValue.orEmpty() }.take(TITLE_MAX)
                    repository.ingest(
                        kind = item.getString(KEY_TYPE, TYPE_TEXT) ?: TYPE_TEXT,
                        title = title,
                        preview = text.take(PREVIEW_MAX),
                        fullText = text.ifEmpty { uriValue.orEmpty() },
                        sourcePackage = sourcePackage,
                        self = self,
                        sourceId = sourceId,
                        isSensitive = sensitive,
                        createdAt = timestamp,
                        html = htmlValue,
                        uri = uriValue,
                        mime = mime,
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
        const val TITLE_MAX = 120
        const val PREVIEW_MAX = 500
    }
}
