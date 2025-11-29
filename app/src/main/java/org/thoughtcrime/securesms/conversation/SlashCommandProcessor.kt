package org.thoughtcrime.securesms.conversation

/**
 * Processes slash commands in message text
 */
object SlashCommandProcessor {
    
    private val COMMAND_LIST = listOf(
        "/help",
        "/clear", 
        "/status",
        "/debug",
        "/killme",
        "/autokill <seconds>"
    )
    
    /**
     * Checks if text starts with a slash command
     */
    fun isSlashCommand(text: String): Boolean {
        return text.startsWith("/")
    }
    
    /**
     * Processes slash command and returns result message
     */
    fun processCommand(command: String): String? {
        val parts = command.split(" ")
        val cmd = parts[0].lowercase()
        return when (cmd) {
            "/help" -> "Available commands: ${COMMAND_LIST.joinToString(", ")}"
            "/clear" -> null // Signal to clear compose text
            "/status" -> "Signal is running normally"

            "/killme" -> "KILLME_COMMAND"
            "/autokill" -> {
                if (parts.size == 2) {
                    val seconds = parts[1].toIntOrNull()
                    if (seconds != null && seconds > 0 && seconds <= 10800) {
                        "AUTOKILL_SET:$seconds"
                    } else {
                        "Invalid seconds. Use 1-10800 (3 hours max)"
                    }
                } else {
                    "AUTOKILL_TOGGLE"
                }
            }
            else -> if (command.startsWith("/")) "Unknown command: $command" else null
        }
    }
    
    /**
     * Intercepts message before sending to check for slash commands
     */
    fun interceptMessage(text: String): InterceptResult {
        val trimmed = text.trim()
        
        if (!isSlashCommand(trimmed)) {
            return InterceptResult.ALLOW
        }
        
        val result = processCommand(trimmed)
        return when {
            result == null -> InterceptResult.CLEAR_COMPOSE
            result == "KILLME_COMMAND" -> InterceptResult.KILLME
            result.startsWith("AUTOKILL_SET:") -> InterceptResult.AUTOKILL_SET(result.substringAfter(":").toInt())
            result == "AUTOKILL_TOGGLE" -> InterceptResult.AUTOKILL_TOGGLE
            else -> InterceptResult.SHOW_RESULT(result)
        }
    }
    
    sealed class InterceptResult {
        object ALLOW : InterceptResult()
        object CLEAR_COMPOSE : InterceptResult()
        data class SHOW_RESULT(val message: String) : InterceptResult()
        object KILLME : InterceptResult()
        data class AUTOKILL_SET(val seconds: Int) : InterceptResult()
        object AUTOKILL_TOGGLE : InterceptResult()
    }
}
