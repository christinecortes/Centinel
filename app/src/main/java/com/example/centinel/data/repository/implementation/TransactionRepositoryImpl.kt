package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.TransactionDao
import com.example.centinel.data.local.entity.Transaction
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.mapper.TransactionRemoteMapper.toDto
import com.example.centinel.data.repository.interfaces.TransactionRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao,
    private val remoteDataSource: FirestoreRemoteDataSource
) : TransactionRepository {

    override suspend fun upsertTransaction(transaction: Transaction) {
        transactionDao.upsert(transaction)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                remoteDataSource.push(
                    userId = transaction.userId,
                    collection = "transactions",
                    documentId = transaction.transactionId.toString(),
                    data = transaction.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Transaction push failed", e)
            }
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.delete(transaction)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                remoteDataSource.delete(
                    userId = transaction.userId,
                    collection = "transactions",
                    documentId = transaction.transactionId.toString()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Transaction delete failed", e)
            }
        }
    }

    override suspend fun getTransactionById(
        transactionId: Long,
        userId: String
    ) = transactionDao.getById(transactionId, userId)

    override fun getAllTransactionDetails(userId: String) =
        transactionDao.getAllTransactionDetails(userId)

    override suspend fun getTransactionDetails(
        transactionId: Long,
        userId: String
    ) = transactionDao.getTransactionDetails(transactionId, userId)

    override fun getTransactionsByWallet(
        walletId: Long,
        userId: String
    ) = transactionDao.getByWallet(walletId, userId)

    override suspend fun getBudgetSpent(
        userId: String,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ) = transactionDao.getBudgetSpent(userId, categoryId, startDate, endDate)

    override fun getBudgetTransactions(
        userId: String,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ) = transactionDao.getBudgetTransactions(userId, categoryId, startDate, endDate)

    override fun getTotalIncome(userId: String) =
        transactionDao.getTotalIncome(userId)

    override fun getTotalExpenses(userId: String) =
        transactionDao.getTotalExpenses(userId)

    override fun searchByTransactionName(
        userId: String,
        query: String
    ) = transactionDao.searchByTransactionName(userId, query)

}