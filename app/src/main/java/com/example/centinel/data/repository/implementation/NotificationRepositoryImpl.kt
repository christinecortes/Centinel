package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.NotificationDao
import com.example.centinel.data.local.entity.Notification
import com.example.centinel.data.local.entity.NotificationType
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.dto.NotificationRemoteDto
import com.example.centinel.data.remote.mapper.NotificationRemoteMapper.toDto
import com.example.centinel.data.remote.mapper.NotificationRemoteMapper.toEntity
import com.example.centinel.data.repository.interfaces.NotificationRepository
import com.example.centinel.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationDao: NotificationDao,
    private val remoteDataSource: FirestoreRemoteDataSource,
    @param:ApplicationScope private val scope: CoroutineScope
) : NotificationRepository {

    override suspend fun upsertNotification(notification: Notification) {
        notificationDao.upsert(notification)

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = notification.userId,
                    collection = "notifications",
                    documentId = notification.notificationId.toString(),
                    data = notification.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Notification push failed", e)
            }
        }
    }

    override suspend fun restoreNotifications(userId: String) {
        try {
            val remoteNotifications = remoteDataSource.getCollection<NotificationRemoteDto>(
                userId,
                "notifications"
            )
            val entities = remoteNotifications.map { it.toEntity() }
            notificationDao.upsertAll(entities)

        } catch (e: Exception) {
            Log.w("SYNC", "Notification restore failed", e)
        }
    }

    override fun getNotifications(userId: String) =
        notificationDao.getNotifications(userId)

    override suspend fun insertNotificationType(type: NotificationType) =
        notificationDao.insertType(type)

    override suspend fun getAllNotificationTypes() =
        notificationDao.getAllTypes()
}