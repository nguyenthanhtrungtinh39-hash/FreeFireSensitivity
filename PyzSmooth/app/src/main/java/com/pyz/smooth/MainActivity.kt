package com.pyz.smooth

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.IBinder
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku
import kotlin.math.sin
import kotlin.random.Random

class MainActivity : Activity() {
    private lateinit var status: TextView
    private var reticleView: SharinganReticleView? = null
    private var enabled = false
    private val requestCode = 7301
    private val gamePackage = "com.garena.ffvn"
    private val command = "cmd game set --downscale 2.90281773390 $gamePackage"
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
            runOnUiThread { status.text = "SHIZUKU ĐÃ KẾT NỐI  •  SẴN SÀNG" }
        }
        override fun onServiceDisconnected(name: ComponentName?) {
            commandService = null
            serviceBinding = false
            runOnUiThread { status.text = "MẤT KẾT NỐI SHIZUKU" }
        }
    }
    private val permissionListener = Shizuku.OnRequestPermissionResultListener { code, grantResult ->
        if (code == requestCode) runOnUiThread {
            status.text = if (grantResult == PackageManager.PERMISSION_GRANTED) "ĐÃ CẤP QUYỀN  •  NHẤN KÍCH HOẠT LẠI" else "BẠN CHƯA CẤP QUYỀN SHIZUKU"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(3, 4, 9)
        window.navigationBarColor = Color.rgb(3, 4, 9)
        window.decorView.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        buildUi()
        Shizuku.addRequestPermissionResultListener(permissionListener)
        status.text = "ĐANG CHỜ SHIZUKU"
    }

    private fun buildUi() {
        val frame = FrameLayout(this).apply { setBackgroundColor(Color.rgb(2, 3, 8)) }
        frame.addView(MeteorBackground(this), FrameLayout.LayoutParams(-1, -1))

        val scroll = ScrollView(this).apply {
            isFillViewport = true
            overScrollMode = View.OVER_SCROLL_NEVER
            clipToPadding = false
            setPadding(0, dp(12), 0, dp(20))
            background = null
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(14), dp(22), dp(20))
        }

        val topLine = LinearLayout(this).apply {
            gravity = Gravity.CENTER_VERTICAL
            orientation = LinearLayout.HORIZONTAL
        }
        val logo = TextView(this).apply {
            text = "PZ"; textSize = 12f; letterSpacing = 0.12f
            gravity = Gravity.CENTER; setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            background = roundBg(Color.rgb(75, 29, 68), Color.argb(180, 204, 112, 255), 18f)
        }
        topLine.addView(logo, LinearLayout.LayoutParams(dp(38), dp(38)))
        val brand = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(10), 0, 0, 0)
        }
        brand.addView(label("PYZ LABS", 11f, Color.WHITE, true))
        brand.addView(label("ANDROID PERFORMANCE", 8f, 0xFF9297AA.toInt(), false))
        topLine.addView(brand)
        val live = TextView(this).apply {
            text = "●  LIVE"; textSize = 9f; letterSpacing = 0.08f
            setTextColor(0xFF83F2C1.toInt()); gravity = Gravity.CENTER
            background = roundBg(0x222EE6A5, 0x665BE5B0, 20f)
            setPadding(dp(12), dp(7), dp(12), dp(7))
        }
        topLine.addView(View(this), LinearLayout.LayoutParams(0, 1, 1f))
        topLine.addView(live)
        content.addView(topLine, LinearLayout.LayoutParams(-1, dp(44)))

        val hero = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(22), dp(18), dp(22))
            background = glassBg(0x171A2134, 0x557B83A5, 28f)
        }
        hero.addView(AvatarView(this), LinearLayout.LayoutParams(dp(116), dp(116)))
        val title = label("PYZSMOOTH", 27f, Color.WHITE, true).apply {
            letterSpacing = 0.16f; gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(2))
        }
        hero.addView(title)
        hero.addView(label("COSMIC EDITION  /  FF VIETNAM", 9f, 0xFFB6A6CE.toInt(), false).apply {
            gravity = Gravity.CENTER; letterSpacing = 0.12f
        })
        hero.addView(label("Tinh chỉnh hiển thị • Giao diện thiên hà", 10f, 0xFF8D94A8.toInt(), false).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(10), 0, 0)
        })
        val heroParams = LinearLayout.LayoutParams(-1, -2)
        heroParams.topMargin = dp(22)
        content.addView(hero, heroParams)

        val featureCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(18), dp(18), dp(18))
            background = glassBg(0x1D242A3C, 0x665D6682, 24f)
        }
        val featureTop = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val orb = TextView(this).apply {
            text = "✦"; textSize = 24f; gravity = Gravity.CENTER
            setTextColor(0xFFFF8CCB.toInt())
            background = roundBg(0x333F1F48, 0x887D426F.toInt(), 16f)
        }
        featureTop.addView(orb, LinearLayout.LayoutParams(dp(48), dp(48)))
        val featureNames = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(12), 0, 0, 0)
        }
        featureNames.addView(label("NHẸ TÂM", 19f, Color.WHITE, true))
        featureNames.addView(label("DISPLAY SCALE CONTROL", 8f, 0xFF9CA4B8.toInt(), false))
        featureTop.addView(featureNames)
        featureCard.addView(featureTop)
        status = label("ĐANG KHỞI TẠO SHIZUKU…", 10f, 0xFFFF9CB4.toInt(), true).apply {
            gravity = Gravity.CENTER
            setPadding(dp(8), dp(15), dp(8), dp(12))
        }
        featureCard.addView(status)
        val toggle = actionButton("KÍCH HOẠT NHẸ TÂM", true) { toggleOptimization() }
        featureCard.addView(toggle, LinearLayout.LayoutParams(-1, dp(52)))
        val launch = actionButton("MỞ FREE FIRE VN  ↗", false) { launchGame() }
        val launchParams = LinearLayout.LayoutParams(-1, dp(48))
        launchParams.topMargin = dp(10)
        featureCard.addView(launch, launchParams)
        val reticle = actionButton("BẬT / TẮT MANGEKYO OVERLAY", false) { toggleReticle() }
        val reticleParams = LinearLayout.LayoutParams(-1, dp(48))
        reticleParams.topMargin = dp(10)
        featureCard.addView(reticle, reticleParams)
        val featureParams = LinearLayout.LayoutParams(-1, -2)
        featureParams.topMargin = dp(16)
        content.addView(featureCard, featureParams)

        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(14), dp(16), dp(14), dp(4))
        }
        footer.addView(label("BLACK SPACE  •  LIQUID GLASS  •  METEOR FLOW", 8f, 0xFF83899D.toInt(), true).apply {
            gravity = Gravity.CENTER; letterSpacing = 0.08f
        })
        footer.addView(label("Chỉ thay đổi độ phân giải render nếu thiết bị hỗ trợ.", 9f, 0xFF777E91.toInt(), false).apply {
            gravity = Gravity.CENTER; setPadding(0, dp(7), 0, 0)
        })
        content.addView(footer, LinearLayout.LayoutParams(-1, -2))
        scroll.addView(content)
        frame.addView(scroll, FrameLayout.LayoutParams(-1, -1))
        setContentView(frame)
    }

    private fun label(textValue: String, size: Float, color: Int, bold: Boolean) = TextView(this).apply {
        text = textValue
        textSize = size
        setTextColor(color)
        typeface = Typeface.create(if (bold) "sans-serif" else "sans-serif-light", if (bold) Typeface.BOLD else Typeface.NORMAL)
    }

    private fun actionButton(textValue: String, primary: Boolean, action: () -> Unit) = TextView(this).apply {
        text = textValue
        textSize = 12f
        letterSpacing = 0.07f
        gravity = Gravity.CENTER
        setTextColor(Color.WHITE)
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
        background = if (primary) glassBg(0xCC752C68.toInt(), 0xFFDE81C4.toInt(), 18f)
            else glassBg(0x332B3348, 0x887E8AA8.toInt(), 18f)
        elevation = dp(3).toFloat()
        setOnClickListener { action() }
    }

    private fun glassBg(fill: Int, stroke: Int, radius: Float) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radius.toInt()).toFloat()
        setColor(fill)
        setStroke(dp(1), stroke)
    }

    private fun roundBg(fill: Int, stroke: Int, radius: Float) = GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = dp(radius.toInt()).toFloat()
        setColor(fill)
        setStroke(dp(1), stroke)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun toggleOptimization() {
        if (!Shizuku.pingBinder()) {
            status.text = "CHƯA KẾT NỐI SHIZUKU"
            Toast.makeText(this, "Hãy khởi động Shizuku trước.", Toast.LENGTH_LONG).show()
            return
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(requestCode)
            status.text = "ĐANG CHỜ CẤP QUYỀN"
            return
        }
        if (enabled) {
            status.text = "CHƯA CÓ LỆNH KHÔI PHỤC MẶC ĐỊNH AN TOÀN"
            Toast.makeText(this, "Không tự đoán lệnh hoàn tác.", Toast.LENGTH_LONG).show()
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
                } catch (_: Exception) {
                    serviceBinding = false
                    status.text = "KHÔNG THỂ KẾT NỐI DỊCH VỤ SHIZUKU"
                }
            } else status.text = "ĐANG KẾT NỐI DỊCH VỤ..."
            return
        }
        status.text = "ĐANG KIỂM TRA HỖ TRỢ..."
        Thread {
            try {
                val help = commandService?.execute("cmd game help 2>&1") ?: "-1\nService unavailable"
                val helpExit = help.substringBefore("\n").toIntOrNull() ?: -1
                val helpText = help.substringAfter("\n", "")
                if (helpExit != 0 || !helpText.lowercase().contains("downscale")) {
                    runOnUiThread { status.text = "ANDROID KHÔNG XÁC NHẬN HỖ TRỢ DOWNSCALE" }
                    return@Thread
                }
                runOnUiThread { status.text = "ĐANG ÁP DỤNG GIÁ TRỊ ĐÃ YÊU CẦU..." }
                val result = commandService?.execute(command) ?: "-1\nService unavailable"
                val exit = result.substringBefore("\n").toIntOrNull() ?: -1
                val output = result.substringAfter("\n", "")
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


    private fun toggleReticle() {
        if (reticleView != null) {
            removeReticle()
            Toast.makeText(this, "Đã tắt tâm ảo.", Toast.LENGTH_SHORT).show()
            return
        }
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Cấp quyền hiển thị trên ứng dụng khác để bật tâm ảo.", Toast.LENGTH_LONG).show()
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        try {
            val overlay = SharinganReticleView(this)
            val params = WindowManager.LayoutParams(
                dp(148), dp(148),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.CENTER }
            (getSystemService(WINDOW_SERVICE) as WindowManager).addView(overlay, params)
            reticleView = overlay
            Toast.makeText(this, "Mangekyo overlay đang bật.", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            reticleView = null
            Toast.makeText(this, "Không thể bật overlay: ${e.javaClass.simpleName}", Toast.LENGTH_LONG).show()
        }
    }

    private fun removeReticle() {
        reticleView?.let {
            try { (getSystemService(WINDOW_SERVICE) as WindowManager).removeView(it) } catch (_: Exception) {}
        }
        reticleView = null
    }

    private fun launchGame() {
        val intent = packageManager.getLaunchIntentForPackage(gamePackage)
        if (intent == null) Toast.makeText(this, "Không tìm thấy Free Fire VN.", Toast.LENGTH_LONG).show()
        else startActivity(intent)
    }

    override fun onDestroy() {
        removeReticle()
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        if (serviceBinding || commandService != null) {
            try { Shizuku.unbindUserService(serviceArgs, serviceConnection, true) } catch (_: Exception) {}
        }
        super.onDestroy()
    }
}

private class AvatarView(context: android.content.Context) : View(context) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var phase = 0f
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(width, height) * 0.43f
        p.style = Paint.Style.FILL
        p.shader = RadialGradient(cx, cy, r, intArrayOf(0xFF6C3E91.toInt(), 0xFF211B3D.toInt(), 0xFF070A16.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawCircle(cx, cy, r, p)
        p.shader = null
        p.style = Paint.Style.STROKE
        p.strokeWidth = 2.4f
        p.color = 0xFFED9DE5.toInt()
        canvas.drawCircle(cx, cy, r * (0.88f + 0.025f * sin(phase)), p)
        p.strokeWidth = 1.5f
        p.color = 0x8878DFFF.toInt()
        canvas.save()
        canvas.rotate(-24f + 8f * sin(phase), cx, cy)
        canvas.drawOval(cx - r * 1.12f, cy - r * 0.34f, cx + r * 1.12f, cy + r * 0.34f, p)
        canvas.restore()
        p.style = Paint.Style.FILL
        p.color = Color.WHITE
        p.textAlign = Paint.Align.CENTER
        p.typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
        p.textSize = r * 0.95f
        canvas.drawText("P", cx, cy + r * 0.34f, p)
        p.color = 0xFFFFA8E8.toInt()
        canvas.drawCircle(cx + r * 0.75f, cy - r * 0.45f, 4f, p)
        phase += 0.035f
        postInvalidateDelayed(32)
    }
}

private class MeteorBackground(context: android.content.Context) : View(context) {
    private data class Meteor(var x: Float, var y: Float, var speed: Float, var length: Float, var width: Float, var alpha: Int)
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private val random = Random(2026)
    private val meteors = List(34) {
        Meteor(random.nextFloat(), random.nextFloat(), 0.003f + random.nextFloat() * 0.009f,
            0.045f + random.nextFloat() * 0.12f, 0.7f + random.nextFloat() * 1.8f,
            70 + random.nextInt(150))
    }
    private var tick = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        p.style = Paint.Style.FILL
        p.shader = RadialGradient(w * 0.52f, h * 0.48f, h * 0.8f,
            intArrayOf(0xFF111426.toInt(), 0xFF070A13.toInt(), Color.BLACK), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, w, h, p)
        p.shader = null
        meteors.forEachIndexed { i, m ->
            val sway = sin(tick * 0.7f + i) * 0.012f
            val x = (m.x + sway) * w
            val y = m.y * h
            val tailY = (m.y - m.length) * h
            p.strokeWidth = m.width
            p.strokeCap = Paint.Cap.ROUND
            p.shader = android.graphics.LinearGradient(x, tailY, x, y,
                intArrayOf(Color.TRANSPARENT, Color.argb(m.alpha, 125, 178, 255), Color.argb((m.alpha * 0.75f).toInt(), 240, 220, 255)),
                floatArrayOf(0f, 0.72f, 1f), Shader.TileMode.CLAMP)
            canvas.drawLine(x, tailY, x, y, p)
            p.shader = null
            p.color = Color.argb(m.alpha, 230, 240, 255)
            canvas.drawCircle(x, y, m.width * 1.5f, p)
            m.y += m.speed
            if (m.y > 1.12f) {
                m.y = -m.length
                m.x = random.nextFloat()
                m.speed = 0.003f + random.nextFloat() * 0.009f
            }
        }
        tick += 0.025f
        postInvalidateDelayed(24)
    }
}


/** Decorative, non-interactive center reticle. It never reads or controls game input. */
private class SharinganReticleView(context: android.content.Context) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private var angle = 0f

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val r = minOf(width, height) * 0.39f
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2.2f
        paint.color = 0xFFFF263F.toInt()
        paint.setShadowLayer(13f, 0f, 0f, 0xFFFF1735.toInt())
        canvas.drawCircle(cx, cy, r, paint)
        canvas.drawCircle(cx, cy, r * 0.72f, paint)
        canvas.save()
        canvas.rotate(angle, cx, cy)
        for (i in 0 until 3) {
            canvas.save()
            canvas.rotate(i * 120f, cx, cy)
            val blade = Path().apply {
                moveTo(cx, cy - r * 0.12f)
                cubicTo(cx + r * 0.10f, cy - r * 0.36f, cx + r * 0.42f, cy - r * 0.52f, cx + r * 0.18f, cy - r * 0.73f)
                cubicTo(cx + r * 0.05f, cy - r * 0.83f, cx - r * 0.08f, cy - r * 0.69f, cx - r * 0.04f, cy - r * 0.53f)
                close()
            }
            paint.style = Paint.Style.FILL
            canvas.drawPath(blade, paint)
            canvas.restore()
        }
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        canvas.drawCircle(cx, cy, r * 0.23f, paint)
        paint.style = Paint.Style.FILL
        canvas.drawCircle(cx, cy, r * 0.075f, paint)
        canvas.restore()
        paint.clearShadowLayer()
        angle = (angle + 1.15f) % 360f
        postInvalidateDelayed(16)
    }
}
