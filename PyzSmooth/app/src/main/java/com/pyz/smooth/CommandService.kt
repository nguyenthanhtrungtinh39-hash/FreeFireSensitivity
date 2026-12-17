package com.pyz.smooth

import rikka.shizuku.Shizuku

class CommandService : ICommandService.Stub() {
    override fun execute(command: String): String {
        return try {
            val p = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val stdout = p.inputStream.bufferedReader().readText()
            val stderr = p.errorStream.bufferedReader().readText()
            val code = p.waitFor()
            "$code\\n" + (stderr.ifBlank { stdout })
        } catch (e: Exception) {
            "-1\\n${e.javaClass.simpleName}: ${e.message.orEmpty()}"
        }
    }
}
