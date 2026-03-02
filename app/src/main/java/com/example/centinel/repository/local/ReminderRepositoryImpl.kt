package com.example.centinel.repository.local

import com.example.centinel.dao.ReminderDao
import com.example.centinel.model.local.entity.Reminder
import com.example.centinel.repository.interfaces.ReminderRepository
import javax.inject.Inject

class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao
) : ReminderRepository {

    override suspend fun upsertReminder(reminder: Reminder) =
        reminderDao.upsert(reminder)

    override suspend fun getReminderByUser(userId: String) =
        reminderDao.getByUser(userId)
}