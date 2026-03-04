package com.example.centinel.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.centinel.data.NotificationStatus
import java.time.LocalDateTime

@Entity(
    tableName = "notifications",
    foreignKeys = [
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = NotificationType::class,
            parentColumns = ["notificationTypeId"],
            childColumns = ["notificationTypeId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId"),
        Index("notificationTypeId")
    ]
)
data class Notification(
    @PrimaryKey
    val notificationId: Long,

    val userId: String,
    val notificationTypeId: Long,
    val title: String,
    val message: String,
    val triggeredAt: LocalDateTime,
    val status: NotificationStatus,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)