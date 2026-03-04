package com.example.centinel.data.remote.mapper

import com.example.centinel.data.local.entity.Streak
import com.example.centinel.data.remote.dto.StreakRemoteDto
import java.time.LocalDate

object StreakRemoteMapper {

    fun Streak.toDto(): StreakRemoteDto {
        return StreakRemoteDto(
            userId = userId,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastLoggedDate = lastLoggedDate?.toEpochDay()
        )
    }

    fun StreakRemoteDto.toEntity(): Streak {
        return Streak(
            userId = userId,
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastLoggedDate = lastLoggedDate?.let { LocalDate.ofEpochDay(it) }
        )
    }
}