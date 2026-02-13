package com.example.centinel.model.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.centinel.model.Status
import java.time.LocalDateTime

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey(autoGenerate = true)
    val userId: Long = 0,

    val email: String,
    val passwordHash: String,
    val status: Status,
    val createdAt: LocalDateTime
)