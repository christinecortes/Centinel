package com.example.centinel.data.remote.dto

data class StreakRemoteDto(
    var userId: String = "",
    var currentStreak: Int = 0,
    var longestStreak: Int = 0,
    var lastLoggedDate: Long? = null
)