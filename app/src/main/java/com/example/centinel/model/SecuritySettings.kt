package com.example.centinel.model

data class SecuritySettings(
    val settingsId: Int,
    val userId: Int,
    val pinEnabled: Boolean,
    val pinCode: String?,        // nullable if pinEnabled = false
    val biometricEnabled: Boolean
)