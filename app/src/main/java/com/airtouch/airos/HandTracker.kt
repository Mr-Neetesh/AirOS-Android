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
import kotlin.math.abs
import kotlin.math.hypot

class HandTracker(
    context: Context,
    runningMode: RunningMode,
    private val mirrorHorizontally: Boolean = true,
    private val onPoint: (Float, Float) -> Unit,
    private val onGesture: (GestureAction) -> Unit
) {
    enum class GestureAction { AIR_TAP, SWIPE_LEFT, SWIPE_RIGHT, SCROLL_UP, SCROLL_DOWN, HOME, BACK, RECENTS }

    private val busy = AtomicBoolean(false)
    private val landmarker: HandLandmarker
    private var pinchWasActive = false
    private var openPalmStart: Triple<Float, Float, Long>? = null
    private var poseStart: Pair<GestureAction, Long>? = null
    private var lastGestureAt = 0L
    private var lastPoseAt = 0L

    init {
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath("hand_landmarker.task").build())
            .setRunningMode(runningMode)
            .setNumHands(1)
            .setMinHandDetectionConfidence(0.65f)
            .setMinHandPresenceConfidence(0.65f)
            .setMinTrackingConfidence(0.65f)
            .setResultListener { result: HandLandmarkerResult, _ ->
                val hand = result.landmarks().firstOrNull()
                if (hand != null && hand.size >= 21) {
                    val index = hand[8]
                    val pointerX = if (mirrorHorizontally) 1f - index.x() else index.x()
                    onPoint(pointerX.coerceIn(0f, 1f), index.y().coerceIn(0f, 1f))
                    detectPinch(hand)
                    detectSystemPose(hand)
                    detectOpenPalmSwipe(hand)
                } else {
                    pinchWasActive = false
                    openPalmStart = null
                    poseStart = null
                }
            }
            .setErrorListener { }
            .build()
        landmarker = HandLandmarker.createFromOptions(context, options)
    }

    private fun detectPinch(hand: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>) {
        val distance = hypot(hand[4].x() - hand[8].x(), hand[4].y() - hand[8].y())
        val pinching = distance < 0.045f
        if (pinching && !pinchWasActive) onGesture(GestureAction.AIR_TAP)
        pinchWasActive = pinching
    }

    private fun detectSystemPose(hand: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>) {
        val index = hand[8].y() < hand[6].y()
        val middle = hand[12].y() < hand[10].y()
        val ring = hand[16].y() < hand[14].y()
        val pinky = hand[20].y() < hand[18].y()
        val thumbExtended = abs(hand[4].x() - hand[3].x()) > 0.075f
        val pose = when {
            !index && !middle && !ring && !pinky -> GestureAction.HOME
            index && middle && !ring && !pinky -> GestureAction.BACK
            thumbExtended && !index && !middle && !ring && !pinky -> GestureAction.RECENTS
            else -> null
        }
        val now = System.currentTimeMillis()
        if (pose == null || now - lastPoseAt < 1400L) {
            poseStart = null
            return
        }
        val start = poseStart
        if (start == null || start.first != pose) {
            poseStart = pose to now
            return
        }
        if (now - start.second >= 850L) {
            onGesture(pose)
            lastPoseAt = now
            lastGestureAt = now
            poseStart = null
            openPalmStart = null
        }
    }

    private fun detectOpenPalmSwipe(hand: List<com.google.mediapipe.tasks.components.containers.NormalizedLandmark>) {
        val extended = listOf(
            hand[8].y() < hand[6].y(),
            hand[12].y() < hand[10].y(),
            hand[16].y() < hand[14].y(),
            hand[20].y() < hand[18].y()
        ).count { it }
        val now = System.currentTimeMillis()
        val rawCenterX = hand[9].x()
        val centerX = if (mirrorHorizontally) 1f - rawCenterX else rawCenterX
        val centerY = hand[9].y()
        if (extended < 3) {
            openPalmStart = null
            return
        }
        if (now - lastGestureAt < 700L) return
        val start = openPalmStart
        if (start == null) {
            openPalmStart = Triple(centerX, centerY, now)
            return
        }
        val elapsed = now - start.third
        if (elapsed > 1200L) {
            openPalmStart = Triple(centerX, centerY, now)
            return
        }
        if (elapsed < 90L) return
        val dx = centerX - start.first
        val dy = centerY - start.second
        val action = when {
            abs(dy) >= 0.12f && abs(dy) > abs(dx) * 1.15f ->
                if (dy > 0f) GestureAction.SCROLL_DOWN else GestureAction.SCROLL_UP
            abs(dx) >= 0.20f && abs(dx) > abs(dy) * 1.15f ->
                if (dx > 0f) GestureAction.SWIPE_RIGHT else GestureAction.SWIPE_LEFT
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
            val rowStridePixels = plane.rowStride / plane.pixelStride
            source = Bitmap.createBitmap(rowStridePixels, image.height, Bitmap.Config.ARGB_8888)
            val buffer = plane.buffer
            buffer.rewind()
            source.copyPixelsFromBuffer(buffer)
            val cropped = Bitmap.createBitmap(source, 0, 0, image.width, image.height)
            val matrix = Matrix().apply { postRotate(image.imageInfo.rotationDegrees.toFloat()) }
            rotated = Bitmap.createBitmap(cropped, 0, 0, cropped.width, cropped.height, matrix, true)
            landmarker.detectAsync(BitmapImageBuilder(rotated).build(), System.currentTimeMillis())
            if (cropped !== source) cropped.recycle()
        } catch (_: Exception) {
            // Ignore malformed frames and continue with the next camera frame.
        } finally {
            source?.recycle()
            rotated?.recycle()
            busy.set(false)
        }
    }

    fun close() = landmarker.close()
}
