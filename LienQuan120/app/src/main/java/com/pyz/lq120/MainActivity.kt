package com.pyz.lq120

import android.app.Activity
import android.content.ComponentName
import android.content.ServiceConnection
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.os.IBinder
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private val gamePackage = "com.garena.game.kgvn"
    private val permissionCode = 1207
    private var service: ICommandService? = null
    private var binding = false
    private var pendingAction: String? = null
    private lateinit var status: TextView

    private val args by lazy {
        Shizuku.UserServiceArgs(ComponentName(packageName, CommandService::class.java.name))
            .daemon(false).processNameSuffix("lq120").debuggable(false).version(1)
    }

    private val connection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, binder: IBinder?) {
            service = ICommandService.Stub.asInterface(binder)
            binding = false
            val action = pendingAction
            pendingAction = null
            if (action != null) runAction(action)
            else status.text = "SHIZUKU ĐÃ KẾT NỐI"
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            service = null
            binding = false
            status.text = "MẤT KẾT NỐI SHIZUKU"
        }
    }

    private val permissionListener = Shizuku.OnRequestPermissionResultListener { request, result ->
        if (request == permissionCode) {
            if (result == PackageManager.PERMISSION_GRANTED) {
                status.text = "ĐÃ CẤP QUYỀN • NHẤN LẠI NÚT"
            } else {
                status.text = "CHƯA ĐƯỢC CẤP QUYỀN SHIZUKU"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(8, 5, 8)
        window.navigationBarColor = Color.rgb(8, 5, 8)
        Shizuku.addRequestPermissionResultListener(permissionListener)
        buildUi()
        status.text = "ĐANG CHỜ SHIZUKU"
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(32), dp(24), dp(24))
            background = GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                intArrayOf(Color.rgb(27, 8, 15), Color.rgb(7, 7, 11), Color.BLACK)
            )
        }

        val brand = text("PYZ LABS  /  ANDROID DISPLAY", 10f, 0xFFFF8295.toInt(), true)
        brand.letterSpacing = 0.16f
        root.addView(brand)

        val title = text("LIÊN QUÂN", 31f, Color.WHITE, true)
        title.gravity = Gravity.CENTER
        title.setPadding(0, dp(32), 0, dp(2))
        root.addView(title)

        val subtitle = text("120Hz DISPLAY ASSISTANT", 11f, 0xFFFF7B91.toInt(), true)
        subtitle.letterSpacing = 0.13f
        root.addView(subtitle)

        val panel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(24), dp(20), dp(24))
            background = rounded(0xFF17131B.toInt(), 0xFF713044.toInt(), 24)
        }
        val cap = text("MÀN HÌNH HIỆN TẠI", 10f, 0xFFB9AEB6.toInt(), true)
        panel.addView(cap)
        val refresh = text(maxRefresh().let { "%.0f Hz".format(it) }, 35f, Color.WHITE, true)
        refresh.gravity = Gravity.CENTER
        refresh.setPadding(0, dp(8), 0, dp(4))
        panel.addView(refresh)
        panel.addView(text("Mức cao nhất Android báo cáo cho thiết bị", 10f, 0xFF9B929A.toInt(), false))
        val panelParams = LinearLayout.LayoutParams(-1, -2)
        panelParams.topMargin = dp(30)
        root.addView(panel, panelParams)

        status = text("ĐANG KHỞI TẠO…", 10f, 0xFFFFA1AF.toInt(), true)
        status.gravity = Gravity.CENTER
        status.setPadding(0, dp(26), 0, dp(16))
        root.addView(status)

        root.addView(button("BẬT CHẾ ĐỘ 120Hz", true) { requestAction("apply") },
            LinearLayout.LayoutParams(-1, dp(54)))
        val restore = button("KHÔI PHỤC CÀI ĐẶT CŨ", false) { requestAction("restore") }
        val restoreParams = LinearLayout.LayoutParams(-1, dp(50))
        restoreParams.topMargin = dp(12)
        root.addView(restore, restoreParams)

        val launch = button("MỞ LIÊN QUÂN MOBILE  ↗", false) { launchGame() }
        val launchParams = LinearLayout.LayoutParams(-1, dp(50))
        launchParams.topMargin = dp(12)
        root.addView(launch, launchParams)

        val note = text(
            "Ứng dụng chỉ đặt ưu tiên tần số màn hình Android. " +
                "Không sửa dữ liệu game và không thể mở khóa FPS nếu Liên Quân hoặc thiết bị giới hạn.",
            10f, 0xFF9A929A.toInt(), false
        )
        note.gravity = Gravity.CENTER
        note.setPadding(dp(6), dp(22), dp(6), 0)
        root.addView(note)
        setContentView(root)
    }

    private fun text(value: String, size: Float, color: Int, bold: Boolean) =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            gravity = Gravity.CENTER_HORIZONTAL
        }

    private fun button(value: String, primary: Boolean, click: () -> Unit) =
        TextView(this).apply {
            text = value
            textSize = 12f
            letterSpacing = 0.06f
            gravity = Gravity.CENTER
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
            background = rounded(
                if (primary) 0xFF9C2948.toInt() else 0xFF211B23.toInt(),
                if (primary) 0xFFFF8CA3.toInt() else 0xFF65404D.toInt(), 16
            )
            setOnClickListener { click() }
        }

    private fun rounded(fill: Int, stroke: Int, radius: Int) = GradientDrawable().apply {
        setColor(fill)
        cornerRadius = dp(radius).toFloat()
        setStroke(dp(1), stroke)
    }

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()

    private fun maxRefresh(): Float {
        val modes = windowManager.defaultDisplay.supportedModes
        return modes.maxOfOrNull { it.refreshRate } ?: windowManager.defaultDisplay.refreshRate
    }

    private fun requestAction(action: String) {
        if (!Shizuku.pingBinder()) {
            status.text = "HÃY MỞ SHIZUKU TRƯỚC"
            Toast.makeText(this, "Khởi động Shizuku rồi cấp quyền cho ứng dụng.", Toast.LENGTH_LONG).show()
            return
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            Shizuku.requestPermission(permissionCode)
            status.text = "ĐANG CHỜ CẤP QUYỀN SHIZUKU"
            return
        }
        if (service == null) {
            pendingAction = action
            if (!binding) {
                binding = true
                try {
                    Shizuku.bindUserService(args, connection)
                    status.text = "ĐANG KẾT NỐI DỊCH VỤ…"
                } catch (e: Exception) {
                    binding = false
                    pendingAction = null
                    status.text = "KHÔNG KẾT NỐI ĐƯỢC SHIZUKU"
                }
            }
            return
        }
        runAction(action)
    }

    private fun runAction(action: String) {
        if (action == "apply" && maxRefresh() < 119f) {
            status.text = "MÀN HÌNH KHÔNG BÁO HỖ TRỢ 120Hz"
            return
        }
        Thread {
            try {
                val prefs = getSharedPreferences("display_backup", MODE_PRIVATE)
                if (action == "apply") {
                    val oldPeak = call("read_peak")
                    val oldMin = call("read_min")
                    if (!oldPeak.first || !oldMin.first) {
                        runOnUiThread { status.text = "KHÔNG ĐỌC ĐƯỢC CÀI ĐẶT HIỆN TẠI" }
                        return@Thread
                    }
                    if (!prefs.getBoolean("saved", false)) {
                        prefs.edit()
                            .putString("peak", oldPeak.second)
                            .putString("min", oldMin.second)
                            .putBoolean("saved", true)
                            .apply()
                    }
                    val peak = call("write_peak", "120.0")
                    val min = if (peak.first) call("write_min", "120.0") else Pair(false, "")
                    val verifyPeak = if (peak.first && min.first) call("read_peak") else Pair(false, "")
                    val verifyMin = if (peak.first && min.first) call("read_min") else Pair(false, "")
                    val valuesMatch = verifyPeak.first && verifyMin.first &&
                        verifyPeak.second.toFloatOrNull()?.let { it >= 119f } == true &&
                        verifyMin.second.toFloatOrNull()?.let { it >= 119f } == true
                    if (!peak.first || !min.first || !valuesMatch) {
                        restoreSaved(prefs)
                        val detail = "Ghi peak=${peak.second}; min=${min.second}; đọc lại peak=${verifyPeak.second}; min=${verifyMin.second}"
                        runOnUiThread { status.text = "REALME UI KHÔNG GIỮ 120Hz • $detail" }
                    } else {
                        val gameMode = call("game_performance")
                        val modeText = if (gameMode.first) "Game Mode Performance đã gửi" else "Game Mode không hỗ trợ: ${gameMode.second}"
                        runOnUiThread {
                            status.text = "ĐÃ XÁC MINH peak/min = 120Hz. $modeText. LƯU Ý: FPS còn do game quyết định."
                        }
                    }
                } else {
                    if (!prefs.getBoolean("saved", false)) {
                        runOnUiThread { status.text = "CHƯA CÓ BẢN SAO LƯU ĐỂ KHÔI PHỤC" }
                        return@Thread
                    }
                    if (restoreSaved(prefs)) {
                        prefs.edit().clear().apply()
                        runOnUiThread { status.text = "ĐÃ KHÔI PHỤC CÀI ĐẶT TRƯỚC ĐÓ" }
                    } else {
                        runOnUiThread { status.text = "KHÔI PHỤC CHƯA HOÀN TẤT" }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread { status.text = "LỖI: ${e.javaClass.simpleName}" }
            }
        }.start()
    }

    private fun call(action: String, value: String = ""): Pair<Boolean, String> {
        val result = service?.execute(action, value) ?: return Pair(false, "")
        val code = result.substringBefore("\n").toIntOrNull() ?: -1
        return Pair(code == 0, result.substringAfter("\n", "").trim())
    }

    private fun restoreSaved(prefs: android.content.SharedPreferences): Boolean {
        val peak = prefs.getString("peak", "null") ?: "null"
        val min = prefs.getString("min", "null") ?: "null"
        val peakOk = call("write_peak", if (peak == "null" || peak.isBlank()) "DELETE" else peak).first
        val minOk = call("write_min", if (min == "null" || min.isBlank()) "DELETE" else min).first
        return peakOk && minOk
    }

    private fun launchGame() {
        val intent = packageManager.getLaunchIntentForPackage(gamePackage)
        if (intent == null) {
            Toast.makeText(this, "Chưa tìm thấy Liên Quân Mobile VN.", Toast.LENGTH_LONG).show()
        } else startActivity(intent)
    }

    override fun onDestroy() {
        Shizuku.removeRequestPermissionResultListener(permissionListener)
        if (binding || service != null) {
            try { Shizuku.unbindUserService(args, connection, true) } catch (_: Exception) {}
        }
        super.onDestroy()
    }
}
