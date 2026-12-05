package com.abbas.cocbot

import android.content.Intent
import android.net.Uri
import android.content.Context
import android.content.pm.PackageManager

object AndroidHost {
    @JvmStatic fun captureBytes(): ByteArray? = CaptureService.captureBytes()
    @JvmStatic fun frameWidth(): Int = CaptureService.frameWidth()
    @JvmStatic fun frameHeight(): Int = CaptureService.frameHeight()
    @JvmStatic fun tap(x: Double, y: Double, count: Int, delay: Double): Boolean =
        BotAccessibilityService.tap(x.toFloat(), y.toFloat(), count, (delay * 1000).toLong())
    @JvmStatic fun swipe(x1: Double, y1: Double, x2: Double, y2: Double, durationMs: Int): Boolean =
        BotAccessibilityService.swipe(x1.toFloat(), y1.toFloat(), x2.toFloat(), y2.toFloat(), durationMs.toLong())
    @JvmStatic fun launchGame(context: Context): Boolean {
        val i = context.packageManager.getLaunchIntentForPackage("com.supercell.clashofclans") ?: return false
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(i)
        return true
    }
}
