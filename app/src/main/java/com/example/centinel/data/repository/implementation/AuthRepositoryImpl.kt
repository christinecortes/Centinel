package com.example.centinel.data.repository.implementation

import com.example.centinel.data.repository.interfaces.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth
) : AuthRepository {

    override fun isUserLoggedIn(): Boolean {
        return firebaseAuth.currentUser != null
    }

    override suspend fun signUp(email: String, password: String): Boolean {
        val result = firebaseAuth
            .createUserWithEmailAndPassword(email, password)
            .await()

        return result.additionalUserInfo?.isNewUser == true
    }

    override suspend fun signIn(email: String, password: String) {
        firebaseAuth
            .signInWithEmailAndPassword(email, password)
            .await()
    }

    override suspend fun sendPasswordReset(email: String) {
        firebaseAuth
            .sendPasswordResetEmail(email)
            .await()
    }

    override suspend fun signOut() {
        firebaseAuth.signOut()
    }

    override suspend fun deleteAccount() {
        firebaseAuth.currentUser?.delete()?.await()
    }

    override fun getCurrentUserId(): String? {
        return firebaseAuth.currentUser?.uid
    }

    override fun getCurrentUserEmail(): String? {
        return firebaseAuth.currentUser?.email
    }

    override suspend fun signInWithGoogle(idToken: String): Boolean {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        val result = firebaseAuth
            .signInWithCredential(credential)
            .await()
        return result.additionalUserInfo?.isNewUser == true
    }
}