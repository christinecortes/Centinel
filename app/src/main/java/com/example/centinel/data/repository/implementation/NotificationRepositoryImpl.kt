package com.example.centinel.data.repository.implementation

import com.example.centinel.data.local.dao.NotificationDao
import com.example.centinel.data.local.entity.Notification
import com.example.centinel.data.local.entity.NotificationType
import com.example.centinel.data.repository.interfaces.NotificationRepository
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor(
    private val notificationDao: NotificationDao
) : NotificationRepository {

    override suspend fun upsertNotification(notification: Notification) =
        notificationDao.upsert(notification)

    override fun getNotifications(userId: String) =
        notificationDao.getNotifications(userId)

    override suspend fun insertNotificationType(type: NotificationType) =
        notificationDao.insertType(type)

    override suspend fun getAllNotificationTypes() =
        notificationDao.getAllTypes()
}