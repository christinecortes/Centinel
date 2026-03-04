package com.example.centinel.data.remote.dto

data class UserPreferenceRemoteDto(
    val userId: String,
    val theme: String,
    val defaultWalletId: String?,
    val currency: String,
    val nickname: String?
)