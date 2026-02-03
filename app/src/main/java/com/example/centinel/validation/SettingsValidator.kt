package com.example.centinel.validation

object SettingsValidator {
    private const val MAX_NICKNAME_LENGTH = 15

    fun validateNickname(input: String): String? {
        if (input.isBlank()) return "Nickname cannot be empty"
        if (input.length > MAX_NICKNAME_LENGTH) return "Nickname cannot exceed $MAX_NICKNAME_LENGTH characters"
        return null
    }
}


