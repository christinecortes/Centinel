package com.example.centinel.repository.interfaces

import com.example.centinel.model.local.entity.Reminder

interface ReminderRepository {

    suspend fun upsertReminder(reminder: Reminder)

    suspend fun getReminderByUser(userId: String): Reminder?
}