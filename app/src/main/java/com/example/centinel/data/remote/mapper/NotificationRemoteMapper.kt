package com.example.centinel.data.remote.mapper

import com.example.centinel.data.NotificationStatus
import com.example.centinel.data.local.entity.Notification
import com.example.centinel.data.remote.dto.NotificationRemoteDto
import java.time.*

object NotificationRemoteMapper {

    fun Notification.toDto(): NotificationRemoteDto {
        return NotificationRemoteDto(
            notificationId = notificationId.toString(),
            userId = userId,
            notificationTypeId = notificationTypeId.toString(),
            title = title,
            message = message,
            triggeredAt = triggeredAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
            status = status.name,
            createdAt = createdAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
            updatedAt = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun NotificationRemoteDto.toEntity(): Notification {
        return Notification(
            notificationId = notificationId.toLong(),
            userId = userId,
            notificationTypeId = notificationTypeId.toLong(),
            title = title,
            message = message,
            triggeredAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(triggeredAt),
                ZoneId.systemDefault()
            ),
            status = NotificationStatus.valueOf(status),
            createdAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(createdAt),
                ZoneId.systemDefault()
            ),
            updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(updatedAt),
                ZoneId.systemDefault()
            )
        )
    }
}