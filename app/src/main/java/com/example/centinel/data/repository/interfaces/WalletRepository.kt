package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.WalletDetailsView
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

interface WalletRepository {

    suspend fun upsertWallet(wallet: Wallet)

    suspend fun deleteWallet(wallet: Wallet)

    suspend fun restoreWallets(userId: String)

    suspend fun getWalletById(
        walletId: Long,
        userId: String
    ): Wallet?

    fun getWalletsByUser(userId: String): Flow<List<Wallet>>

    fun getWalletDetails(userId: String): Flow<List<WalletDetailsView>>

    fun getTotalNetBalance(userId: String): Flow<BigDecimal>

    fun searchByWalletName(
        userId: String,
        query: String
    ): Flow<List<WalletDetailsView>>
}