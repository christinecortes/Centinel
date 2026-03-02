package com.example.centinel.repository.local

import com.example.centinel.dao.WalletDao
import com.example.centinel.model.local.entity.Wallet
import com.example.centinel.model.local.view.WalletDetailsView
import com.example.centinel.repository.interfaces.WalletRepository
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val walletDao: WalletDao
) : WalletRepository {
    override suspend fun upsertWallet(wallet: Wallet) {
        walletDao.upsert(wallet)
    }

    override suspend fun deleteWallet(wallet: Wallet) {
        walletDao.delete(wallet)
    }

    override suspend fun getWalletById(
        walletId: Long,
        userId: String
    ): Wallet? {
        return walletDao.getById(walletId, userId)
    }

    override fun getWalletsByUser(userId: String): Flow<List<Wallet>> {
        return walletDao.getByUser(userId)
    }

    override fun getWalletDetails(userId: String): Flow<List<WalletDetailsView>> {
        return walletDao.getWalletDetails(userId)
    }

    override fun getTotalNetBalance(userId: String): Flow<BigDecimal> {
        return walletDao.getTotalNetBalance(userId)
    }

    override fun searchByWalletName(
        userId: String,
        query: String
    ) = walletDao.searchByWalletName(userId, query)

}