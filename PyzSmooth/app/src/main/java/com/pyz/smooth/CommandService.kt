package com.pyz.smooth

class CommandService : ICommandService.Stub() {
    override fun execute(command: String): String {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("sh", "-c", command))
            val stdout = process.inputStream.bufferedReader().readText()
            val stderr = process.errorStream.bufferedReader().readText()
            val code = process.waitFor()
            "$code\n" + (stderr.ifBlank { stdout })
        } catch (error: Exception) {
            "-1\n" + error.javaClass.simpleName + ": " + (error.message ?: "")
        }
    }
}
