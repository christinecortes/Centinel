package com.example.centinel.model.local.view

import androidx.room.DatabaseView
import com.example.centinel.model.NotificationStatus
import java.time.LocalDateTime

@DatabaseView(
    viewName = "notification_details_view",
    value = """
        SELECT
            n.notificationId,
            n.userId,
            n.title,
            n.message,
            n.triggeredAt,
            n.status,

            nt.name AS notificationTypeName

        FROM notifications n
        JOIN notification_types nt
            ON n.notificationTypeId = nt.notificationTypeId
    """
)
data class NotificationDetailsView(
    val notificationId: Long,
    val userId: String,
    val title: String,
    val message: String,
    val triggeredAt: LocalDateTime,
    val status: NotificationStatus,
    val notificationTypeName: String
)