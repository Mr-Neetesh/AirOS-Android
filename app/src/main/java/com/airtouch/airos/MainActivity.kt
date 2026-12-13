package com.airtouch.airos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mediapipe.tasks.vision.core.RunningMode
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var pointerView: PointerOverlayView
    private lateinit var status: TextView
    private val cameraExecutor = Executors.newSingleThreadExecutor()
    private var handTracker: HandTracker? = null
    private var pointerX = 0.5f
    private var pointerY = 0.5f
    private var lastActionAt = 0L

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera()
        else status.text = "Camera permission is required for hand tracking."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED
        ) startCamera() else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22, 28, 22, 20)
            setBackgroundColor(0xFF101820.toInt())
        }
        val heading = TextView(this).apply {
            text = "AirOS · Android 2.0"
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
        }
        status = TextView(this).apply {
            text = "Starting AirOS…"
            textSize = 14f
            setTextColor(0xFFB9C7D0.toInt())
            setPadding(0, 10, 0, 12)
        }
        previewView = PreviewView(this).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
        pointerView = PointerOverlayView(this)
        val previewFrame = android.widget.FrameLayout(this).apply {
            addView(previewView, android.widget.FrameLayout.LayoutParams(-1, -1))
            addView(pointerView, android.widget.FrameLayout.LayoutParams(-1, -1))
        }
        val accessibilityButton = Button(this).apply {
            text = "Enable AirOS Accessibility"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
        val instructions = TextView(this).apply {
            text = "Point with your index finger. Pinch thumb + index to tap at the pointer. Hold an open palm and move it clearly to swipe. Enable AirOS Accessibility below to send gestures to the screen."
            setTextColor(0xFFB9C7D0.toInt())
            textSize = 12f
            setPadding(0, 10, 0, 8)
        }
        root.addView(heading)
        root.addView(status)
        root.addView(previewFrame, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(instructions)
        root.addView(accessibilityButton)
        setContentView(root)
    }

    private fun startCamera() {
        val modelExists = try {
            assets.open("hand_landmarker.task").close()
            true
        } catch (_: Exception) { false }

        if (!modelExists) {
            status.text = "Hand model missing. The build workflow must add hand_landmarker.task."
            return
        }

        handTracker = HandTracker(
            this,
            RunningMode.LIVE_STREAM,
            onPoint = { x, y ->
                pointerX = x
                pointerY = y
                runOnUiThread { pointerView.updatePointer(x, y) }
            },
            onGesture = { action ->
                runOnUiThread { dispatchAirGesture(action) }
            }
        )
        status.text = "Camera ready · show one hand · enable Accessibility for screen control"

        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            val provider = providerFuture.get()
            val preview = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                .build()
            analysis.setAnalyzer(cameraExecutor) { image ->
                handTracker?.process(image)
                image.close()
            }
            try {
                provider.unbindAll()
                provider.bindToLifecycle(
                    this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis
                )
            } catch (e: Exception) {
                runOnUiThread { status.text = "Camera start failed: ${e.localizedMessage}" }
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun dispatchAirGesture(action: HandTracker.GestureAction) {
        val service = AirOSAccessibilityService.activeService
        if (service == null) {
            status.text = "Hand detected · enable AirOS Accessibility to send screen gestures"
            return
        }
        val width = resources.displayMetrics.widthPixels.toFloat()
        val height = resources.displayMetrics.heightPixels.toFloat()
        val targetX = (pointerX * width).coerceIn(1f, width - 1f)
        val targetY = (pointerY * height).coerceIn(1f, height - 1f)
        val distance = width.coerceAtMost(height) * 0.28f
        val now = System.currentTimeMillis()
        if (now - lastActionAt < 600L) return

        val sent = when (action) {
            HandTracker.GestureAction.AIR_TAP -> service.tap(targetX, targetY)
            HandTracker.GestureAction.SWIPE_LEFT ->
                service.swipe(targetX + distance, targetY, targetX - distance, targetY)
            HandTracker.GestureAction.SWIPE_RIGHT ->
                service.swipe(targetX - distance, targetY, targetX + distance, targetY)
            HandTracker.GestureAction.SWIPE_UP ->
                service.swipe(targetX, targetY + distance, targetX, targetY - distance)
            HandTracker.GestureAction.SWIPE_DOWN ->
                service.swipe(targetX, targetY - distance, targetX, targetY + distance)
        }
        if (sent) {
            lastActionAt = now
            status.text = "Gesture sent: ${action.name.replace('_', ' ')}"
        }
    }

    override fun onDestroy() {
        handTracker?.close()
        cameraExecutor.shutdown()
        super.onDestroy()
    }
}
