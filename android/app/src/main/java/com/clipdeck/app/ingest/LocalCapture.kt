package com.clipdeck.app.ingest

import android.content.ClipData
import android.content.ClipDescription
import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import com.clipdeck.app.data.ClipRepository
import java.io.ByteArrayOutputStream

/**
 * Non-root capture: saves clipboard content the app may read itself (while focused,
 * from the share sheet, or from the text-selection menu). Rooted phones also get the
 * system_server hook; nothing here runs in the background.
 */
object LocalCapture {

    /**
     * Saves [clip] unless its text is already in history.
     * [explicit] (share / "Save to Clipdeck"): an existing clip moves to the top.
     * Otherwise (read on focus): an existing clip is left alone, so the hook's row keeps its place.
     * Returns true if something was saved or moved.
     */
    suspend fun save(
        context: Context,
        repository: ClipRepository,
        clip: ClipData,
        sourcePackage: String?,
        explicit: Boolean,
    ): Boolean {
        val extras = clip.description?.extras
        val sensitive = extras?.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE) == true ||
            extras?.getBoolean("android.content.extra.IS_SENSITIVE") == true
        var saved = false
        for (i in 0 until clip.itemCount) {
            val item = clip.getItemAt(i) ?: continue
            val uri = item.uri
            val text = item.text?.toString()
                ?: item.htmlText?.toString()
                ?: item.intent?.toUri(Intent.URI_INTENT_SCHEME)
                ?: ""
            val key = text.ifEmpty { uri?.toString().orEmpty() }
            if (key.isBlank()) continue
            if (explicit && repository.bumpText(key)) {
                saved = true
                continue
            }
            if (repository.hasText(key)) continue

            val image = uri?.let { readImage(context, it) }
            val bounds = image?.let { bytes ->
                BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, this)
                }.takeIf { it.outWidth > 0 && it.outMimeType != null }
            }
            val kind = when {
                bounds != null -> IngestProvider.TYPE_IMAGE
                uri != null -> "uri"
                item.intent != null -> "intent"
                item.htmlText != null -> "html"
                else -> IngestProvider.TYPE_TEXT
            }
            val title = if (bounds != null) {
                "Image · ${bounds.outWidth}×${bounds.outHeight}"
            } else {
                key.lineSequence().firstOrNull().orEmpty().take(IngestProvider.TITLE_MAX)
            }
            repository.ingest(
                kind = kind,
                title = title,
                preview = if (bounds != null) "" else text.take(IngestProvider.PREVIEW_MAX),
                fullText = key,
                sourcePackage = sourcePackage,
                isSensitive = sensitive,
                html = item.htmlText?.toString(),
                uri = uri?.toString(),
                mime = bounds?.outMimeType ?: uri?.let { runCatching { context.contentResolver.getType(it) }.getOrNull() },
                label = clip.description?.label?.toString(),
                sourceLabel = sourcePackage,
                imageBytes = if (bounds != null) image else null,
            )
            saved = true
        }
        return saved
    }

    /** Reads at most [IngestProvider.MAX_IMAGE_BYTES]; anything bigger or unreadable is skipped. */
    private fun readImage(context: Context, uri: Uri): ByteArray? = runCatching {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val n = input.read(buffer)
                if (n < 0) break
                out.write(buffer, 0, n)
                if (out.size() > IngestProvider.MAX_IMAGE_BYTES) return null
            }
            out.toByteArray()
        }
    }.getOrNull()
}
