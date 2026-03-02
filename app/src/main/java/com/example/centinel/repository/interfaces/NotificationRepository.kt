package com.example.centinel.repository.interfaces

import com.example.centinel.model.local.entity.Notification
import com.example.centinel.model.local.entity.NotificationType
import com.example.centinel.model.local.view.NotificationDetailsView
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {

    suspend fun upsertNotification(notification: Notification)

    fun getNotifications(userId: String): Flow<List<NotificationDetailsView>>

    suspend fun insertNotificationType(type: NotificationType)

    suspend fun getAllNotificationTypes(): List<NotificationType>
}