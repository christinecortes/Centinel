package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.entity.SecuritySettings
import com.example.centinel.model.entity.UserPreference

@Dao
interface UserPreferencesDao {

    // Preferences

    @Upsert
    suspend fun upsertPreferences(prefs: UserPreference)

    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    suspend fun getPreferences(userId: Long): UserPreference?

    // Security

    @Upsert
    suspend fun upsertSecurity(settings: SecuritySettings)

    @Query("SELECT * FROM security_settings WHERE userId = :userId")
    suspend fun getSecuritySettings(userId: Long): SecuritySettings?
}