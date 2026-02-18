package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.Budget
import com.example.centinel.model.entity.Transaction
import com.example.centinel.model.view.BudgetDetailsView
import kotlinx.coroutines.flow.Flow

interface BudgetRepository {

    suspend fun upsertBudget(budget: Budget)

    suspend fun deleteBudget(budget: Budget)

    fun getBudgetDetails(userId: Long): Flow<List<BudgetDetailsView>>

    suspend fun getBudgetById(
        budgetId: Long,
        userId: Long
    ): Budget?

    fun searchByBudgetName(
        userId: Long,
        query: String
    ): Flow<List<BudgetDetailsView>>

}