package com.example.centinel.repository.interfaces

import com.example.centinel.model.local.entity.Budget
import com.example.centinel.model.local.view.BudgetDetailsView
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

    suspend fun upsertBudget(budget: Budget)

    suspend fun deleteBudget(budget: Budget)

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