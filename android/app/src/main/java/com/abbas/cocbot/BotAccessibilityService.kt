package com.abbas.cocbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import android.os.Build
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class BotAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() { instance = null }

    fun gesture(points: List<Pair<Float, Float>>, durationMs: Long = 120L): Boolean {
        if (points.isEmpty()) return false
        val path = Path().apply {
            moveTo(points.first().first * resources.displayMetrics.widthPixels,
                   points.first().second * resources.displayMetrics.heightPixels)
            for (p in points.drop(1)) lineTo(p.first * resources.displayMetrics.widthPixels, p.second * resources.displayMetrics.heightPixels)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs.coerceAtLeast(1))
        val builder = GestureDescription.Builder().addStroke(stroke).build()
        val latch = CountDownLatch(1)
        var result = false
        val callback = object : GestureResultCallback() {
            override fun onCompleted(description: GestureDescription?) { result = true; latch.countDown() }
            override fun onCancelled(description: GestureDescription?) { latch.countDown() }
        }
        dispatchGesture(builder, callback, null)
        latch.await(durationMs + 1500, TimeUnit.MILLISECONDS)
        return result
    }

    companion object {
        @Volatile var instance: BotAccessibilityService? = null
        @JvmStatic fun tap(x: Float, y: Float, count: Int, delayMs: Long): Boolean {
            val svc = instance ?: return false
            var ok = true
            repeat(count.coerceIn(1, 10)) {
                ok = svc.gesture(listOf(x to y), 80)
                if (delayMs > 0) Thread.sleep(delayMs.coerceAtMost(1000))
            }
            return ok
        }
        @JvmStatic fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, duration: Long): Boolean =
            instance?.gesture(listOf(x1 to y1, x2 to y2), duration) ?: false
    }
}
