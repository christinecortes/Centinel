package com.example.centinel.data.remote.dto

data class ReminderRemoteDto(
    var userId: String = "",
    var isActive: Boolean = false,
    var time: String = "",
    var daysOfWeek: List<String> = emptyList(),
    var updatedAt: Long = 0L
)