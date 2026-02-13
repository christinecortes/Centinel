package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.entity.Transaction
import com.example.centinel.model.view.TransactionDetailsView
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {

    @Insert
    suspend fun insert(transaction: Transaction): Long

    @Upsert
    suspend fun upsert(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT * FROM transactions WHERE transactionId = :id")
    suspend fun getById(id: Long): Transaction?

    @Query("""
        SELECT * FROM transaction_details_view
        WHERE userId = :userId
        ORDER BY dateTime DESC
    """)
    fun getAllTransactionDetails(userId: Long): Flow<List<TransactionDetailsView>>

    @Query("""
        SELECT * FROM transaction_details_view
        WHERE transactionId = :transactionId
    """)
    suspend fun getTransactionDetails(
        transactionId: Long
    ): TransactionDetailsView?

    @Query("""
        SELECT * FROM transactions
        WHERE walletId = :walletId
        ORDER BY dateTime DESC
    """)
    fun getByWallet(walletId: Long): Flow<List<Transaction>>
}