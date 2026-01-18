package com.example.centinel.model

import java.time.LocalDateTime

data class Notification(
    val notificationId: Int,
    val userId: Int,
    val notificationTypeId: Int,
    val title: String,
    val message: String,
    val triggeredAt: LocalDateTime,
    val status: NotificationStatus
)
