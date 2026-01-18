package com.example.centinel.model

data class Category(
    val categoryId: Int,
    val userId: Int,
    val name: String,
    val transactionType: TransactionType,
    val icon: String?,
    val isDefault: Boolean
)

