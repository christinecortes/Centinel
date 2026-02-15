package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.SecuritySettings
import com.example.centinel.model.entity.UserAccount
import com.example.centinel.model.entity.UserPreference
import kotlinx.coroutines.flow.Flow

interface UserRepository {

    // User Account

    suspend fun upsertUser(user: UserAccount)

    suspend fun deleteUser(user: UserAccount)

    fun getUserById(userId: Long): Flow<UserAccount?>

    suspend fun getUserByEmail(email: String): UserAccount?


    // User Preferences

    suspend fun upsertPreferences(prefs: UserPreference)

    fun getPreferences(userId: Long): Flow<UserPreference?>

    fun getNickname(userId: Long): Flow<String?>


    // Security Settings

    suspend fun upsertSecurity(settings: SecuritySettings)

    fun getSecuritySettings(userId: Long): Flow<SecuritySettings?>
}