package com.airtouch.airos
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View
class PointerOverlayView(context: Context) : View(context) {
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF00E5C3.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF00E5C3.toInt()
        style = Paint.Style.FILL
    }
    private var pointX = -1f
    private var pointY = -1f
    fun updatePointer(normalizedX: Float, normalizedY: Float) {
        pointX = normalizedX.coerceIn(0f, 1f) * width
        pointY = normalizedY.coerceIn(0f, 1f) * height
        invalidate()
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (pointX >= 0f && pointY >= 0f) {
            canvas.drawCircle(pointX, pointY, 25f, ringPaint)
            canvas.drawCircle(pointX, pointY, 6f, dotPaint)
        }
    }
}
