package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.Reminder
import kotlinx.coroutines.flow.Flow

interface ReminderRepository {

    suspend fun upsertReminder(reminder: Reminder)

    suspend fun getReminderByUser(userId: String): Reminder?
}