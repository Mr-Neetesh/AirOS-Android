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

class HandTracker(
    context: Context,
    runningMode: RunningMode,
    private val onPoint: (Float, Float) -> Unit
) {
    private val busy = AtomicBoolean(false)
    private val landmarker: HandLandmarker

    init {
        val options = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(
                BaseOptions.builder()
                    .setModelAssetPath("hand_landmarker.task")
                    .build()
            )
            .setRunningMode(runningMode)
            .setNumHands(1)
            .setMinHandDetectionConfidence(0.6f)
            .setMinHandPresenceConfidence(0.6f)
            .setMinTrackingConfidence(0.6f)
            .setResultListener { result: HandLandmarkerResult, _ ->
                val landmarks = result.landmarks()
                if (landmarks.isNotEmpty() && landmarks[0].isNotEmpty()) {
                    // Index fingertip (landmark 8) drives the initial pointer.
                    val tip = landmarks[0][8]
                    onPoint(tip.x(), tip.y())
                }
            }
            .setErrorListener { }
            .build()
        landmarker = HandLandmarker.createFromOptions(context, options)
    }

    fun process(image: ImageProxy) {
        if (!busy.compareAndSet(false, true)) return
        try {
            val plane = image.planes[0]
            val buffer = plane.buffer
            buffer.rewind()
            val bitmap = Bitmap.createBitmap(image.width, image.height, Bitmap.Config.ARGB_8888)
            bitmap.copyPixelsFromBuffer(buffer)
            val rotation = Matrix().apply { postRotate(image.imageInfo.rotationDegrees.toFloat()) }
            val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, rotation, true)
            val mpImage = BitmapImageBuilder(rotated).build()
            landmarker.detectAsync(mpImage, System.currentTimeMillis())
            bitmap.recycle()
            if (rotated !== bitmap) rotated.recycle()
        } catch (_: Exception) {
            // A bad camera frame should not stop subsequent frames.
        } finally {
            busy.set(false)
        }
    }

    fun close() = landmarker.close()
}
