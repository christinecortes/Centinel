package com.example.centinel.model

import java.math.BigDecimal
import java.time.LocalDate

data class Budget(
    val budgetId: Int,
    val userId: Int,
    val categoryId: Int,
    val name: String,
    val amountLimit: BigDecimal,
    val note: String?,                // optional
    val startDate: LocalDate,
    val endDate: LocalDate?,           // optional (open-ended)
    val recurrence: Recurrence
)

