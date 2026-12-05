package com.abbas.cocbot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class BotAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() { instance = this }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        foregroundPackage = event?.packageName?.toString()
    }
    override fun onInterrupt() { instance = null }

    fun gesture(points: List<Pair<Float, Float>>, durationMs: Long = 120L): Boolean {
        if (points.isEmpty()) return false
        val path = Path().apply {
            moveTo(points.first().first * resources.displayMetrics.widthPixels,
                   points.first().second * resources.displayMetrics.heightPixels)
            for (p in points.drop(1)) lineTo(p.first * resources.displayMetrics.widthPixels, p.second * resources.displayMetrics.heightPixels)
        }
        val stroke = GestureDescription.StrokeDescription(path, 0, durationMs.coerceAtLeast(1))
        return dispatchAndWait(GestureDescription.Builder().addStroke(stroke).build(), durationMs)
    }

    fun pinch(direction: String, percent: Float): Boolean {
        val w = resources.displayMetrics.widthPixels.toFloat()
        val h = resources.displayMetrics.heightPixels.toFloat()
        val cx = w * 0.5f
        val cy = h * 0.5f
        val distance = (minOf(w, h) * 0.18f * percent.coerceIn(0.2f, 2.0f))
        val outward = direction != "in"
        val start = if (outward) distance * 0.35f else distance
        val end = if (outward) distance else distance * 0.35f
        fun line(a: Float, b: Float): Path = Path().apply {
            moveTo(cx - a, cy); lineTo(cx - b, cy)
        }
        val first = GestureDescription.StrokeDescription(line(start, end), 0, 350)
        val secondPath = Path().apply { moveTo(cx + start, cy); lineTo(cx + end, cy) }
        val second = GestureDescription.StrokeDescription(secondPath, 0, 350)
        return dispatchAndWait(GestureDescription.Builder().addStroke(first).addStroke(second).build(), 350)
    }

    private fun dispatchAndWait(description: GestureDescription, durationMs: Long): Boolean {
        val latch = CountDownLatch(1)
        var result = false
        val callback = object : GestureResultCallback() {
            override fun onCompleted(description: GestureDescription?) { result = true; latch.countDown() }
            override fun onCancelled(description: GestureDescription?) { latch.countDown() }
        }
        dispatchGesture(description, callback, null)
        latch.await(durationMs + 1500, TimeUnit.MILLISECONDS)
        return result
    }

    companion object {
        @Volatile var instance: BotAccessibilityService? = null
        @Volatile var foregroundPackage: String? = null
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
        @JvmStatic fun pinch(direction: String, percent: Float): Boolean =
            instance?.pinch(direction, percent) ?: false
    }
}
