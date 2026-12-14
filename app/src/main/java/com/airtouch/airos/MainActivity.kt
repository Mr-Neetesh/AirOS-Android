package com.airtouch.airos
import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var status: TextView
    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) continueSetup() else status.text = "Camera permission is required for hand tracking."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(0xFF101820.toInt())
        }
        val heading = TextView(this).apply {
            text = "AirOS · Android 6.0"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
        }
        status = TextView(this).apply {
            text = "Ready to configure touchless control."
            textSize = 15f
            setTextColor(0xFFB9C7D0.toInt())
            setPadding(0, 18, 0, 24)
        }
        val start = Button(this).apply {
            text = "Start full-phone AirOS control"
            setOnClickListener { beginStart() }
        }
        val stop = Button(this).apply {
            text = "Stop AirOS control"
            setOnClickListener {
                stopService(Intent(this@MainActivity, AirOSControlService::class.java))
                status.text = "AirOS control stopped."
            }
        }
        val accessibility = Button(this).apply {
            text = "Enable Accessibility Service"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val overlay = Button(this).apply {
            text = "Allow floating pointer"
            setOnClickListener { requestOverlayPermission() }
        }
        val help = TextView(this).apply {
            text = "AirOS prefers the front camera for natural hand control and automatically falls back to the rear camera when a front camera is unavailable. Keep the camera unobstructed and well lit. Enable Accessibility and floating-window permission before starting. Android may show additional permission or battery-management prompts depending on the manufacturer."
            textSize = 13f
            setTextColor(0xFFB9C7D0.toInt())
            setPadding(0, 20, 0, 0)
        }
        root.addView(heading)
        root.addView(status)
        root.addView(start)
        root.addView(stop)
        root.addView(accessibility)
        root.addView(overlay)
        root.addView(help)
        setContentView(root)
    }

    private fun beginStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            cameraPermission.launch(Manifest.permission.CAMERA)
            return
        }
        continueSetup()
    }

    private fun continueSetup() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission()
            return
        }
        if (!isAccessibilityEnabled()) {
            status.text = "Enable AirOS Touchless Control in Accessibility settings, then return here and press Start."
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            return
        }
        val intent = Intent(this, AirOSControlService::class.java).setAction(AirOSControlService.ACTION_START)
        ContextCompat.startForegroundService(this, intent)
        status.text = "Starting touchless control. Keep AirOS open until the camera service starts."
    }

    private fun requestOverlayPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val expected = "$"+"packageName/${AirOSAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun refreshStatus() {
        if (!::status.isInitialized) return
        status.text = when {
            !Settings.canDrawOverlays(this) -> "Setup needed: allow floating pointer permission."
            !isAccessibilityEnabled() -> "Setup needed: enable AirOS Accessibility Service."
            else -> "Permissions ready. Press Start to enable control across Android apps."
        }
    }
}
