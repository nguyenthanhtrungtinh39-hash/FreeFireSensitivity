package com.pyz.smooth

/**
 * Shizuku user service restricted to the two fixed commands used by PyzSmooth.
 * Never pass arbitrary caller-provided shell text to the privileged process.
 */
class CommandService : ICommandService.Stub() {
    override fun execute(command: String): String {
        val allowedCommands = setOf(
            "cmd game help 2>&1",
            "cmd game set --downscale 2.90281773390 com.garena.ffvn"
        )
        if (command !in allowedCommands) {
            return "-2\nCommand not allowed"
        }

        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().use { it.readText() }
            val code = process.waitFor()
            "$code\n$output"
        } catch (error: Exception) {
            "-1\n${error.javaClass.simpleName}: ${error.message ?: ""}"
        }
    }
}
