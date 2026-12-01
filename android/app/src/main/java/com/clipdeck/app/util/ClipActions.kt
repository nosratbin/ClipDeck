package com.clipdeck.app.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.widget.Toast
import androidx.core.content.FileProvider
import com.clipdeck.app.data.Clip
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object ClipActions {
    /** Returns whether the clipboard was written. [quiet] skips the success toast only; failures always toast. */
    fun copy(context: Context, clip: Clip, quiet: Boolean = false): Boolean {
        // Title holds the payload for links/URIs whose text and preview are empty;
        // falling back only to preview used to put an empty string on the clipboard.
        val full = clip.text?.takeIf { it.isNotBlank() }
            ?: clip.preview.takeIf { it.isNotBlank() }
            ?: clip.title
        if (full.isBlank()) {
            toast(context, "Nothing to copy")
            return false
        }

        // Image clips go back as the stored picture, not as the original app's URI.
        val image = imageUri(context, clip)
        val data = if (image != null) {
            ClipData.newUri(context.contentResolver, clip.title.ifBlank { "Image" }, image)
        } else {
            ClipData.newPlainText(clip.title.ifBlank { "Clip" }, full)
        }
        data.description.extras = PersistableBundle().apply { putLong("clipdeck_id", clip.id) }
        val written = runCatching {
            (context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(data)
        }
        if (written.isFailure) {
            toast(context, "Copy failed")
            return false
        }

        // No paste here: Clipdeck is on screen, so a paste key would land in Clipdeck itself.
        if (!quiet) toast(context, "Copied")
        return true
    }

    /**
     * Bubble flow (PRD G5): call after [copy] and after sending Clipdeck to the back.
     * Waits for the previous app to regain focus, then injects Paste with root.
     */
    fun pasteIntoPreviousApp(context: Context) {
        val app = context.applicationContext
        scope.launch {
            delay(PASTE_FOCUS_DELAY_MS)
            val pasted = runCatching {
                Runtime.getRuntime().exec(arrayOf("su", "-c", "input keyevent 279")).waitFor() == 0
            }.getOrDefault(false)
            // The copy already succeeded; say so either way, never fail silently (PRD risks table).
            main.post { toast(app, if (pasted) "Pasted" else "Copied · paste it yourself") }
        }
    }

    private val scope = CoroutineScope(Dispatchers.IO)
    private val main = Handler(Looper.getMainLooper())
    private const val PASTE_FOCUS_DELAY_MS = 400L

    fun share(context: Context, clip: Clip) {
        val image = imageUri(context, clip)
        val intent = Intent(Intent.ACTION_SEND).apply {
            if (image != null) {
                type = clip.mime ?: "image/*"
                putExtra(Intent.EXTRA_STREAM, image)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } else {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, clip.text?.takeIf { it.isNotBlank() } ?: clip.preview.ifBlank { clip.title })
            }
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Share clip")) }
    }

    private fun imageUri(context: Context, clip: Clip): Uri? = clip.imagePath
        ?.let(::File)
        ?.takeIf { it.exists() }
        ?.let { runCatching { FileProvider.getUriForFile(context, "${context.packageName}.files", it) }.getOrNull() }

    private fun toast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
