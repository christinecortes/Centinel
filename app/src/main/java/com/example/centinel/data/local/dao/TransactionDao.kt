package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.Transaction
import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.TransactionDetailsView
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.time.LocalDate

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: Transaction): Long

    @Upsert
    suspend fun upsert(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Upsert
    suspend fun upsertAll(transactions: List<Transaction>)

    @Query("""
        SELECT * FROM transactions
        WHERE transactionId = :id
        AND userId = :userId
    """)
    suspend fun getById(
        id: Long,
        userId: String
    ): Transaction?

    @Query("""
        SELECT * FROM transaction_details_view
        WHERE userId = :userId
        ORDER BY dateTime DESC
    """)
    fun getAllTransactionDetails(userId: String): Flow<List<TransactionDetailsView>>

    @Query("""
        SELECT * FROM transaction_details_view
        WHERE transactionId = :transactionId
        AND userId = :userId
    """)
    suspend fun getTransactionDetails(
        transactionId: Long,
        userId: String
    ): TransactionDetailsView?

    @Query("""
        SELECT * FROM transactions
        WHERE walletId = :walletId
        AND userId = :userId
        ORDER BY dateTime DESC
    """)
    fun getByWallet(
        walletId: Long,
        userId: String
    ): Flow<List<Transaction>>

    @Query("""
        SELECT COALESCE(SUM(amount), 0)
        FROM transactions
        WHERE userId = :userId
        AND transactionType = 'EXPENSE'
        AND categoryId = :categoryId
        AND date(dateTime) BETWEEN :startDate AND :endDate
    """)
    suspend fun getBudgetSpent(
        userId: String,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): BigDecimal

    @Query("""
        SELECT *
        FROM transaction_details_view
        WHERE userId = :userId
        AND transactionType = 'EXPENSE'
        AND categoryId = :categoryId
        AND date(dateTime) BETWEEN :startDate AND :endDate
        ORDER BY dateTime DESC
    """)
    fun getBudgetTransactions(
        userId: String,
        categoryId: Long,
        startDate: LocalDate,
        endDate: LocalDate
    ): Flow<List<TransactionDetailsView>>

    @Query("""
        SELECT printf('%.2f',
            COALESCE(SUM(CAST(amount AS NUMERIC)), 0)
        )
        FROM transactions
        WHERE userId = :userId
        AND transactionType = 'INCOME'
    """)
    fun getTotalIncome(userId: String): Flow<BigDecimal>

    @Query("""
        SELECT printf('%.2f',
            COALESCE(
                SUM(
                    CASE
                        WHEN transactionType = 'EXPENSE'
                            THEN CAST(amount AS NUMERIC)
                        WHEN transactionType = 'TRANSFER'
                            THEN CAST(COALESCE(transferFee, 0) AS NUMERIC)
                        ELSE 0
                    END
                ), 0
            )
        )
        FROM transactions
        WHERE userId = :userId
    """)
    fun getTotalExpenses(userId: String): Flow<BigDecimal>

    @Query("""
        SELECT * FROM transaction_details_view
        WHERE userId = :userId
        AND transactionName LIKE '%' || :query || '%'
        ORDER BY dateTime DESC
    """)
    fun searchByTransactionName(
        userId: String,
        query: String
    ): Flow<List<TransactionDetailsView>>

    @Query("""
        SELECT *
        FROM transaction_details_view
        WHERE userId = :userId
        AND date(dateTime) BETWEEN :startDate AND :endDate
        ORDER BY dateTime ASC
    """)
    suspend fun getTransactionsForExport(
        userId: String,
        startDate: LocalDate,
        endDate: LocalDate
    ): List<TransactionDetailsView>
}