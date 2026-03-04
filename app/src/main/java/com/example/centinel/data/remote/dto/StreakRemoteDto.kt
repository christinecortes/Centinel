package com.example.centinel.data.remote.dto

data class StreakRemoteDto(
    val userId: String,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastLoggedDate: Long?
)