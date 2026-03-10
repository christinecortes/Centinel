package com.example.centinel.data.remote.dto

data class TemplateRemoteDto(
    var templateId: String = "",
    var userId: String = "",
    var templateName: String = "",
    var transactionName: String = "",
    var amount: String = "0",
    var walletId: String = "",
    var targetWalletId: String? = null,
    var transactionType: String = "",
    var categoryId: String? = null,
    var note: String? = null,
    var transferFee: String? = null,
    var updatedAt: Long = 0L
)