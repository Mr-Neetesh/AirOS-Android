package com.airtouch.airos

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.WindowManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import com.google.mediapipe.tasks.vision.core.RunningMode
import java.util.concurrent.Executors

class AirOSControlService : LifecycleService() {
    private val cameraExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var cameraProvider: ProcessCameraProvider? = null
    private var tracker: HandTracker? = null
    private var pointer: PointerOverlayView? = null
    private var windowManager: WindowManager? = null
    private var lastActionAt = 0L

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        if (intent?.action == ACTION_STOP) {
            stopSelf()
            return START_NOT_STICKY
        }
        startAsForeground()
        if (pointer == null) showPointerOverlay()
        if (tracker == null) startCameraAnalysis()
        return START_STICKY
    }

    private fun startAsForeground() {
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, "AirOS touchless control", NotificationManager.IMPORTANCE_LOW)
            )
        }
        val openApp = PendingIntent.getActivity(
            this, 1, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 2, Intent(this, AirOSControlService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification: Notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_menu_view)
            .setContentTitle("AirOS is controlling your phone")
            .setContentText("Hand tracking is active across apps. Tap Stop to end.")
            .setContentIntent(openApp)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_media_pause, "Stop", stopIntent)
            .build()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun showPointerOverlay() {
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val view = PointerOverlayView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.TOP or Gravity.START }
        try {
            windowManager?.addView(view, params)
            pointer = view
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun startCameraAnalysis() {
        val modelAvailable = try {
            assets.open("hand_landmarker.task").close()
            true
        } catch (_: Exception) { false }
        if (!modelAvailable) {
            stopSelf()
            return
        }

        tracker = HandTracker(
            this,
            RunningMode.LIVE_STREAM,
            onPoint = { x, y ->
                mainHandler.post { pointer?.updatePointer(x, y) }
            },
            onGesture = { action ->
                mainHandler.post { dispatchAirGesture(action) }
            }
        )

        val providerFuture = ProcessCameraProvider.getInstance(this)
        providerFuture.addListener({
            try {
                val provider = providerFuture.get()
                cameraProvider = provider
                val analysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                analysis.setAnalyzer(cameraExecutor) { image ->
                    tracker?.process(image)
                    image.close()
                }
                val preview = Preview.Builder().build()
                // No preview surface is attached: camera frames are analysed in the foreground service.
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_FRONT_CAMERA, preview, analysis)
            } catch (_: Exception) {
                stopSelf()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    private fun dispatchAirGesture(action: HandTracker.GestureAction) {
        val service = AirOSAccessibilityService.activeService ?: return
        val metrics = resources.displayMetrics
        val width = metrics.widthPixels.toFloat()
        val height = metrics.heightPixels.toFloat()
        val x = (pointer?.let { it.width * 0.5f } ?: width * 0.5f)
        // The latest normalized pointer position is stored independently of the overlay drawing.
        val targetX = (latestX * width).coerceIn(1f, width - 1f)
        val targetY = (latestY * height).coerceIn(1f, height - 1f)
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
        if (sent) lastActionAt = now
    }

    @Volatile private var latestX = 0.5f
    @Volatile private var latestY = 0.5f

    override fun onDestroy() {
        cameraProvider?.unbindAll()
        tracker?.close()
        tracker = null
        try {
            pointer?.let { windowManager?.removeView(it) }
        } catch (_: Exception) { }
        pointer = null
        cameraExecutor.shutdown()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.airtouch.airos.START"
        const val ACTION_STOP = "com.airtouch.airos.STOP"
        private const val CHANNEL_ID = "airos_control"
        private const val NOTIFICATION_ID = 3107
    }
}
