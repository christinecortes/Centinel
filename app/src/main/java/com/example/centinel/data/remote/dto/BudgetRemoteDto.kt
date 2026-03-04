package com.example.centinel.data.remote.dto

data class BudgetRemoteDto(
    val budgetId: String,
    val userId: String,
    val categoryId: String?,
    val name: String,
    val amountLimit: String,
    val note: String?,
    val startDate: Long,
    val endDate: Long?,
    val recurrence: String,
    val updatedAt: Long
)