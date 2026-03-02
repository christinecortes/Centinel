package com.example.centinel.data.remote.datasource

import com.example.centinel.data.remote.dto.WalletRemoteDto
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class WalletRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    private fun walletCollection(userId: String) =
        firestore
            .collection("users")
            .document(userId)
            .collection("wallets")

    suspend fun upsertWallet(
        userId: String,
        wallet: WalletRemoteDto
    ) {
        walletCollection(userId)
            .document(wallet.walletId.toString())
            .set(wallet)
            .await()
    }

    suspend fun deleteWallet(
        userId: String,
        walletId: Long
    ) {
        walletCollection(userId)
            .document(walletId.toString())
            .delete()
            .await()
    }

    suspend fun fetchWallets(
        userId: String
    ): List<WalletRemoteDto> {

        val snapshot = walletCollection(userId)
            .get()
            .await()

        return snapshot.documents.mapNotNull {
            it.toObject(WalletRemoteDto::class.java)
        }
    }
}