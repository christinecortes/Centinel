package com.example.centinel.data.remote.dto

data class WalletRemoteDto(
    val walletId: Long = 0,
    val name: String = "",
    val initialBalance: String = "0",
    val currency: String = "",
    val createdAt: Long = 0L // epoch millis
)