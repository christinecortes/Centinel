package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.SecuritySettings
import com.example.centinel.data.local.entity.UserAccount
import com.example.centinel.data.local.entity.UserPreference
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    // User Account

    suspend fun upsertUser(user: UserAccount)

    suspend fun deleteUser(user: UserAccount)

    suspend fun deleteUserById(userId: String)

    fun getUserById(userId: String): Flow<UserAccount?>

    suspend fun getUserByEmail(email: String): UserAccount?

    suspend fun userExists(userId: String): Boolean


    // User Preferences

    suspend fun upsertPreferences(prefs: UserPreference)

    fun getPreferences(userId: String): Flow<UserPreference?>

    fun getNickname(userId: String): Flow<String?>

    suspend fun restoreUserPreferences(userId: String)


    // Security Settings

    suspend fun upsertSecurity(settings: SecuritySettings)

    fun getSecuritySettings(userId: String): Flow<SecuritySettings?>

    suspend fun restoreSecuritySettings(userId: String)
}