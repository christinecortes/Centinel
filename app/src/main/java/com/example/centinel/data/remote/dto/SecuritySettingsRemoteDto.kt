package com.example.centinel.data.remote.dto

data class SecuritySettingsRemoteDto(
    var userId: String = "",
    var pinEnabled: Boolean = false,
    var pinCode: String? = null,
    var biometricEnabled: Boolean = false
)