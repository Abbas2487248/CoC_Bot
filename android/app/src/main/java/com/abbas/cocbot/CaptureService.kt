package com.abbas.cocbot

import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.Image
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.IBinder
import android.util.DisplayMetrics
import android.view.WindowManager
import java.nio.ByteBuffer
import java.util.concurrent.atomic.AtomicReference

class CaptureService : Service() {
    private var projection: MediaProjection? = null
    private var display: VirtualDisplay? = null
    private var reader: ImageReader? = null
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        createNotification()
        val code = intent?.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED) ?: Activity.RESULT_CANCELED
        val data = intent?.getParcelableExtra<Intent>(EXTRA_DATA)
        if (data != null && code == Activity.RESULT_OK && projection == null) {
            val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            projection = mgr.getMediaProjection(code, data)
            val metrics = DisplayMetrics()
            @Suppress("DEPRECATION")
            (getSystemService(WINDOW_SERVICE) as WindowManager).defaultDisplay.getRealMetrics(metrics)
            width = metrics.widthPixels
            height = metrics.heightPixels
            reader = ImageReader.newInstance(width, height, android.graphics.PixelFormat.RGBA_8888, 2)
            display = projection?.createVirtualDisplay("CoCBotCapture", width, height, metrics.densityDpi,
                DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR, reader?.surface, null, null)
            active = this
        }
        return START_NOT_STICKY
    }

    private fun createNotification() {
        val channel = "coc_capture"
        val nm = getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(channel, "CoC Bot capture", NotificationManager.IMPORTANCE_LOW))
        val n = Notification.Builder(this, channel).setContentTitle("CoC Bot")
            .setContentText("Screen capture is active").setSmallIcon(android.R.drawable.ic_menu_view).build()
        startForeground(22, n, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION)
    }

    fun latestRgb(): ByteArray? {
        val image = reader?.acquireLatestImage() ?: return null
        image.use {
            val plane = it.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val paddedWidth = rowStride / pixelStride
            val pixels = ByteArray(paddedWidth * height * 3)
            val rgba = ByteArray(buffer.remaining())
            buffer.get(rgba)
            var out = 0
            for (y in 0 until height) for (x in 0 until width) {
                val i = y * rowStride + x * pixelStride
                pixels[out++] = rgba[i]
                pixels[out++] = rgba[i + 1]
                pixels[out++] = rgba[i + 2]
            }
            return pixels.copyOf(width * height * 3)
        }
    }

    override fun onDestroy() {
        active = null
        display?.release(); reader?.close(); projection?.stop()
        super.onDestroy()
    }

    companion object {
        const val EXTRA_RESULT_CODE = "result_code"
        const val EXTRA_DATA = "projection_data"
        @Volatile var active: CaptureService? = null
        @Volatile var width: Int = 0
        @Volatile var height: Int = 0
        fun isReady() = active != null
        @JvmStatic fun captureBytes(): ByteArray? = active?.latestRgb()
        @JvmStatic fun frameWidth() = width
        @JvmStatic fun frameHeight() = height
    }
}
