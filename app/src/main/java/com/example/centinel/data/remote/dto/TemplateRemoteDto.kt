package com.example.centinel.data.remote.dto

data class TemplateRemoteDto(
    val templateId: String,
    val userId: String,
    val templateName: String,
    val transactionName: String,
    val amount: String,
    val walletId: String,
    val targetWalletId: String?,
    val transactionType: String,
    val categoryId: String?,
    val note: String?,
    val transferFee: String?,
    val updatedAt: Long
)