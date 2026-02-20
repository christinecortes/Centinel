package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.entity.Reminder
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {

    @Upsert
    suspend fun upsert(reminder: Reminder)

    @Query("SELECT * FROM reminders WHERE userId = :userId")
    suspend fun getByUser(userId: String): Reminder?
}