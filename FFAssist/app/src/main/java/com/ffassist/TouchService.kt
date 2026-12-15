package com.ffassist

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent
import kotlin.math.hypot

class TouchService : AccessibilityService() {

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onServiceConnected() { inst = this }

    fun drag(fromX: Float, fromY: Float, dx: Float, dy: Float) {
        var mx = dx * FACTOR
        var my = dy * FACTOR
        val mag = hypot(mx, my)
        if (mag > MAX_STEP) {
            mx = mx / mag * MAX_STEP
            my = my / mag * MAX_STEP
        }
        val path = Path().apply {
            moveTo(fromX, fromY)
            lineTo(fromX + mx, fromY + my)
        }
        dispatchGesture(
            GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 18))
                .build(), null, null
        )
    }

    companion object {
        var inst: TouchService? = null
        @Volatile var FACTOR = 1.0f
        @Volatile var MAX_STEP = 90f
    }
}
