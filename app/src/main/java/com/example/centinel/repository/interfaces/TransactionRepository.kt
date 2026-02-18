package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.Transaction
import com.example.centinel.model.view.TransactionDetailsView
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

interface TransactionRepository {

    suspend fun upsertTransaction(transaction: Transaction)

    suspend fun deleteTransaction(transaction: Transaction)

    suspend fun getTransactionById(
        transactionId: Long,
        userId: Long
    ): Transaction?

    fun getAllTransactionDetails(userId: Long): Flow<List<TransactionDetailsView>>

    suspend fun getTransactionDetails(
        transactionId: Long,
        userId: Long
    ): TransactionDetailsView?

    fun getTransactionsByWallet(
        walletId: Long,
        userId: Long
    ): Flow<List<Transaction>>

    suspend fun getBudgetSpent(
        userId: Long,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal

    fun getBudgetTransactions(
        userId: Long,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<TransactionDetailsView>>

    suspend fun getTotalIncome(userId: Long): BigDecimal

    suspend fun getTotalExpenses(userId: Long): BigDecimal

    fun searchByTransactionName(
        userId: Long,
        query: String
    ): Flow<List<TransactionDetailsView>>
}