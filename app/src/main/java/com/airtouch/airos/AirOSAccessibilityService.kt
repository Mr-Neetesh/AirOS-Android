package com.airtouch.airos

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.view.accessibility.AccessibilityEvent

/**
 * Performs explicit gesture dispatch after the user enables AirOS in Android Settings.
 * Android and the foreground target app still enforce their normal security restrictions.
 */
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
                .build(),
            null,
            null
        )
    }

    fun swipe(x1: Float, y1: Float, x2: Float, y2: Float, durationMs: Long = 300L): Boolean {
        return dispatchPath(x1, y1, x2, y2, durationMs)
    }

    /** Scroll the active app's content upward to reveal items further down. */
    fun scrollUp(x: Float): Boolean {
        val height = resources.displayMetrics.heightPixels.toFloat()
        val safeX = x.coerceIn(1f, resources.displayMetrics.widthPixels - 1f)
        return dispatchPath(safeX, height * 0.76f, safeX, height * 0.27f, 480L)
    }

    /** Scroll the active app's content downward to reveal items further up. */
    fun scrollDown(x: Float): Boolean {
        val height = resources.displayMetrics.heightPixels.toFloat()
        val safeX = x.coerceIn(1f, resources.displayMetrics.widthPixels - 1f)
        return dispatchPath(safeX, height * 0.27f, safeX, height * 0.76f, 480L)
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
                .addStroke(
                    GestureDescription.StrokeDescription(
                        path, 0, durationMs.coerceIn(120L, 900L)
                    )
                )
                .build(),
            null,
            null
        )
    }

    companion object {
        @Volatile
        var activeService: AirOSAccessibilityService? = null
            private set
    }
}
