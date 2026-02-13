package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.Transaction
import com.example.centinel.model.view.TransactionDetailsView
import kotlinx.coroutines.flow.Flow

interface TransactionRepository {

    suspend fun upsertTransaction(transaction: Transaction)

    suspend fun deleteTransaction(transaction: Transaction)

    suspend fun getTransactionById(transactionId: Long): Transaction?

    fun getAllTransactionDetails(userId: Long): Flow<List<TransactionDetailsView>>

    suspend fun getTransactionDetails(transactionId: Long): TransactionDetailsView?

    fun getTransactionsByWallet(walletId: Long): Flow<List<Transaction>>
}