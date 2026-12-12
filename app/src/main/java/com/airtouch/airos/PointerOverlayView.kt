package com.airtouch.airos

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.view.View

class PointerOverlayView(context: Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF00E5C3.toInt()
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }
    private var pointX = -1f
    private var pointY = -1f

    fun updatePointer(normalizedX: Float, normalizedY: Float) {
        pointX = (1f - normalizedized(normalizedX)) * width
        pointY = normalizedized(normalizedY) * height
        invalidate()
    }

    private fun normalizedized(v: Float) = v.coerceIn(0f, 1f)

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (pointX >= 0f && pointY >= 0f) {
            canvas.drawCircle(pointX, pointY, 24f, paint)
            canvas.drawCircle(pointX, pointY, 5f, paint)
        }
    }
}
