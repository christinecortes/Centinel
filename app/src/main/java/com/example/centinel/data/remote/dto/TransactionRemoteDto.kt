package com.example.centinel.data.remote.dto

data class TransactionRemoteDto(
    var transactionId: String = "",
    var userId: String = "",
    var walletId: String = "",
    var targetWalletId: String? = null,
    var dateTime: Long = 0L,
    var name: String = "",
    var amount: String = "0",
    var transactionType: String = "",
    var note: String? = null,
    var categoryId: String? = null,
    var transferFee: String? = null,
    var priceImage: String? = null,
    var updatedAt: Long = 0L
)