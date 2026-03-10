package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.StreakDao
import com.example.centinel.data.local.entity.Streak
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.dto.StreakRemoteDto
import com.example.centinel.data.remote.mapper.StreakRemoteMapper.toEntity
import com.example.centinel.data.remote.mapper.StreakRemoteMapper.toDto
import com.example.centinel.data.repository.interfaces.StreakRepository
import com.example.centinel.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class StreakRepositoryImpl @Inject constructor(
    private val streakDao: StreakDao,
    private val remoteDataSource: FirestoreRemoteDataSource,
    @param:ApplicationScope private val scope: CoroutineScope
) : StreakRepository {

    override suspend fun upsertStreak(streak: Streak) {
        streakDao.upsert(streak)

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = streak.userId,
                    collection = "streak",
                    documentId = streak.userId,
                    data = streak.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Streak push failed", e)
            }
        }
    }

    override suspend fun restoreStreak(userId: String) {
        try {
            val remoteStreak = remoteDataSource.getDocument<StreakRemoteDto>(
                userId,
                "streak",
                userId
            )
            remoteStreak?.let {
                streakDao.upsert(it.toEntity())
            }

        } catch (e: Exception) {
            Log.w("SYNC", "Streak restore failed", e)
        }
    }

    override suspend fun getStreakByUser(userId: String) =
        streakDao.getByUser(userId)
}