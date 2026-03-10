package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.BudgetDao
import com.example.centinel.data.local.entity.Budget
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.dto.BudgetRemoteDto
import com.example.centinel.data.remote.mapper.BudgetRemoteMapper.toDto
import com.example.centinel.data.remote.mapper.BudgetRemoteMapper.toEntity
import com.example.centinel.data.repository.interfaces.BudgetRepository
import com.example.centinel.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class BudgetRepositoryImpl @Inject constructor(
    private val budgetDao: BudgetDao,
    private val remoteDataSource: FirestoreRemoteDataSource,
    @param:ApplicationScope private val scope: CoroutineScope
) : BudgetRepository {

    override suspend fun upsertBudget(budget: Budget) {
        budgetDao.upsert(budget)

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = budget.userId,
                    collection = "budgets",
                    documentId = budget.budgetId.toString(),
                    data = budget.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Budget push failed", e)
            }
        }
    }

    override suspend fun deleteBudget(budget: Budget) {
        budgetDao.delete(budget)

        scope.launch {
            try {
                remoteDataSource.delete(
                    userId = budget.userId,
                    collection = "budgets",
                    documentId = budget.budgetId.toString()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Budget delete failed", e)
            }
        }
    }

    override suspend fun restoreBudgets(userId: String) {
        try {
            val remoteBudgets = remoteDataSource.getCollection<BudgetRemoteDto>(
                userId,
                "budgets"
            )
            val entities = remoteBudgets.map { it.toEntity() }
            budgetDao.upsertAll(entities)

        } catch (e: Exception) {
            Log.w("SYNC", "Budget restore failed", e)
        }
    }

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