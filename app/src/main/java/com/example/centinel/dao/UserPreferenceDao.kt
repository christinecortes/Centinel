package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.local.entity.UserPreference
import kotlinx.coroutines.flow.Flow

@Dao
interface UserPreferenceDao {

    @Upsert
    suspend fun upsert(prefs: UserPreference)

    @Query("SELECT * FROM user_preferences WHERE userId = :userId")
    fun getPreferences(userId: String): Flow<UserPreference?>

    @Query("""
        SELECT nickname 
        FROM user_preferences 
        WHERE userId = :userId
    """)
    fun getNickname(userId: String): Flow<String?>
}