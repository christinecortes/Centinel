package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.entity.Budget
import com.example.centinel.model.entity.Transaction
import com.example.centinel.model.view.BudgetDetailsView
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDateTime

@Dao
interface BudgetDao {

    @Upsert
    suspend fun upsert(budget: Budget)

    @Delete
    suspend fun delete(budget: Budget)

    @Query("""
        SELECT * FROM budget_details_view
        WHERE userId = :userId
    """)
    fun getBudgetDetails(userId: Long): Flow<List<BudgetDetailsView>>

    @Query("""
        SELECT * FROM budgets
        WHERE budgetId = :budgetId
    """)
    suspend fun getBudgetById(budgetId: Long): Budget?

    @Query("""
        SELECT COALESCE(SUM(t.amount), 0)
        FROM transactions t
        WHERE t.categoryId = :categoryId
        AND t.dateTime BETWEEN :start AND :end
    """)
    suspend fun getSpentForBudget(
        categoryId: Long,
        start: LocalDateTime,
        end: LocalDateTime
    ): BigDecimal

    @Query("""
        SELECT t.*
        FROM transactions t
        WHERE t.categoryId = :categoryId
        AND t.userId = :userId
        ORDER BY t.dateTime DESC
    """)
    fun getTransactionsForBudget(
        userId: Long,
        categoryId: Long
    ): Flow<List<Transaction>>
}