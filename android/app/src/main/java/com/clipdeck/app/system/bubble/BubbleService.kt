package com.clipdeck.app.system.bubble

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.ImageButton
import android.widget.Toast
import androidx.core.app.NotificationCompat
import com.clipdeck.app.ClipdeckApplication
import com.clipdeck.app.MainActivity
import com.clipdeck.app.R
import kotlin.math.abs

class BubbleService : Service() {
    private var bubble: ImageButton? = null
    private var params: WindowManager.LayoutParams? = null
    private val manager by lazy { getSystemService(WindowManager::class.java) }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        // A sticky restart must not resurrect a bubble the user turned off.
        val enabled = runCatching { (application as ClipdeckApplication).container.settingsStore.bubbleEnabled }.getOrDefault(false)
        if (!enabled || !Settings.canDrawOverlays(this)) {
            stopSelf()
            return START_NOT_STICKY
        }
        startForeground(NOTIFICATION_ID, notification())
        addBubble()
        return START_STICKY
    }

    private fun addBubble() {
        if (bubble != null) return
        val size = bubbleSize()
        val p = WindowManager.LayoutParams(
            size,
            size,
            overlayType(),
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 220
        }
        val button = ImageButton(this).apply {
            setImageResource(R.drawable.ic_launcher_foreground)
            imageTintList = null
            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
            setBackgroundResource(R.drawable.bubble_background)
            val pad = (resources.displayMetrics.density * 4).toInt()
            setPadding(pad, pad, pad, pad)
            alpha = 1f
            imageAlpha = 255
            setOnTouchListener { view, event -> handleTouch(view, event, p) }
        }
        runCatching {
            manager.addView(button, p)
            params = p
            bubble = button
        }.onFailure {
            Toast.makeText(this, "Bubble could not start", Toast.LENGTH_SHORT).show()
            stopSelf()
        }
    }

    private var downX = 0f
    private var downY = 0f
    private var startX = 0
    private var startY = 0
    private var moved = false

    private fun handleTouch(view: android.view.View, event: MotionEvent, p: WindowManager.LayoutParams): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.rawX
                downY = event.rawY
                startX = p.x
                startY = p.y
                moved = false
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - downX).toInt()
                val dy = (event.rawY - downY).toInt()
                if (abs(dx) > 8 || abs(dy) > 8) moved = true
                if (moved) {
                    p.x = startX + dx
                    p.y = startY + dy
                    runCatching { manager.updateViewLayout(view, p) }
                }
            }
            MotionEvent.ACTION_UP -> {
                if (!moved) {
                    openQuickSheet()
                } else {
                    val width = resources.displayMetrics.widthPixels
                    p.x = if (p.x + bubbleSize() / 2 < width / 2) 0 else width - bubbleSize()
                    runCatching { manager.updateViewLayout(view, p) }
                }
            }
        }
        return true
    }

    private fun openQuickSheet() {
        val intent = Intent(this, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
            putExtra(MainActivity.EXTRA_QUICK, true)
        }
        runCatching { startActivity(intent) }
    }

    private fun overlayType(): Int =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

    private fun bubbleSize(): Int = (resources.displayMetrics.density * 48).toInt()

    private fun notification() = NotificationCompat.Builder(this, CHANNEL)
        .setSmallIcon(R.drawable.ic_launcher_monochrome)
        .setContentTitle("Clipdeck bubble")
        .setContentText("Tap for recent clips")
        .setContentIntent(PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), PendingIntent.FLAG_IMMUTABLE))
        .setPriority(NotificationCompat.PRIORITY_LOW)
        .build()

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            getSystemService(NotificationManager::class.java).createNotificationChannel(
                NotificationChannel(CHANNEL, "Clipdeck bubble", NotificationManager.IMPORTANCE_LOW),
            )
        }
    }

    override fun onDestroy() {
        bubble?.let { runCatching { manager.removeView(it) } }
        bubble = null
        params = null
        super.onDestroy()
    }

    companion object {
        const val ACTION_STOP = "com.clipdeck.app.bubble.STOP"
        private const val CHANNEL = "clipdeck_bubble"
        private const val NOTIFICATION_ID = 2
    }
}
