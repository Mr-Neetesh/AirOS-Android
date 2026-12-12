package com.airtouch.airos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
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

    private val cameraPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startCamera() else status.text = "Camera permission is required for hand tracking."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFF101820.toInt())
        }
        val heading = TextView(this).apply {
            text = "AirOS · Touchless Control"
            textSize = 22f
            setTextColor(0xFFFFFFFF.toInt())
        }
        status = TextView(this).apply {
            text = "Preparing camera… Add hand_landmarker.task to app/src/main/assets."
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
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val note = TextView(this).apply {
            text = "Prototype mode: pointer tracking only. Gesture actions are not enabled until you explicitly turn on the accessibility service."
            setTextColor(0xFFB9C7D0.toInt())
            textSize = 12f
            setPadding(0, 12, 0, 0)
        }
        root.addView(heading)
        root.addView(status)
        root.addView(previewFrame, LinearLayout.LayoutParams(-1, 0, 1f))
        root.addView(accessibilityButton)
        root.addView(note)
        setContentView(root)

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED) startCamera()
        else cameraPermission.launch(Manifest.permission.CAMERA)
    }

    private fun startCamera() {
        val modelExists = try {
            assets.open("hand_landmarker.task").close()
            true
        } catch (_: Exception) { false }

        if (!modelExists) {
            status.text = "Camera preview can start, but hand tracking needs hand_landmarker.task in app/src/main/assets."
        } else {
            handTracker = HandTracker(this, RunningMode.LIVE_STREAM) { x, y ->
                runOnUiThread { pointerView.updatePointer(x, y) }
            }
            status.text = "Hand tracking model loaded. Show one hand to the front camera."
        }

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
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
            } catch (e: Exception) {
                runOnUiThread { status.text = "Camera start failed: ${e.localizedMessage}" }
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        handTracker?.close()
        cameraExecutor.shutdown()
        super.onDestroy()
    }
}
