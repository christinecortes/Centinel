package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Budget
import com.example.centinel.data.local.view.BudgetDetailsView
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

    suspend fun upsertBudget(budget: Budget)

    suspend fun deleteBudget(budget: Budget)

    suspend fun restoreBudgets(userId: String)

    fun getBudgetDetails(userId: String): Flow<List<BudgetDetailsView>>

    suspend fun getBudgetById(
        budgetId: Long,
        userId: String
    ): Budget?

    fun searchByBudgetName(
        userId: String,
        query: String
    ): Flow<List<BudgetDetailsView>>

}