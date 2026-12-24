package com.pyz.cache

import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Runs inside Shizuku's shell-privileged user-service process.
 * Only asks Android Package Manager to trim eligible cache; it never clears app data.
 */
class CacheShellService : ICacheShellService.Stub() {
    override fun trimCaches(): String {
        val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", "pm trim-caches 999G"))
        val stdout = BufferedReader(InputStreamReader(process.inputStream)).use { it.readText() }
        val stderr = BufferedReader(InputStreamReader(process.errorStream)).use { it.readText() }
        val exitCode = process.waitFor()
        return "exit=$exitCode\n" + (stdout + "\n" + stderr).trim().take(1200)
    }
}
