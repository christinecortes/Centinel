package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.WalletDetailsView
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

@Dao
interface WalletDao {

    @Upsert
    suspend fun upsert(wallet: Wallet)

    @Delete
    suspend fun delete(wallet: Wallet)

    @Upsert
    suspend fun upsertAll(wallets: List<Wallet>)

    @Query("""
        SELECT * FROM wallets
        WHERE walletId = :walletId
        AND userId = :userId
    """)
    suspend fun getById(
        walletId: Long,
        userId: String
    ): Wallet?

    @Query("SELECT * FROM wallets WHERE userId = :userId")
    fun getByUser(userId: String): Flow<List<Wallet>>

    @Query("SELECT * FROM wallet_details_view WHERE userId = :userId")
    fun getWalletDetails(userId: String): Flow<List<WalletDetailsView>>

    @Query("""
        SELECT printf('%.2f',
            COALESCE(SUM(CAST(balance AS NUMERIC)), 0)
        )
        FROM wallet_details_view
        WHERE userId = :userId
    """)
    fun getTotalNetBalance(userId: String): Flow<BigDecimal>

    @Query("""
        SELECT * FROM wallet_details_view
        WHERE userId = :userId
        AND name LIKE '%' || :query || '%'
        ORDER BY balance DESC
    """)
    fun searchByWalletName(
        userId: String,
        query: String
    ): Flow<List<WalletDetailsView>>

}