package com.example.centinel.model

import java.time.LocalDateTime

data class UserAccount(
    val userId: Int,
    val email: String,
    val password: String,
    val status: Status,
    val createdAt: LocalDateTime
)
