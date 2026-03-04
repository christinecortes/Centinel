package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.ReminderDao
import com.example.centinel.data.local.entity.Reminder
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.mapper.ReminderRemoteMapper.toDto
import com.example.centinel.data.repository.interfaces.ReminderRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

class ReminderRepositoryImpl @Inject constructor(
    private val reminderDao: ReminderDao,
    private val remoteDataSource: FirestoreRemoteDataSource
) : ReminderRepository {

    override suspend fun upsertReminder(reminder: Reminder) {
        reminderDao.upsert(reminder)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                remoteDataSource.push(
                    userId = reminder.userId,
                    collection = "reminder",
                    documentId = reminder.userId,
                    data = reminder.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Reminder push failed", e)
            }
        }
    }

    override suspend fun getReminderByUser(userId: String) =
        reminderDao.getByUser(userId)
}