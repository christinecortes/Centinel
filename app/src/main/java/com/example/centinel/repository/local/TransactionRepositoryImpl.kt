package com.example.centinel.repository.local

import com.example.centinel.dao.TransactionDao
import com.example.centinel.model.entity.Transaction
import com.example.centinel.repository.interfaces.TransactionRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override suspend fun upsertTransaction(transaction: Transaction) =
        transactionDao.upsert(transaction)

    override suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.delete(transaction)

    override suspend fun getTransactionById(
        transactionId: Long,
        userId: Long
    ) = transactionDao.getById(transactionId, userId)

    override fun getAllTransactionDetails(userId: Long) =
        transactionDao.getAllTransactionDetails(userId)

    override suspend fun getTransactionDetails(
        transactionId: Long,
        userId: Long
    ) = transactionDao.getTransactionDetails(transactionId, userId)

    override fun getTransactionsByWallet(
        walletId: Long,
        userId: Long
    ) = transactionDao.getByWallet(walletId, userId)

    override suspend fun getBudgetSpent(
        userId: Long,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ) = transactionDao.getBudgetSpent(userId, categoryId, startDate, endDate)

    override fun getBudgetTransactions(
        userId: Long,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ) = transactionDao.getBudgetTransactions(userId, categoryId, startDate, endDate)

    override suspend fun getTotalIncome(userId: Long) =
        transactionDao.getTotalIncome(userId)

    override suspend fun getTotalExpenses(userId: Long) =
        transactionDao.getTotalExpenses(userId)

    override fun searchByTransactionName(
        userId: Long,
        query: String
    ) = transactionDao.searchByTransactionName(userId, query)

}