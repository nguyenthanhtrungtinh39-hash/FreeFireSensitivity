package com.pyz.cache

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.text.DateFormat
import java.util.Date
import java.util.concurrent.TimeUnit
import rikka.shizuku.Shizuku

class MainActivity : Activity() {
    private val requestCode = 7106
    private lateinit var status: TextView
    private lateinit var result: TextView
    private lateinit var schedule: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(12, 12, 16)
        window.navigationBarColor = Color.rgb(12, 12, 16)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(22), dp(30), dp(22), dp(24))
            setBackgroundColor(Color.rgb(12, 12, 16))
        }
        fun text(value: String, size: Float, color: Int, bold: Boolean = false): TextView =
            TextView(this).apply {
                text = value
                textSize = size
                setTextColor(color)
                if (bold) setTypeface(null, android.graphics.Typeface.BOLD)
                setPadding(0, dp(7), 0, dp(7))
            }

        root.addView(text("PYZTECH  /  SYSTEM TOOLS", 12f, Color.rgb(255, 75, 75), true))
        root.addView(text("PyzCache", 34f, Color.WHITE, true))
        root.addView(text("Dọn bộ nhớ đệm theo lịch 6 giờ", 16f, Color.LTGRAY))
        status = text("Đang kiểm tra Shizuku…", 14f, Color.YELLOW)
        root.addView(status)

        val grant = Button(this).apply { text = "KẾT NỐI / CẤP QUYỀN SHIZUKU" }
        root.addView(grant)
        grant.setOnClickListener {
            if (!Shizuku.pingBinder()) {
                status.text = "Shizuku chưa chạy. Hãy khởi động Shizuku trước."
            } else if (Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED) {
                status.text = "Shizuku đã được cấp quyền."
            } else {
                Shizuku.requestPermission(requestCode)
            }
        }

        schedule = Switch(this).apply {
            text = "Tự động dọn mỗi 6 giờ"
            textSize = 16f
            setTextColor(Color.WHITE)
            setPadding(0, dp(18), 0, dp(12))
            isChecked = prefs().getBoolean("enabled", false)
        }
        root.addView(schedule)
        schedule.setOnCheckedChangeListener { _, enabled ->
            prefs().edit().putBoolean("enabled", enabled).apply()
            if (enabled) {
                val request = PeriodicWorkRequestBuilder<CacheWorker>(6, TimeUnit.HOURS).build()
                WorkManager.getInstance(this).enqueueUniquePeriodicWork(
                    "pyzcache_six_hour_clean",
                    ExistingPeriodicWorkPolicy.UPDATE,
                    request
                )
                status.text = "Đã bật lịch 6 giờ (Android có thể trì hoãn thời điểm chạy)."
            } else {
                WorkManager.getInstance(this).cancelUniqueWork("pyzcache_six_hour_clean")
                status.text = "Đã tắt lịch tự động."
            }
        }

        val clean = Button(this).apply { text = "DỌN CACHE NGAY" }
        root.addView(clean)
        clean.setOnClickListener {
            if (!Shizuku.pingBinder()) {
                status.text = "Shizuku chưa chạy."
            } else if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
                Shizuku.requestPermission(requestCode)
                status.text = "Hãy cấp quyền Shizuku rồi nhấn dọn lại."
            } else {
                WorkManager.getInstance(this).enqueue(OneTimeWorkRequestBuilder<CacheWorker>().build())
                status.text = "Đã gửi tác vụ dọn cache."
            }
        }

        root.addView(text("LẦN CHẠY GẦN NHẤT", 12f, Color.rgb(255, 75, 75), true))
        result = text("Chưa có lịch sử.", 14f, Color.LTGRAY)
        root.addView(result)
        root.addView(text(
            "PyzCache chỉ gọi lệnh dọn cache chính thức của Android. Không xóa dữ liệu ứng dụng, ảnh, tệp cá nhân hay thông tin đăng nhập. Lịch 6 giờ là lịch gần đúng; Shizuku phải hoạt động và có thể cần khởi động lại sau mỗi lần reboot.",
            12f, Color.GRAY
        ))
        setContentView(root)
        refresh()
        updateShizukuStatus()
    }

    override fun onResume() {
        super.onResume()
        refresh()
        updateShizukuStatus()
    }

    @Deprecated("Deprecated by Android")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == this.requestCode) updateShizukuStatus()
    }

    private fun updateShizukuStatus() {
        status.text = when {
            !Shizuku.pingBinder() -> "Shizuku chưa chạy."
            Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED -> "Shizuku đã kết nối và được cấp quyền."
            else -> "Shizuku đang chạy nhưng chưa được cấp quyền."
        }
    }

    private fun refresh() {
        val p = prefs()
        val last = p.getLong("last_run", 0L)
        val message = p.getString("last_result", "Chưa có lịch sử.") ?: "Chưa có lịch sử."
        result.text = if (last == 0L) message else
            DateFormat.getDateTimeInstance().format(Date(last)) + "\n" + message
        if (::schedule.isInitialized) schedule.isChecked = p.getBoolean("enabled", false)
    }

    private fun prefs() = getSharedPreferences("pyzcache", Context.MODE_PRIVATE)
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
