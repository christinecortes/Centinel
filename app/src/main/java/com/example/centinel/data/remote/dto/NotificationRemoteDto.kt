package com.example.centinel.data.remote.dto

data class NotificationRemoteDto(
    val notificationId: String,
    val userId: String,
    val notificationTypeId: String,
    val title: String,
    val message: String,
    val triggeredAt: Long,
    val status: String,
    val createdAt: Long,
    val updatedAt: Long
)