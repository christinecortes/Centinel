package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Reminder

interface ReminderRepository {

    suspend fun upsertReminder(reminder: Reminder)

    suspend fun getReminderByUser(userId: String): Reminder?

    suspend fun restoreReminder(userId: String)
}