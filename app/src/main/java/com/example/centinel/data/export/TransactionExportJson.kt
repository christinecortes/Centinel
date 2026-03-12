package com.example.centinel.data.export

import kotlinx.serialization.Serializable

@Serializable
data class TransactionExportJson(
    val date: String,
    val time: String,
    val name: String,
    val type: String,
    val wallet: String,
    val targetWallet: String?,
    val category: String?,
    val amount: String,
    val transferFee: String?,
    val note: String?
)