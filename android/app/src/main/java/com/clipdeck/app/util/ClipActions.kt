package com.clipdeck.app.util

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import android.os.PersistableBundle
import android.widget.Toast
import com.clipdeck.app.data.Clip
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

object ClipActions {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val main = Handler(Looper.getMainLooper())

    fun copy(context: Context, clip: Clip, paste: Boolean = false) {
        // Title holds the payload for links/URIs whose text and preview are empty;
        // falling back only to preview used to put an empty string on the clipboard.
        val full = clip.text?.takeIf { it.isNotBlank() }
            ?: clip.preview.takeIf { it.isNotBlank() }
            ?: clip.title
        if (full.isBlank()) {
            toast(context, "Nothing to copy")
            return
        }

        val data = ClipData.newPlainText(clip.title.ifBlank { "Clip" }, full)
        data.description.extras = PersistableBundle().apply { putLong("clipdeck_id", clip.id) }
        val written = runCatching {
            (context.getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager).setPrimaryClip(data)
        }
        if (written.isFailure) {
            toast(context, "Copy failed")
            return
        }

        if (!paste) {
            toast(context, "Copied")
            return
        }
        // Auto-paste needs root. Without it the copy already succeeded, so say so.
        scope.launch {
            val pasted = runCatching {
                Runtime.getRuntime().exec(arrayOf("su", "-c", "input keyevent 279")).waitFor() == 0
            }.getOrDefault(false)
            main.post { toast(context, if (pasted) "Copied · pasted" else "Copied") }
        }
    }

    fun share(context: Context, clip: Clip) {
        val body = clip.text?.takeIf { it.isNotBlank() } ?: clip.preview.ifBlank { clip.title }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, body)
        }
        runCatching { context.startActivity(Intent.createChooser(intent, "Share clip")) }
    }

    private fun toast(context: Context, message: String) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
    }
}
