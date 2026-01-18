package com.example.centinel.model

import java.math.BigDecimal
import java.time.LocalDateTime

data class Transaction(
    val transactionId: Int,
    val userId: Int,
    val walletId: Int,
    val targetWalletId: Int?,        // TRANSFER only
    val dateTime: LocalDateTime,
    val name: String,
    val amount: BigDecimal,
    val transactionType: TransactionType,
    val note: String?,               // optional
    val categoryId: Int?,             // null for TRANSFER
    val transferFee: BigDecimal?,     // TRANSFER only
    val priceImage: String?           // EXPENSE only
)

