package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.Budget
import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.BudgetDetailsView
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {

    @Upsert
    suspend fun upsert(budget: Budget)

    @Delete
    suspend fun delete(budget: Budget)

    @Upsert
    suspend fun upsertAll(budgets: List<Budget>)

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