package com.example.centinel.model.local.view

import androidx.room.DatabaseView
import com.example.centinel.model.Recurrence
import java.math.BigDecimal
import java.time.LocalDate

@DatabaseView(
    viewName = "budget_details_view",
    value = """
        SELECT
            b.budgetId,
            b.userId,
            b.categoryId,
            b.name AS budgetName,
            b.amountLimit,
            b.startDate,
            b.endDate,
            b.recurrence,
            b.note,

            c.name AS categoryName,
            c.icon AS categoryIcon

        FROM budgets b
        LEFT JOIN categories c
            ON b.categoryId = c.categoryId
    """
)
data class BudgetDetailsView(
    val budgetId: Long,
    val userId: String,
    val categoryId: Long?,
    val budgetName: String,
    val amountLimit: BigDecimal,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val recurrence: Recurrence,
    val note: String?,
    val categoryName: String?,
    val categoryIcon: String?
)