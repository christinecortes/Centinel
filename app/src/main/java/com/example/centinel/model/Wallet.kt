package com.example.centinel.model

import java.math.BigDecimal
import java.time.LocalDateTime

data class Wallet(
    val walletId: Int,
    val userId: Int,
    val name: String,
    val balance: BigDecimal,
    val currency: String,
    val createdAt: LocalDateTime
)
