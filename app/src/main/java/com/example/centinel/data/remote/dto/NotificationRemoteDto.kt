package com.example.centinel.data.remote.dto

data class NotificationRemoteDto(
    var notificationId: String = "",
    var userId: String = "",
    var notificationTypeId: String = "",
    var title: String = "",
    var message: String = "",
    var triggeredAt: Long = 0L,
    var status: String = "",
    var createdAt: Long = 0L,
    var updatedAt: Long = 0L
)