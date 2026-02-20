package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.entity.SecuritySettings
import com.example.centinel.model.entity.UserPreference
import kotlinx.coroutines.flow.Flow

@Dao
interface SecuritySettingsDao {

    @Upsert
    suspend fun upsert(settings: SecuritySettings)

    @Query("SELECT * FROM security_settings WHERE userId = :userId")
    fun getSecuritySettings(userId: String): Flow<SecuritySettings?>
}