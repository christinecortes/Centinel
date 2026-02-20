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
    fun getBudgetDetails(userId: String): Flow<List<BudgetDetailsView>>

    @Query("""
        SELECT * FROM budgets
        WHERE budgetId = :budgetId
        AND userId = :userId
    """)
    suspend fun getBudgetById(
        budgetId: Long,
        userId: String
    ): Budget?

    @Query("""
        SELECT * FROM budget_details_view
        WHERE userId = :userId
        AND budgetName LIKE '%' || :query || '%'
        ORDER BY budgetName ASC
    """)
    fun searchByBudgetName(
        userId: String,
        query: String
    ): Flow<List<BudgetDetailsView>>
}