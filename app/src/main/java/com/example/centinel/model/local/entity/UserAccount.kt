package com.example.centinel.model.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.centinel.model.Status
import java.time.LocalDateTime

@Entity(tableName = "user_accounts")
data class UserAccount(
    @PrimaryKey
    val userId: String,

    val email: String,
    val passwordHash: String,
    val status: Status,
    val createdAt: LocalDateTime
)