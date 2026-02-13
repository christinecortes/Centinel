package com.example.centinel.repository.local

import com.example.centinel.dao.TransactionDao
import com.example.centinel.model.entity.Transaction
import com.example.centinel.repository.interfaces.TransactionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class TransactionRepositoryImpl @Inject constructor(
    private val transactionDao: TransactionDao
) : TransactionRepository {

    override suspend fun upsertTransaction(transaction: Transaction) =
        transactionDao.upsert(transaction)

    override suspend fun deleteTransaction(transaction: Transaction) =
        transactionDao.delete(transaction)

    override suspend fun getTransactionById(transactionId: Long) =
        transactionDao.getById(transactionId)

    override fun getAllTransactionDetails(userId: Long) =
        transactionDao.getAllTransactionDetails(userId)

    override suspend fun getTransactionDetails(transactionId: Long) =
        transactionDao.getTransactionDetails(transactionId)

    override fun getTransactionsByWallet(walletId: Long): Flow<List<Transaction>> {
        return transactionDao.getByWallet(walletId)
    }
}