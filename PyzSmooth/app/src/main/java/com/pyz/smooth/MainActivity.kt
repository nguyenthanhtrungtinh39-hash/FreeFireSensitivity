package com.pyz.smooth

import android.app.Activity
import android.content.pm.PackageManager
import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import android.content.ComponentName
import android.content.ServiceConnection
import android.os.IBinder
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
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
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var enabled = false
    private val requestCode = 7301
    private val gamePackage = "com.garena.ffvn"
    private val command = "cmd game set --downscale 2.90281773390 $gamePackage"
    private var commandService: ICommandService? = null
    private var serviceBinding = false
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            commandService = ICommandService.Stub.asInterface(binder)
            serviceBinding = false
            runOnUiThread { status.text = "SHIZUKU ĐÃ KẾT NỐI • SẴN SÀNG" }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            commandService = null
            serviceBinding = false
            runOnUiThread { status.text = "MẤT KẾT NỐI SHIZUKU" }
        }
    }
    private var commandService: ICommandService? = null
    private var serviceBinding = false
    private val serviceArgs by lazy {
        Shizuku.UserServiceArgs(ComponentName(packageName, CommandService::class.java.name))
            .daemon(false).processNameSuffix("pyzsmooth").debuggable(false).version(1)
    }
    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            commandService = ICommandService.Stub.asInterface(binder)
            serviceBinding = false
            runOnUiThread { status.text = "SHIZUKU ĐÃ KẾT NỐI • NHẤN BẬT LẠI" }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            commandService = null
            serviceBinding = false
            runOnUiThread { status.text = "MẤT KẾT NỐI SHIZUKU" }
        }
    }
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
            setPadding(24, 20, 24, 20)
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
        val hole = BlackHoleView(this)
        val feature = TextView(this).apply {
            text = "NHẸ TÂM"; textSize = 25f; letterSpacing = 0.12f
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            setTextColor(Color.WHITE); gravity = Gravity.CENTER
        }
        status = TextView(this).apply {
            textSize = 11f; letterSpacing = 0.08f; setTextColor(Color.rgb(255, 105, 119))
            gravity = Gravity.CENTER; setPadding(0, 10, 0, 16)
        }
        val toggle = makeButton("KÍCH HOẠT NHẸ TÂM") { toggleOptimization() }
        val launch = makeButton("MỞ FREE FIRE VN") { launchGame() }
        val note = TextView(this).apply {
            text = "CHỈ ĐIỀU CHỈNH ĐỘ PHÂN GIẢI RENDER.\nKHÔNG TĂNG AIM, KHÔNG ĐỔI ĐỘ NHẠY.\nGIÁ TRỊ DOWNSCALE CẦN ĐƯỢC ANDROID CHẤP NHẬN."
            textSize = 9f; gravity = Gravity.CENTER; setTextColor(Color.rgb(145, 145, 158))
            setPadding(8, 18, 8, 0)
        }
        root.addView(title)
        root.addView(subtitle)
        root.addView(hole, LinearLayout.LayoutParams(-1, 190))
        root.addView(feature)
        root.addView(status)
        root.addView(toggle, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 6, 0, 8) })
        root.addView(launch, LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 6, 0, 8) })
        root.addView(note)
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
        if (packageManager.getApplicationInfoOrNull(gamePackage) == null) {
            status.text = "CHƯA CÀI FREE FIRE VN"
            return
        }
        if (commandService == null) {
            if (!serviceBinding) {
                try {
                    serviceBinding = true
                    Shizuku.bindUserService(serviceArgs, serviceConnection)
                    status.text = "ĐANG KẾT NỐI DỊCH VỤ SHIZUKU..."
                } catch (e: Exception) {
                    serviceBinding = false
                    status.text = "KHÔNG THỂ KẾT NỐI DỊCH VỤ SHIZUKU"
                }
            } else status.text = "ĐANG KẾT NỐI DỊCH VỤ..."
            return
        }
        status.text = "ĐANG KIỂM TRA HỖ TRỢ..."
        Thread {
            try {
                val help = commandService?.execute("cmd game help 2>&1") ?: "-1\\nService unavailable"
                val helpExit = help.substringBefore("\\n").toIntOrNull() ?: -1
                val helpText = help.substringAfter("\\n", "")
                if (helpExit != 0 || !helpText.lowercase().contains("downscale")) {
                    runOnUiThread { status.text = "ANDROID KHÔNG XÁC NHẬN HỖ TRỢ DOWNSCALE" }
                    return@Thread
                }
                runOnUiThread { status.text = "ĐANG ÁP DỤNG GIÁ TRỊ ĐÃ YÊU CẦU..." }
                val result = commandService?.execute(command) ?: "-1\\nService unavailable"
                val exit = result.substringBefore("\\n").toIntOrNull() ?: -1
                val output = result.substringAfter("\\n", "")
                runOnUiThread {
                    if (exit == 0) {
                        enabled = true
                        status.text = "ĐÃ GỬI LỆNH • EXIT 0 (CHƯA XÁC MINH HIỆU LỰC)"
                    } else {
                        status.text = "LỆNH THẤT BẠI • EXIT $exit"
                        Toast.makeText(this, output.take(180).ifBlank { "Android từ chối lệnh." }, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "LỖI: ${e.javaClass.simpleName}" }
            }
        }.start()
    }

    private fun android.content.pm.PackageManager.getApplicationInfoOrNull(pkg: String) =
        try { getApplicationInfo(pkg, 0) } catch (_: PackageManager.NameNotFoundException) { null }

    private fun launchGame() {
        val intent = packageManager.getLaunchIntentForPackage(gamePackage)
        if (intent == null) Toast.makeText(this, "Không tìm thấy Free Fire VN.", Toast.LENGTH_LONG).show()
        else startActivity(intent)
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        if (serviceBinding || commandService != null) {
            try { Shizuku.unbindUserService(serviceArgs, serviceConnection, true) } catch (_: Exception) {}
        }
        super.onDestroy()
    }
}

private class BlackHoleView(context: android.content.Context) : View(context) {
    private val stars = List(72) { Star(Random.nextFloat(), Random.nextFloat(), Random.nextFloat() * 2.2f + 0.5f) }
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f

    data class Star(val x: Float, val y: Float, val radius: Float)


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        stars.forEachIndexed { i, star ->
            paint.color = Color.argb((100 + 100 * (0.5 + 0.5 * sin(phase + i)).toInt()).coerceIn(40, 200), 220, 220, 235)
            canvas.drawCircle(star.x * w, star.y * h, star.radius, paint)
        }
        val cx = w / 2f
        val cy = h / 2f
        val pulse = 1f + 0.035f * sin(phase * 1.4f)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 5f
        paint.color = Color.argb(100, 255, 45, 65)
        canvas.drawCircle(cx, cy, 57f * pulse, paint)
        paint.strokeWidth = 13f
        paint.color = Color.rgb(155, 24, 48)
        canvas.drawOval(cx - 62f, cy - 23f, cx + 62f, cy + 23f, paint)
        paint.style = Paint.Style.FILL
        paint.color = Color.BLACK
        canvas.drawCircle(cx, cy, 31f, paint)
        paint.color = Color.argb(110, 255, 80, 95)
        canvas.drawCircle(cx, cy, 37f + 3f * sin(phase), paint)
        paint.color = Color.BLACK
        canvas.drawCircle(cx, cy, 29f, paint)
        phase += 0.07f
        postInvalidateDelayed(40)
    }
}
