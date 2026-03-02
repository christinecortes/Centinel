package com.example.centinel.model.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(
    tableName = "streaks",
    foreignKeys = [
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class Streak(
    @PrimaryKey(autoGenerate = true)
    val streakId: Long = 0,

    val userId: String,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastLoggedDate: LocalDate?  // nullable if user never logged
)