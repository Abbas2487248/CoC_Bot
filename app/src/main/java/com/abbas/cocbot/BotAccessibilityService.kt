package com.abbas.cocbot

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * Initial Android integration point.
 * No game automation is performed in this prototype.
 * Any future actions must remain user-enabled and respect the game's rules.
 */
class BotAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit
}
