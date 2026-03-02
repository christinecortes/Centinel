package com.example.centinel.data.repository.implementation

import com.example.centinel.data.local.dao.ReminderDao
import com.example.centinel.data.local.entity.Reminder
import com.example.centinel.data.repository.interfaces.ReminderRepository
import javax.inject.Inject

class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao
) : ReminderRepository {

    override suspend fun upsertReminder(reminder: Reminder) =
        reminderDao.upsert(reminder)

    override suspend fun getReminderByUser(userId: String) =
        reminderDao.getByUser(userId)
}