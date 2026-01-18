package com.example.centinel.model

import java.time.LocalDate

data class Streak(
    val streakId: Int,
    val userId: Int,
    val currentStreak: Int,
    val longestStreak: Int,
    val lastLoggedDate: LocalDate?   // nullable if user never logged
)
