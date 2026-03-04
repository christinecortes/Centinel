package com.example.centinel.data.remote.dto

data class WalletRemoteDto(
    val walletId: String,
    val userId: String,
    val name: String,
    val initialBalance: String,
    val currency: String,
    val createdAt: Long,
    val updatedAt: Long
)