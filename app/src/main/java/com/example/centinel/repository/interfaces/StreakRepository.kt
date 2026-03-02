package com.example.centinel.repository.interfaces

import com.example.centinel.model.local.entity.Streak

interface StreakRepository {

    suspend fun getStreakByUser(userId: String): Streak?

    suspend fun upsertStreak(streak: Streak)
}