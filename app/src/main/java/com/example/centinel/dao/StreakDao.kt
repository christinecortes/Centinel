package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.local.entity.Streak

@Dao
interface StreakDao {

    @Query("SELECT * FROM streaks WHERE userId = :userId")
    suspend fun getByUser(userId: String): Streak?

    @Upsert
    suspend fun upsert(streak: Streak)
}