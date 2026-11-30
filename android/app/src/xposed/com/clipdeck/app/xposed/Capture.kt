package com.clipdeck.app.xposed

import android.content.ClipData
import android.content.ClipDescription
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import android.os.Process
import android.util.Log
import java.util.concurrent.ArrayBlockingQueue
import java.util.concurrent.RejectedExecutionHandler
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.TimeUnit

// Called in system_server. Never blocks. runCatching everywhere. docs/ARCHITECTURE.md sec 2.
object Capture {
    private const val AUTHORITY = "com.clipdeck.app.ingest"
    private const val SELF_PACKAGE = "com.clipdeck.app"
    private const val QUEUE_CAPACITY = 128
    private const val TAG = "clipdeck"
    private const val SOURCE_ID_KEY = "clipdeck_id"
    private const val MAX_BINDER_BYTES = 1_000_000L

    private val captureQueue = ArrayBlockingQueue<Runnable>(QUEUE_CAPACITY)
    private val worker = ThreadPoolExecutor(
        1,
        1,
        0L,
        TimeUnit.MILLISECONDS,
        captureQueue,
        { r -> Thread(r, "clipdeck-capture").apply { isDaemon = true } },
        RejectedExecutionHandler { r, ex ->
            if (!ex.isShutdown) {
                ex.queue.poll()
                runCatching { ex.execute(r) }.onFailure { Log.w(TAG, "capture rejected", it) }
            }
        },
    )

    fun enqueue(clip: ClipData, callingUid: Int, packageHint: String?) {
        // Never block system_server: the bounded queue rejects with a log, not an exception.
        val task = Runnable { runCatching { deliver(clip, callingUid, packageHint) } }
        runCatching { worker.execute(task) }
    }

    private fun deliver(clip: ClipData, callingUid: Int, packageHint: String?) {
        val context = systemContext() ?: run {
            Log.e(TAG, "no system context")
            return
        }
        val resolver: ContentResolver = context.contentResolver
        val sourcePackage = packageHint ?: packageNameForUid(context, callingUid)
        val self = sourcePackage == SELF_PACKAGE
        val sourceId = clip.description?.extras?.getLong(SOURCE_ID_KEY, -1L)?.takeIf { it > 0 }
        val sensitive = isSensitive(clip)

        val items = ArrayList<Bundle>()
        val n = clip.itemCount
        for (i in 0 until n) {
            val item = clip.getItemAt(i) ?: continue
            items.add(itemBundle(context, item))
        }
        if (items.isEmpty()) {
            Log.w(TAG, "empty clip items")
            return
        }

        val extras = Bundle().apply {
            putString("sourcePackage", sourcePackage)
            putString("label", clip.description?.label?.toString())
            putLong("timestamp", System.currentTimeMillis())
            putBoolean("sensitive", sensitive)
            putBoolean("self", self)
            if (sourceId != null) putLong("sourceId", sourceId)
            putParcelableArrayList("items", items)
        }
        val reply = runCatching {
            resolver.call(Uri.parse("content://$AUTHORITY"), "ingest", null, extras)
        }
        Log.d(TAG, "ingest reply=$reply ok=${reply.getOrNull()?.getBoolean("ok")}")
    }

    private fun itemBundle(context: Context, item: ClipData.Item): Bundle {
        val bundle = Bundle()
        val text = item.text?.toString() ?: item.htmlText?.toString() ?: item.intent?.let { it.toUri(Intent.URI_INTENT_SCHEME) }
        val uri = item.uri
        bundle.putString("type", typeOf(item))
        bundle.putString("text", text.orEmpty())
        bundle.putString("html", item.htmlText?.toString())
        if (uri != null) {
            runCatching {
                context.grantUriPermission(SELF_PACKAGE, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            bundle.putString("uri", uri.toString())
            val isFile = uri.scheme == "file"
            val size = runCatching {
                context.contentResolver.openFileDescriptor(uri, "r")?.use { it.statSize }
            }.getOrNull() ?: 0
            // file:// or large payload: pass a descriptor, never push bytes through the binder.
            if (isFile || size > MAX_BINDER_BYTES) {
                runCatching {
                    context.contentResolver.openFileDescriptor(uri, "r")?.let { bundle.putParcelable("pfd", it) }
                }
            }
        }
        bundle.putString("mime", mimeOf(context, uri))
        return bundle
    }

    private fun typeOf(item: ClipData.Item): String = when {
        item.uri != null -> "uri"
        item.intent != null -> "intent"
        item.htmlText != null -> "html"
        else -> "text"
    }

    private fun mimeOf(context: Context, uri: Uri?): String? =
        runCatching { uri?.let { context.contentResolver.getType(it) } }.getOrNull()

    private fun isSensitive(clip: ClipData): Boolean {
        val extras = clip.description?.extras ?: return false
        return extras.getBoolean(ClipDescription.EXTRA_IS_SENSITIVE) ||
            extras.getBoolean("android.content.extra.IS_SENSITIVE")
    }

    private fun packageNameForUid(context: Context, uid: Int): String? = runCatching {
        if (uid == Process.SYSTEM_UID) "android"
        else context.packageManager.getNameForUid(uid)
    }.getOrNull()

    private fun systemContext(): Context? = runCatching {
        val activityThreadClass = Class.forName("android.app.ActivityThread")
        val app = activityThreadClass.getMethod("currentApplication").invoke(null) as? Context
        if (app != null) return@runCatching app
        // system_server has no app Context; use the system context from the thread.
        val thread = activityThreadClass.getMethod("currentActivityThread").invoke(null)
        thread.javaClass.getMethod("getSystemContext").invoke(thread) as? Context
    }.getOrNull()

    fun callingUid(): Int = Binder.getCallingUid()
}
