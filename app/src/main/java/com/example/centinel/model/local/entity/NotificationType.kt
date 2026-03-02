package com.example.centinel.model.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "notification_types",
    indices = [Index(value = ["name"], unique = true)]
)
data class NotificationType(
    @PrimaryKey(autoGenerate = true)
    val notificationTypeId: Long = 0,

    val name: String,
    val description: String?
)