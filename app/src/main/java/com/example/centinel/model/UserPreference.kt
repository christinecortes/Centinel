package com.example.centinel.model

data class UserPreference(
    val preferenceId: Int,
    val userId: Int,
    val theme: Theme,
    val defaultWalletId: Int?,   // nullable: user may not have a wallet yet
    val currency: String,
    val nickname: String?        // optional
)