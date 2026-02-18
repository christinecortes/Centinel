package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.Wallet
import com.example.centinel.model.view.WalletDetailsView
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal

interface WalletRepository {

    suspend fun upsertWallet(wallet: Wallet)

    suspend fun deleteWallet(wallet: Wallet)

    suspend fun getWalletById(
        walletId: Long,
        userId: Long
    ): Wallet?

    fun getWalletsByUser(userId: Long): Flow<List<Wallet>>

    fun getWalletDetails(userId: Long): Flow<List<WalletDetailsView>>

    suspend fun getTotalNetBalance(userId: Long): BigDecimal

    fun searchByWalletName(
        userId: Long,
        query: String
    ): Flow<List<WalletDetailsView>>
}