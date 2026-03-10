package com.example.centinel.data.remote.datasource

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FirestoreRemoteDataSource @Inject constructor(
    val firestore: FirebaseFirestore
) {

    // Push (create or update) a document to Firestore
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

    // Delete a document to Firestore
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

    // Delete all user data from Firestore upon account deletion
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

    // Fetch a collection from Firestore for downloading data to Room DB
    suspend inline fun <reified T> getCollection(
        userId: String,
        collection: String
    ): List<T> {

        val snapshot = firestore.collection("users")
            .document(userId)
            .collection(collection)
            .get()
            .await()

        return snapshot.documents.mapNotNull {
            it.toObject(T::class.java)
        }
    }

    // Fetch a document from Firestore for downloading data to Room DB
    suspend inline fun <reified T> getDocument(
        userId: String,
        collection: String,
        documentId: String
    ): T? {

        val snapshot = firestore.collection("users")
            .document(userId)
            .collection(collection)
            .document(documentId)
            .get()
            .await()

        return snapshot.toObject(T::class.java)
    }

}