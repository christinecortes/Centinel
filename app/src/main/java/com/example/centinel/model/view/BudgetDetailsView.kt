package com.example.centinel.model.view

import androidx.room.DatabaseView
import com.example.centinel.model.Recurrence
import java.math.BigDecimal
import java.time.LocalDate

//@DatabaseView(
//    viewName = "budget_details_view",
//    value = """
//        SELECT
//            b.budgetId,
//            b.userId,
//            b.name AS budgetName,
//            b.amountLimit,
//            b.startDate,
//            b.endDate,
//            b.recurrence,
//            b.note,
//
//            c.name AS categoryName,
//            c.icon AS categoryIcon
//
//        FROM budgets b
//        JOIN categories c
//            ON b.categoryId = c.categoryId
//    """
//)
//data class BudgetDetailsView(
//    val budgetId: Long,
//    val userId: Long,
//    val budgetName: String,
//    val amountLimit: BigDecimal,
//    val startDate: LocalDate,
//    val endDate: LocalDate?,
//    val recurrence: Recurrence,
//    val note: String?,
//    val categoryName: String,
//    val categoryIcon: String?
//)

@DatabaseView(
    viewName = "budget_details_view",
    value = """
        SELECT
            b.budgetId,
            b.userId,
            b.name AS budgetName,
            b.amountLimit,
            b.startDate,
            b.endDate,
            b.recurrence,
            b.note,

            c.name AS categoryName,
            c.icon AS categoryIcon,

            COALESCE(SUM(
                CASE 
                    WHEN t.transactionType = 'EXPENSE' 
                    THEN t.amount 
                    ELSE 0 
                END
            ), 0) AS spent

        FROM budgets b

        LEFT JOIN categories c
            ON b.categoryId = c.categoryId

        LEFT JOIN transactions t
            ON t.categoryId = b.categoryId
            AND t.userId = b.userId
            AND date(t.dateTime) >= b.startDate
            AND (
                b.endDate IS NULL 
                OR date(t.dateTime) <= b.endDate
            )

        GROUP BY b.budgetId
    """
)
data class BudgetDetailsView(
    val budgetId: Long,
    val userId: Long,
    val budgetName: String,
    val amountLimit: BigDecimal,
    val startDate: LocalDate,
    val endDate: LocalDate?,
    val recurrence: Recurrence,
    val note: String?,
    val categoryName: String,
    val categoryIcon: String?,
    val spent: BigDecimal
)