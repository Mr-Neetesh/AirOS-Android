package com.airtouch.airos

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageProxy
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.hypot

class HandTracker(
    context: Context,
    runningMode: RunningMode,
    private val onPoint: (Float, Float) -> Unit,
    private val onGesture: (GestureAction) -> Unit
) {
    enum class GestureAction { AIR_TAP, SWIPE_LEFT, SWIPE_RIGHT, SCROLL_UP, SCROLL_DOWN }

    private val busy = AtomicBoolean(false)
    private val landmarker: HandLandmarker
    private var pinchWasActive = false
    private var openPalmStart: Triple<Float, Float, Long>? = null
    private var lastGestureAt = 0L

    init {
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build()
            )
            .setRunningMode(runningMode)
            .setNumHands(1)
            .setMinHandDetectionConfidence(0.65f)
            .setMinHandPresenceConfidence(0.65f)
            .setMinTrackingConfidence(0.65f)
            .setResultListener { result: HandLandmarkerResult, _ ->
                val hand = result.landmarks().firstOrNull()
                if (hand != null && hand.size >= 21) {
                    val index = hand[8]
                    // Front-camera preview is mirrored for natural left/right control.
                    val x = (1f - index.x()).coerceIn(0f, 1f)
                    val y = index.y().coerceIn(0f, 1f)
                    onPoint(x, y)
                    detectPinch(hand)
                    detectOpenPalmSwipe(hand)
                } else {
                    pinchWasActive = false
                    openPalmStart = null
                }
            }
            .setErrorListener { }
            .build()
        landmarker = HandLandmarker.createFromOptions(context, options)
    }

    private fun detectPinch(hand: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>) {
        val thumb = hand[4]
        val index = hand[8]
        val distance = hypot(thumb.x() - index.x(), thumb.y() - index.y())
        val pinching = distance < 0.045f
        if (pinching && !pinchWasActive) onGesture(GestureAction.AIR_TAP)
        pinchWasActive = pinching
    }

    private fun detectOpenPalmSwipe(hand: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>) {
        val extended = listOf(
            hand[8].y() < hand[6].y(),
            hand[12].y() < hand[10].y(),
            hand[16].y() < hand[14].y(),
            hand[20].y() < hand[18].y()
        ).count { it }
        val now = System.currentTimeMillis()
        val centerX = 1f - hand[9].x()
        val centerY = hand[9].y()

        if (extended < 3) {
            openPalmStart = null
            return
        }

        val start = openPalmStart
        if (start == null) {
            openPalmStart = Triple(centerX, centerY, now)
            return
        }

        val elapsed = now - start.third
        if (elapsed !in 100L..650L || now - lastGestureAt < 900L) {
            if (elapsed > 650L) openPalmStart = Triple(centerX, centerY, now)
            return
        }

        val dx = centerX - start.first
        val dy = centerY - start.second
        val action = when {
            kotlin.math.abs(dx) > 0.22f && kotlin.math.abs(dx) > kotlin.math.abs(dy) ->
                if (dx > 0) GestureAction.SWIPE_RIGHT else GestureAction.SWIPE_LEFT
            kotlin.math.abs(dy) > 0.22f ->
                if (dy > 0) GestureAction.SCROLL_DOWN else GestureAction.SCROLL_UP
            else -> null
        }
        if (action != null) {
            onGesture(action)
            lastGestureAt = now
            openPalmStart = null
        }
    }

    fun process(image: ImageProxy) {
        if (!busy.compareAndSet(false, true)) return
        var source: Bitmap? = null
        var rotated: Bitmap? = null
        try {
            val plane = image.planes[0]
            val pixelStride = plane.pixelStride
            val rowStridePixels = plane.rowStride / pixelStride
            source = Bitmap.createBitmap(
                rowStridePixels, image.height, Bitmap.Config.ARGB_8888
            )
            val buffer = plane.buffer
            buffer.rewind()
            source.copyPixelsFromBuffer(buffer)
            val cropped = Bitmap.createBitmap(source, 0, 0, image.width, image.height)
            val matrix = Matrix().apply {
                postRotate(image.imageInfo.rotationDegrees.toFloat())
            }
            rotated = Bitmap.createBitmap(
                cropped, 0, 0, cropped.width, cropped.height, matrix, true
            )
            val mpImage = BitmapImageBuilder(rotated).build()
            landmarker.detectAsync(mpImage, System.currentTimeMillis())
            if (cropped !== source) cropped.recycle()
        } catch (_: Exception) {
            // Ignore a malformed frame and continue processing the next camera frame.
        } finally {
            source?.recycle()
            rotated?.recycle()
            busy.set(false)
        }
    }

    fun close() = landmarker.close()
}
