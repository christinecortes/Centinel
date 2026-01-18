package com.example.centinel.model

import java.time.DayOfWeek
import java.time.LocalTime

data class Reminder(
    val reminderId: Int,
    val userId: Int,
    val isActive: Boolean,
    val time: LocalTime,
    val daysOfWeek: List<DayOfWeek>
)