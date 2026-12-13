package com.airtouch.airos

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

/** Performs gestures after the user enables AirOS in Android Accessibility settings. */
class AirOSAccessibilityService : AccessibilityService() {
    override fun onServiceConnected() {
        super.onServiceConnected()
        activeService = this
    }

    override fun onDestroy() {
        if (activeService === this) activeService = null
        super.onDestroy()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit
    override fun onInterrupt() = Unit

    fun tap(x: Float, y: Float): Boolean {
        val path = Path().apply { moveTo(x, y) }
        return dispatchGesture(
            GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, 70))
                .build(), null, null
        )
    }

    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long = 300L): Boolean =
        dispatchPath(x1, y1, x2, y2, durationMs)

    /** Finger moves up through the centre of the display, scrolling content to later items. */
    fun scrollUp(): Boolean {
        val width = resources.displayMetrics.widthPixels.toFloat()
        val height = resources.displayMetrics.heightPixels.toFloat()
        val x = width * 0.50f
        return dispatchPath(x, height * 0.80f, x, height * 0.20f, 520L)
    }

    /** Finger moves down through the centre of the display, scrolling content to earlier items. */
    fun scrollDown(): Boolean {
        val width = resources.displayMetrics.widthPixels.toFloat()
        val height = resources.displayMetrics.heightPixels.toFloat()
        val x = width * 0.50f
        return dispatchPath(x, height * 0.20f, x, height * 0.80f, 520L)
    }

    private fun dispatchPath(
        x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long
    ): Boolean {
        val path = Path().apply {
            moveTo(x1, y1)
            lineTo(x2, y2)
        }
        return dispatchGesture(
            GestureDescription.Builder()
                .addStroke(GestureDescription.StrokeDescription(path, 0, durationMs.coerceIn(120L, 900L)))
                .build(), null, null
        )
    }

    companion object {
        @Volatile
        var activeService: AirOSAccessibilityService? = null
            private set
    }
}
