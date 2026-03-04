package com.example.centinel.data.remote.datasource

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRemoteDataSource @Inject constructor(
    private val firestore: FirebaseFirestore
) {

    suspend fun <T : Any> push(
        userId: String,
        collection: String,
        documentId: String,
        data: T
    ) {
        firestore.collection("users")
            .document(userId)
            .collection(collection)
            .document(documentId)
            .set(data)
            .await()
    }

    suspend fun delete(
        userId: String,
        collection: String,
        documentId: String
    ) {
        firestore.collection("users")
            .document(userId)
            .collection(collection)
            .document(documentId)
            .delete()
            .await()
    }

    suspend fun deleteUserData(userId: String) {

        val userDoc = firestore.collection("users").document(userId)

        val collections = listOf(
            "wallets",
            "categories",
            "transactions",
            "templates",
            "budgets",
            "reminder",
            "notifications",
            "userpreferences",
            "securitysettings",
            "streak"
        )

        for (collection in collections) {
            val snapshot = userDoc.collection(collection)
                .get()
                .await()
            for (doc in snapshot.documents) {
                doc.reference.delete().await()
            }
        }

        // Finally delete the user document itself
        userDoc.delete().await()
    }

}