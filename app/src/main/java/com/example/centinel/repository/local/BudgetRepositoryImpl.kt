package com.example.centinel.repository.local

import com.example.centinel.dao.BudgetDao
import com.example.centinel.model.entity.Budget
import com.example.centinel.repository.interfaces.BudgetRepository
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao
) : BudgetRepository {

    override suspend fun upsertBudget(budget: Budget) =
        budgetDao.upsert(budget)

    override suspend fun deleteBudget(budget: Budget) =
        budgetDao.delete(budget)

    override fun getBudgetDetails(userId: Long) =
        budgetDao.getBudgetDetails(userId)

    override suspend fun getBudgetById(
        budgetId: Long,
        userId: Long
    ) = budgetDao.getBudgetById(budgetId, userId)

    override fun searchByBudgetName(
        userId: Long,
        query: String
    ) = budgetDao.searchByBudgetName(userId, query)

}