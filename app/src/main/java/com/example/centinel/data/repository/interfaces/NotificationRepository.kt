package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Notification
import com.example.centinel.data.local.entity.NotificationType
import com.example.centinel.data.local.view.NotificationDetailsView
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {

    suspend fun upsertNotification(notification: Notification)

    suspend fun restoreNotifications(userId: String)

    fun getNotifications(userId: String): Flow<List<NotificationDetailsView>>

    suspend fun insertNotificationType(type: NotificationType)

    suspend fun getAllNotificationTypes(): List<NotificationType>
}