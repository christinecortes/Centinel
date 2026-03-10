package com.example.centinel.data.remote.dto

data class UserPreferenceRemoteDto(
    var userId: String = "",
    var theme: String = "",
    var defaultWalletId: String? = null,
    var currency: String = "",
    var nickname: String? = null
)