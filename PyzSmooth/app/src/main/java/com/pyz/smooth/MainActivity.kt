package com.pyz.smooth

import android.app.Activity
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var enabled = false
    private val requestCode = 7301
    private val gamePackage = "com.garena.ffvn"
    private val command = "cmd game set --downscale 2.90281773390 $gamePackage"
    private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, grantResult ->
        if (code == requestCode) runOnUiThread {
            status.text = if (grantResult == PackageManager.PERMISSION_GRANTED) "ĐÃ CẤP QUYỀN • NHẤN BẬT LẠI" else "BẠN CHƯA CẤP QUYỀN SHIZUKU"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(5, 5, 9)
        window.navigationBarColor = Color.rgb(5, 5, 9)
        buildUi()
        Shizuku.addRequestPermissionResultListener(permissionListener)
        status.text = "ĐANG CHỜ SHIZUKU"
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 36, 28, 28)
            background = GradientDrawable(GradientDrawable.Orientation.TL_BR,
                intArrayOf(Color.rgb(4, 5, 10), Color.rgb(23, 5, 12), Color.BLACK))
        }
        val title = TextView(this).apply {
            text = "PYZSMOOTH"; textSize = 30f; letterSpacing = 0.18f
            setTextColor(Color.rgb(255, 55, 73))
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD); gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "BLACK HOLE EDITION  •  FREE FIRE VN"; textSize = 10f
            letterSpacing = 0.14f; setTextColor(Color.LTGRAY); gravity = Gravity.CENTER
        }
        val hole = TextView(this).apply {
            text = "✦  ·  ˚       ✧\n     ◉\n  ˚   ·     ✦"; textSize = 38f
            gravity = Gravity.CENTER; setTextColor(Color.rgb(255, 92, 108)); setPadding(0, 34, 0, 34)
        }
        val feature = TextView(this).apply {
            text = "NHẸ TÂM"; textSize = 25f; letterSpacing = 0.12f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 11f; letterSpacing = 0.08f; setTextColor(Color.rgb(255, 105, 119))
            gravity = Gravity.CENTER; setPadding(0, 12, 0, 20)
        }
        val toggle = makeButton("BẬT / TẮT NHẸ TÂM") { toggleOptimization() }
        val launch = makeButton("MỞ FREE FIRE VN") { launchGame() }
        val note = TextView(this).apply {
            text = "DOWNSCALE CHỈ TÁC ĐỘNG ĐẾN ĐỘ PHÂN GIẢI RENDER.\nKHÔNG THAY ĐỔI ĐỘ NHẠY HAY CƠ CHẾ NGẮM."
            textSize = 9f; gravity = Gravity.CENTER; setTextColor(Color.rgb(145, 145, 158))
            setPadding(8, 24, 8, 0)
        }
        listOf(title, subtitle, hole, feature, status, toggle, launch, note).forEach {
            root.addView(it, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                if (it == hole) 190 else LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                if (it == toggle || it == launch) setMargins(0, 8, 0, 8)
            })
        }
        setContentView(root)
    }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label; isAllCaps = false; textSize = 13f; setTextColor(Color.WHITE)
        background = GradientDrawable().apply {
            setColor(Color.rgb(105, 13, 29)); cornerRadius = 28f
            setStroke(1, Color.rgb(255, 62, 83))
        }
        setOnClickListener { action() }
    }

    private fun toggleOptimization() {
        if (!Shizuku.pingBinder()) {
            status.text = "CHƯA KẾT NỐI SHIZUKU"
            Toast.makeText(this, "Hãy khởi động Shizuku trước.", Toast.LENGTH_LONG).show()
            return
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(requestCode); status.text = "ĐANG CHỜ CẤP QUYỀN"; return
        }
        if (enabled) {
            status.text = "CHƯA CÓ LỆNH KHÔI PHỤC MẶC ĐỊNH AN TOÀN"
            Toast.makeText(this, "Không tự đoán lệnh hoàn tác. Đặt lại trong Game Mode nếu thiết bị hỗ trợ.", Toast.LENGTH_LONG).show()
            return
        }
        status.text = "ĐANG KIỂM TRA VÀ ÁP DỤNG..."
        Thread {
            try {
                val process = Shizuku.newProcess(arrayOf("sh", "-c", command), null, null)
                val output = process.inputStream.bufferedReader().readText()
                val error = process.errorStream.bufferedReader().readText()
                val exit = process.waitFor()
                runOnUiThread {
                    if (exit == 0) {
                        enabled = true
                        status.text = "ĐÃ GỬI LỆNH • EXIT 0 (CHƯA XÁC MINH HIỆU LỰC)"
                    } else {
                        status.text = "LỆNH THẤT BẠI • EXIT $exit"
                        Toast.makeText(this, (error.ifBlank { output }).take(180), Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "LỖI: ${e.javaClass.simpleName}" }
            }
        }.start()
    }

    private fun launchGame() {
        val intent = packageManager.getLaunchIntentForPackage(gamePackage)
        if (intent == null) Toast.makeText(this, "Không tìm thấy Free Fire VN.", Toast.LENGTH_LONG).show()
        else startActivity(intent)
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        super.onDestroy()
    }
}
