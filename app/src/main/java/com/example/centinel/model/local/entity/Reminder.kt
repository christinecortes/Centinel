package com.example.centinel.model.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.DayOfWeek
import java.time.LocalTime

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [ Index(value = ["userId"], unique = true) ]
)
data class Reminder(
    @PrimaryKey(autoGenerate = true)
    val reminderId: Long = 0,

    val userId: String,
    val isActive: Boolean,
    val time: LocalTime,
    val daysOfWeek: List<DayOfWeek>
)