package com.pyz.lq120

/**
 * Small allowlisted Shizuku service. It exposes only display settings
 * read/write and Android's documented game-mode command for this game.
 */
class CommandService : ICommandService.Stub() {
    override fun execute(action: String, value: String): String {
        val command = when (action) {
            "read_peak" -> "settings get system peak_refresh_rate"
            "read_min" -> "settings get system min_refresh_rate"
            "write_peak" -> settingCommand("peak_refresh_rate", value)
            "write_min" -> settingCommand("min_refresh_rate", value)
            "game_performance" -> "cmd game mode performance com.garena.game.kgvn"
            "game_standard" -> "cmd game mode standard com.garena.game.kgvn"
            "read_game_mode" -> "cmd game mode"
            else -> return "-2\nAction not allowed"
        } ?: return "-2\nInvalid setting value"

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

    private fun settingCommand(key: String, value: String): String? {
        if (value == "DELETE") return "settings delete system $key"
        val rate = value.toFloatOrNull() ?: return null
        if (rate < 1f || rate > 120f) return null
        return "settings put system $key $value"
    }
}
