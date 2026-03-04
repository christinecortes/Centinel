package com.example.centinel.data.remote.dto

data class TransactionRemoteDto(
    val transactionId: String,
    val userId: String,
    val walletId: String,
    val targetWalletId: String?,
    val dateTime: Long,
    val name: String,
    val amount: String,
    val transactionType: String,
    val note: String?,
    val categoryId: String?,
    val transferFee: String?,
    val priceImage: String?,
    val updatedAt: Long
)