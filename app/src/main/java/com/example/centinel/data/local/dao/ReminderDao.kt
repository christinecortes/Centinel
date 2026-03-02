package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.Reminder

@Dao
interface ReminderDao {

    @Upsert
    suspend fun upsert(reminder: Reminder)

    @Query("SELECT * FROM reminders WHERE userId = :userId")
    suspend fun getByUser(userId: String): Reminder?
}