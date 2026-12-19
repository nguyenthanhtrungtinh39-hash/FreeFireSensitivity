package com.pyz.lq120

/**
 * Executes only fixed display-refresh settings operations.
 * It never accepts arbitrary shell commands from the app UI.
 */
class CommandService : ICommandService.Stub() {
    override fun execute(action: String, value: String): String {
        val key = when (action) {
            "read_peak", "write_peak" -> "peak_refresh_rate"
            "read_min", "write_min" -> "min_refresh_rate"
            else -> return "-2\nAction not allowed"
        }

        val command = when (action) {
            "read_peak", "read_min" -> "settings get system $key"
            "write_peak", "write_min" -> {
                if (value == "DELETE") {
                    "settings delete system $key"
                } else {
                    val rate = value.toFloatOrNull()
                    if (rate == null || rate < 1f || rate > 240f) {
                        return "-2\nInvalid refresh rate"
                    }
                    "settings put system $key $value"
                }
            }
            else -> return "-2\nAction not allowed"
        }

        return try {
            val process = ProcessBuilder("sh", "-c", command)
                .redirectErrorStream(true)
                .start()
            val output = process.inputStream.bufferedReader().use { it.readText() }
            val code = process.waitFor()
            "$code\n${output.trim()}"
        } catch (error: Exception) {
            "-1\n${error.javaClass.simpleName}: ${error.message ?: ""}"
        }
    }
}
