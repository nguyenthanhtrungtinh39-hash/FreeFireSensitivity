package com.pyz.cache

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.ServiceConnection
import android.os.IBinder
import androidx.work.Worker
import androidx.work.WorkerParameters
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import rikka.shizuku.Shizuku

class CacheWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        if (!Shizuku.pingBinder()) {
            saveResult("Bỏ qua: Shizuku chưa chạy. Khởi động lại Shizuku rồi thử lại.")
            return Result.retry()
        }
        if (Shizuku.checkSelfPermission() != PackageManager.PERMISSION_GRANTED) {
            saveResult("Bỏ qua: chưa cấp quyền Shizuku cho PyzCache.")
            return Result.failure()
        }

        val latch = CountDownLatch(1)
        var remote: ICacheShellService? = null
        val connection = object : ServiceConnection {
            override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
                remote = ICacheShellService.Stub.asInterface(service)
                latch.countDown()
            }
            override fun onServiceDisconnected(name: ComponentName?) {
                remote = null
            }
        }
        val args = Shizuku.UserServiceArgs(
            ComponentName(applicationContext, CacheShellService::class.java)
        ).daemon(false)
            .processNameSuffix("pyzcache")
            .debuggable(BuildConfig.DEBUG)
            .version(BuildConfig.VERSION_CODE)

        var bound = false
        return try {
            Shizuku.bindUserService(args, connection)
            bound = true
            if (!latch.await(20, TimeUnit.SECONDS)) {
                saveResult("Không kết nối được Shizuku UserService trong 20 giây.")
                Result.retry()
            } else {
                val output = remote?.trimCaches()
                    ?: throw IllegalStateException("UserService không trả về kết nối")
                if (output.startsWith("exit=0")) {
                    saveResult("Đã gửi yêu cầu Android dọn cache.\n$output")
                    Result.success()
                } else {
                    saveResult("Lệnh dọn cache không thành công.\n$output")
                    Result.retry()
                }
            }
        } catch (e: Exception) {
            saveResult("Không thể dọn cache: ${e.javaClass.simpleName}: ${e.message ?: "lỗi không rõ"}")
            Result.retry()
        } finally {
            if (bound) {
                try { Shizuku.unbindUserService(args, connection, false) } catch (_: Exception) { }
            }
        }
    }

    private fun saveResult(value: String) {
        applicationContext.getSharedPreferences("pyzcache", Context.MODE_PRIVATE)
            .edit().putString("last_result", value)
            .putLong("last_run", System.currentTimeMillis()).apply()
    }
}
