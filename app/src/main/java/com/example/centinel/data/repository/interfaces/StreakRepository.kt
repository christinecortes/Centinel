package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Streak

interface StreakRepository {

    suspend fun getStreakByUser(userId: String): Streak?

    suspend fun upsertStreak(streak: Streak)

    suspend fun restoreStreak(userId: String)
}