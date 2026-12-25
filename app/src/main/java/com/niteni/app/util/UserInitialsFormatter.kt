package com.niteni.app.util

object UserInitialsFormatter {
    fun fromName(name: String, fallback: String = "N"): String {
        val initials = name.trim()
            .split(Regex("\\s+"))
            .mapNotNull { token -> token.firstOrNull { it.isLetterOrDigit() } }
            .take(2)
            .joinToString(separator = "") { it.uppercase() }

        return initials.ifEmpty { fallback.trim().take(2).uppercase().ifEmpty { "N" } }
    }
}
