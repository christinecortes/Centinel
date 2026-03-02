package com.example.centinel.data.repository.interfaces

interface AuthRepository {

    fun isUserLoggedIn(): Boolean

    suspend fun signUp(email: String, password: String): Boolean

    suspend fun signIn(email: String, password: String)

    suspend fun sendPasswordReset(email: String)

    suspend fun signOut()

    suspend fun deleteAccount()

    fun getCurrentUserId(): String?

    fun getCurrentUserEmail(): String?

    suspend fun signInWithGoogle(idToken: String): Boolean
}