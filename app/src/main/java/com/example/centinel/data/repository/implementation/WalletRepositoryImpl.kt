package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.WalletDao
import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.WalletDetailsView
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.dto.TemplateRemoteDto
import com.example.centinel.data.remote.dto.TransactionRemoteDto
import com.example.centinel.data.remote.dto.WalletRemoteDto
import com.example.centinel.data.remote.mapper.WalletRemoteMapper.toDto
import com.example.centinel.data.remote.mapper.WalletRemoteMapper.toEntity
import com.example.centinel.data.repository.interfaces.WalletRepository
import com.example.centinel.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import java.math.BigDecimal
import javax.inject.Inject

class WalletRepositoryImpl @Inject constructor(
    private val walletDao: WalletDao,
    private val remoteDataSource: FirestoreRemoteDataSource,
    @param:ApplicationScope private val scope: CoroutineScope
) : WalletRepository {

    override suspend fun upsertWallet(wallet: Wallet) {
        walletDao.upsert(wallet)

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = wallet.userId,
                    collection = "wallets",
                    documentId = wallet.walletId.toString(),
                    data = wallet.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Wallet push failed", e)
            }
        }

    }

    override suspend fun deleteWallet(wallet: Wallet) {
        // Local delete (Room cascades templates and transactions)
        walletDao.delete(wallet)

        // Remote delete (manual cascade delete in Firestore)
        scope.launch {
            try {
                val walletId = wallet.walletId.toString()
                val userId = wallet.userId

                // Delete templates referencing this wallet
                val templates = remoteDataSource
                    .getCollection<TemplateRemoteDto>(userId, "templates")

                templates
                    .filter { it.walletId == walletId || it.targetWalletId == walletId }
                    .forEach {
                        remoteDataSource.delete(userId, "templates", it.templateId)
                    }

                // Delete transactions referencing this wallet
                val transactions = remoteDataSource
                    .getCollection<TransactionRemoteDto>(userId, "transactions")

                transactions
                    .filter { it.walletId == walletId || it.targetWalletId == walletId }
                    .forEach {
                        remoteDataSource.delete(userId, "transactions", it.transactionId)
                    }

                // Delete the wallet itself
                remoteDataSource.delete(
                    userId = userId,
                    collection = "wallets",
                    documentId = walletId
                )

            } catch (e: Exception) {
                Log.w("SYNC", "Wallet delete failed", e)
            }
        }
    }

    override suspend fun restoreWallets(userId: String) {
        try {
            val remoteWallets = remoteDataSource.getCollection<WalletRemoteDto>(
                userId,
                "wallets"
            )
            val entities = remoteWallets.map { it.toEntity() }
            walletDao.upsertAll(entities)

        } catch (e: Exception) {
            Log.w("SYNC", "Wallet restore failed", e)
        }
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