package com.airtouch.airos

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {
    private lateinit var status: TextView
    private lateinit var root: LinearLayout
    private val cameraPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) continueSetup() else status.text = "Camera permission is required for hand tracking."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) refreshStatus()
    }

    private fun buildInterface() {
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(0xFF101820.toInt())
        }
        val heading = TextView(this).apply {
            text = "AirOS · Android 7.0"
            textSize = 26f
            setTextColor(0xFFFFFFFF.toInt())
        }
        status = TextView(this).apply {
            text = "Ready to configure touchless control."
            textSize = 15f
            setTextColor(0xFFB9C7D0.toInt())
            setPadding(0, 18, 0, 24)
        }
        root.addView(heading)
        root.addView(status)
        addButton("Start full-phone AirOS control") { beginStart() }
        addButton("Stop AirOS control") {
            stopService(Intent(this, AirOSControlService::class.java))
            status.text = "AirOS control stopped."
        }
        addButton("Open app launcher") { showAppLauncher() }
        addButton("Go Home") { AirOSAccessibilityService.activeService?.goHome() }
        addButton("Open Recent Apps") { AirOSAccessibilityService.activeService?.openRecents() }
        addButton("Go Back") { AirOSAccessibilityService.activeService?.goBack() }
        addButton("Open notifications") { AirOSAccessibilityService.activeService?.openNotifications() }
        addButton("Open quick settings") { AirOSAccessibilityService.activeService?.openQuickSettings() }
        addButton("Enable Accessibility Service") { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        addButton("Allow floating pointer") { requestOverlayPermission() }
        val help = TextView(this).apply {
            text = "V7 adds system navigation shortcuts and a launchable-app list. During hand control, use the normal on-screen keyboard: Air Tap selects keys just as it selects other screen controls. Keep the front camera unobstructed and well lit. Android may restrict certain secure screens and system actions."
            textSize = 13f
            setTextColor(0xFFB9C7D0.toInt())
            setPadding(0, 20, 0, 0)
        }
        root.addView(help)
        setContentView(root)
    }

    private fun addButton(label: String, action: () -> Unit) {
        root.addView(Button(this).apply {
            text = label
            setOnClickListener { action() }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    private fun showAppLauncher() {
        val scroll = ScrollView(this)
        val list = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 24, 24, 24)
            setBackgroundColor(0xFF101820.toInt())
        }
        list.addView(TextView(this).apply {
            text = "AirOS App Launcher"
            textSize = 24f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(0, 0, 0, 18)
        })
        val launchable = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
            .mapNotNull { app ->
                val launch = packageManager.getLaunchIntentForPackage(app.packageName)
                if (launch == null || app.packageName == packageName) null
                else Triple(packageManager.getApplicationLabel(app).toString(), app.packageName, launch)
            }
            .sortedBy { it.first.lowercase() }
        launchable.forEach { (label, _, launch) ->
            list.addView(Button(this).apply {
                text = label
                setOnClickListener { launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK); startActivity(launch) }
            })
        }
        list.addView(Button(this).apply { text = "Back to AirOS"; setOnClickListener { setContentView(root) } })
        scroll.addView(list)
        setContentView(scroll)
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
        val expected = "${packageName}/${AirOSAccessibilityService::class.java.name}"
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun refreshStatus() {
        status.text = when {
            !Settings.canDrawOverlays(this) -> "Setup needed: allow floating pointer permission."
            !isAccessibilityEnabled() -> "Setup needed: enable AirOS Accessibility Service."
            else -> "Permissions ready. Start AirOS; use the normal Android keyboard and AirOS launcher."
        }
    }
}
