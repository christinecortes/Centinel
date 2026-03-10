package com.example.centinel.data.remote.dto

data class WalletRemoteDto(
    var walletId: String = "",
    var userId: String = "",
    var name: String = "",
    var initialBalance: String = "0",
    var currency: String = "",
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L
)