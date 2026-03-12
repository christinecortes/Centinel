package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Transaction
import com.example.centinel.data.local.view.TransactionDetailsView
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

interface TransactionRepository {

    suspend fun upsertTransaction(transaction: Transaction)

    suspend fun deleteTransaction(transaction: Transaction)

    suspend fun restoreTransactions(userId: String)

    suspend fun getTransactionById(
        transactionId: Long,
        userId: String
    ): Transaction?

    fun getAllTransactionDetails(userId: String): Flow<List<TransactionDetailsView>>

    suspend fun getTransactionDetails(
        transactionId: Long,
        userId: String
    ): TransactionDetailsView?

    fun getTransactionsByWallet(
        walletId: Long,
        userId: String
    ): Flow<List<Transaction>>

    suspend fun getBudgetSpent(
        userId: String,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal

    fun getBudgetTransactions(
        userId: String,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<TransactionDetailsView>>

    fun getTotalIncome(userId: String): Flow<BigDecimal>

    fun getTotalExpenses(userId: String): Flow<BigDecimal>

    fun searchByTransactionName(
        userId: String,
        query: String
    ): Flow<List<TransactionDetailsView>>

    suspend fun getTransactionsForExport(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<TransactionDetailsView>
}