package com.example.centinel.data.repository.implementation

import com.example.centinel.data.local.dao.StreakDao
import com.example.centinel.data.local.entity.Streak
import com.example.centinel.data.repository.interfaces.StreakRepository
import javax.inject.Inject

class StreakRepositoryImpl @Inject constructor(
    private val streakDao: StreakDao
) : StreakRepository {

    override suspend fun getStreakByUser(userId: String) =
        streakDao.getByUser(userId)

    override suspend fun upsertStreak(streak: Streak) =
        streakDao.upsert(streak)
}