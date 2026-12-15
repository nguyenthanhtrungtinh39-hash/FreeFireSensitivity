package com.ffassist

import android.app.Activity
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {

    override fun onCreate(state: Bundle?) {
        super.onCreate(state)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
        }

        fun addButton(label: String, action: () -> Unit) {
            root.addView(Button(this).apply {
                text = label
                setOnClickListener { action() }
            })
        }

        addButton("1. Cap quyen overlay") {
            startActivity(
                Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
        }

        addButton("2. Bat Accessibility cho FF Assist") {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        addButton("3. Bat dau chup man hinh") {
            val manager = getSystemService(MediaProjectionManager::class.java)
            startActivityForResult(manager.createScreenCaptureIntent(), REQ_CAPTURE)
        }

        addButton("Bat / tat aim") {
            OverlayView.enabled = !OverlayView.enabled
        }

        addButton("Chi aim khi dang ban: ON/OFF") {
            GateEngine.enabled = !GateEngine.enabled
        }

        addButton("Xem trang thai") {
            root.addView(TextView(this).apply {
                text = "Overlay: " + (if (Settings.canDrawOverlays(this@MainActivity)) "OK" else "chua cap") +
                    "\nAim: " + (if (OverlayView.enabled) "ON" else "OFF") +
                    "\nGate: " + (if (GateEngine.enabled) "ON" else "OFF")
                setPadding(0, 32, 0, 32)
            })
        }

        setContentView(root)
    }

    override fun onActivityResult(request: Int, result: Int, data: Intent?) {
        super.onActivityResult(request, result, data)
        if (request == REQ_CAPTURE && result == RESULT_OK && data != null) {
            val intent = Intent(this, CaptureService::class.java)
                .putExtra(CaptureService.EXTRA_CODE, result)
                .putExtra(CaptureService.EXTRA_DATA, data)
            startForegroundService(intent)
        }
    }

    companion object { private const val REQ_CAPTURE = 1001 }
}
