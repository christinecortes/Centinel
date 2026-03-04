package com.example.centinel.data.remote.dto

data class ReminderRemoteDto(
    val userId: String,
    val isActive: Boolean,
    val time: String,
    val daysOfWeek: List<String>,
    val updatedAt: Long
)