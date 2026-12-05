package com.abbas.cocbot

import android.app.*
import android.content.Intent
import android.os.IBinder
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import kotlinx.coroutines.*
import java.util.concurrent.atomic.AtomicBoolean

class BotRunnerService : Service() {
    private val running = AtomicBoolean(false)
    private var job: Job? = null
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val channel = "coc_bot"
        getSystemService(NotificationManager::class.java).createNotificationChannel(
            NotificationChannel(channel, "CoC Bot", NotificationManager.IMPORTANCE_LOW))
        startForeground(23, Notification.Builder(this, channel).setContentTitle("CoC Bot")
            .setContentText("Original Python bot is running").setSmallIcon(android.R.drawable.ic_media_play).build())
        if (running.compareAndSet(false, true)) {
            job = scope.launch {
                try {
                    if (!Python.isStarted()) Python.start(AndroidPlatform(this@BotRunnerService))
                    val py = Python.getInstance()
                    py.getModule("android_runtime").callAttr("run")
                } catch (e: Exception) {
                    android.util.Log.e("CoCBot", "Python bot failed", e)
                } finally { running.set(false); stopSelf() }
            }
        }
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        job?.cancel()
        scope.cancel()
        running.set(false)
        super.onDestroy()
    }
}
