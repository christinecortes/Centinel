package com.example.centinel.data.repository.implementation

import com.example.centinel.data.local.dao.BudgetDao
import com.example.centinel.data.local.entity.Budget
import com.example.centinel.data.repository.interfaces.BudgetRepository
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao
) : BudgetRepository {

    override suspend fun upsertBudget(budget: Budget) =
        budgetDao.upsert(budget)

    override suspend fun deleteBudget(budget: Budget) =
        budgetDao.delete(budget)

    override fun getBudgetDetails(userId: String) =
        budgetDao.getBudgetDetails(userId)

    override suspend fun getBudgetById(
        budgetId: Long,
        userId: String
    ) = budgetDao.getBudgetById(budgetId, userId)

    override fun searchByBudgetName(
        userId: String,
        query: String
    ) = budgetDao.searchByBudgetName(userId, query)

}