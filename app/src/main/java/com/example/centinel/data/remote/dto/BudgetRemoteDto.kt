package com.example.centinel.data.remote.dto

data class BudgetRemoteDto(
    var budgetId: String = "",
    var userId: String = "",
    var categoryId: String? = null,
    var name: String = "",
    var amountLimit: String = "0",
    var note: String? = null,
    var startDate: Long = 0L,
    var endDate: Long? = null,
    var recurrence: String = "",
    var updatedAt: Long = 0L
)