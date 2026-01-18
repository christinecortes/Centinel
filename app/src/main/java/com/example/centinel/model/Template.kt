package com.example.centinel.model

import java.math.BigDecimal

data class Template(
    val templateId: Int,
    val userId: Int,
    val templateName: String,
    val transactionName: String,
    val amount: BigDecimal,
    val walletId: Int,
    val targetWalletId: Int?,          // TRANSFER only
    val transactionType: TransactionType,
    val categoryId: Int?,              // null for TRANSFER
    val note: String?,                 // optional
    val transferFee: BigDecimal?       // TRANSFER only
)