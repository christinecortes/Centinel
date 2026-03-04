package com.example.centinel.data.remote.dto

data class SecuritySettingsRemoteDto(
    val userId: String,
    val pinEnabled: Boolean,
    val pinCode: String?,
    val biometricEnabled: Boolean
)