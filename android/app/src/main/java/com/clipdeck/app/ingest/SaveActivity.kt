package com.clipdeck.app.ingest

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.core.content.IntentCompat
import com.clipdeck.app.ClipdeckApplication
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * No-UI entry for "Share → Clipdeck" and the text-selection "Save to Clipdeck".
 * Works without root. Saves, toasts, finishes.
 */
class SaveActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val clip = clipOf(intent)
        if (clip == null) {
            finish()
            return
        }
        val app = application as ClipdeckApplication
        val source = referrer?.host?.takeIf { it != packageName }
        // Read the shared URI grant before finishing; the activity's grant ends with it.
        scope.launch {
            val ok = runCatching {
                LocalCapture.save(applicationContext, app.container.clipRepository, clip, source, explicit = true)
            }.getOrDefault(false)
            withContext(Dispatchers.Main) {
                Toast.makeText(applicationContext, if (ok) "Saved to Clipdeck" else "Nothing to save", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun clipOf(intent: Intent): ClipData? {
        val text = when (intent.action) {
            Intent.ACTION_PROCESS_TEXT -> intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)
            Intent.ACTION_SEND -> intent.getCharSequenceExtra(Intent.EXTRA_TEXT)
            else -> return null
        }
        val stream = if (intent.action == Intent.ACTION_SEND) {
            IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            null
        }
        return when {
            stream != null -> ClipData.newUri(contentResolver, "Shared", stream)
            !text.isNullOrBlank() -> ClipData.newPlainText(intent.getStringExtra(Intent.EXTRA_SUBJECT) ?: "Shared", text)
            else -> null
        }
    }

    private companion object {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }
}
