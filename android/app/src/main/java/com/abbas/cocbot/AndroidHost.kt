package com.abbas.cocbot

import android.content.Context
import android.content.Intent

object AndroidHost {
    @Volatile private var appContext: Context? = null

    @JvmStatic fun initialize(context: Context) { appContext = context.applicationContext }
    @JvmStatic fun captureBytes(): ByteArray? = CaptureService.captureBytes()
    @JvmStatic fun frameWidth(): Int = CaptureService.frameWidth()
    @JvmStatic fun frameHeight(): Int = CaptureService.frameHeight()
    @JvmStatic fun tap(x: Double, y: Double, count: Int, delay: Double): Boolean =
        BotAccessibilityService.tap(x.toFloat(), y.toFloat(), count, (delay * 1000).toLong())
    @JvmStatic fun swipe(x1: Double, y1: Double, x2: Double, y2: Double, durationMs: Int): Boolean =
        BotAccessibilityService.swipe(x1.toFloat(), y1.toFloat(), x2.toFloat(), y2.toFloat(), durationMs.toLong())
    @JvmStatic fun pinch(direction: String, percent: Double): Boolean =
        BotAccessibilityService.pinch(direction, percent.toFloat())
    @JvmStatic fun launchGame(): Boolean {
        val context = appContext ?: return false
        val launch = context.packageManager.getLaunchIntentForPackage("com.supercell.clashofclans") ?: return false
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launch)
        return true
    }
    @JvmStatic fun isGameForeground(): Boolean =
        BotAccessibilityService.foregroundPackage == "com.supercell.clashofclans"
    @JvmStatic fun stopGame(): Boolean {
        // Android does not allow ordinary apps to force-stop another package.
        // Leave the game open; the user can stop the bot from this app.
        return true
    }
}
