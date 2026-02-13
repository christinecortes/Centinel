package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.SecuritySettings
import com.example.centinel.model.entity.UserAccount
import com.example.centinel.model.entity.UserPreference

interface UserRepository {

    // User Account

    suspend fun upsertUser(user: UserAccount)

    suspend fun getUserById(userId: Long): UserAccount?

    suspend fun getUserByEmail(email: String): UserAccount?

    suspend fun deleteUser(user: UserAccount)


    // User Preferences

    suspend fun upsertPreferences(prefs: UserPreference)

    suspend fun getPreferences(userId: Long): UserPreference?


    // Security Settings

    suspend fun upsertSecurity(settings: SecuritySettings)

    suspend fun getSecuritySettings(userId: Long): SecuritySettings?
}