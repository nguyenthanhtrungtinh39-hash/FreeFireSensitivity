package com.ffassist

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.WindowManager
import kotlin.concurrent.thread

class CaptureService : Service() {

    private var display: VirtualDisplay? = null
    private var reader: ImageReader? = null
    private var overlay: OverlayView? = null
    private var running = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val code = intent?.getIntExtra(EXTRA_CODE, 0) ?: return START_NOT_STICKY
        val data = intent.getParcelableExtra<Intent>(EXTRA_DATA) ?: return START_NOT_STICKY
        startForeground(NOTIF_ID, buildNotification())

        val manager = getSystemService(MediaProjectionManager::class.java)
        val projection: MediaProjection = manager.getMediaProjection(code, data)

        val displayManager = getSystemService(DisplayManager::class.java)
        val metrics = displayManager.displays[0]
        val w = metrics.width / SCALE
        val h = metrics.height / SCALE
        val dpi = resources.displayMetrics.densityDpi

        reader = ImageReader.newInstance(w, h, PixelFormat.RGBA_8888, 2)
        display = projection.createVirtualDisplay(
            "ffassist", w, h, dpi,
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader!!.surface, null, null
        )

        showOverlay()
        running = true
        startLoop(w, h)
        return START_STICKY
    }

    private fun startLoop(w: Int, h: Int) {
        thread(name = "ffassist-loop") {
            val frame = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
            while (running) {
                val image = try { reader?.acquireLatestImage() } catch (t: Throwable) { null }
                if (image == null) {
                    Thread.sleep(8)
                    continue
                }
                try {
                    val buffer = image.planes[0].buffer
                    buffer.rewind()
                    frame.copyPixelsFromBuffer(buffer)
                    if (OverlayView.enabled && GateEngine.isFiring(frame)) {
                        val delta = AimEngine.find(frame, w / 2, h / 2)
                        if (delta != null) {
                            TouchService.inst?.drag(
                                w / 2f, h / 2f,
                                delta.first * SCALE, delta.second * SCALE
                            )
                        }
                    }
                } catch (_: Throwable) {
                } finally {
                    image.close()
                }
                Thread.sleep(16)
            }
        }
    }

    private fun showOverlay() {
        if (overlay != null) return
        if (!android.provider.Settings.canDrawOverlays(this)) return
        val wm = getSystemService(WindowManager::class.java)
        val view = OverlayView(this)
        val lp = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        wm.addView(view, lp)
        overlay = view
    }

    private fun hideOverlay() {
        val view = overlay ?: return
        getSystemService(WindowManager::class.java).removeView(view)
        overlay = null
    }

    private fun buildNotification(): Notification {
        val nm = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            nm.createNotificationChannel(
                NotificationChannel(CHANNEL, "FF Assist", NotificationManager.IMPORTANCE_LOW)
            )
        }
        return Notification.Builder(this, CHANNEL)
            .setContentTitle("FF Assist dang chay")
            .setSmallIcon(android.R.drawable.ic_menu_camera)
            .build()
    }

    override fun onDestroy() {
        running = false
        hideOverlay()
        display?.release()
        display = null
        reader?.close()
        reader = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_CODE = "code"
        const val EXTRA_DATA = "data"
        private const val CHANNEL = "ffassist"
        private const val NOTIF_ID = 1
        private const val SCALE = 3
    }
}
