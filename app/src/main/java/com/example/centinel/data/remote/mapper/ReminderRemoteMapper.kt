package com.example.centinel.data.remote.mapper

import com.example.centinel.data.local.entity.Reminder
import com.example.centinel.data.remote.dto.ReminderRemoteDto
import java.time.*

object ReminderRemoteMapper {

    fun Reminder.toDto(): ReminderRemoteDto {
        return ReminderRemoteDto(
            userId = userId,
            isActive = isActive,
            time = time.toString(),
            daysOfWeek = daysOfWeek.map { it.name },
            updatedAt = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun ReminderRemoteDto.toEntity(): Reminder {
        return Reminder(
            userId = userId,
            isActive = isActive,
            time = LocalTime.parse(time),
            daysOfWeek = daysOfWeek.map { DayOfWeek.valueOf(it) },
            updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(updatedAt),
                ZoneId.systemDefault()
            )
        )
    }
}