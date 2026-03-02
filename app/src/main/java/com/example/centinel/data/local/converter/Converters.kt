package com.example.centinel.data.local.converter

import androidx.room.TypeConverter
import com.example.centinel.data.NotificationStatus
import com.example.centinel.data.Recurrence
import com.example.centinel.data.Status
import com.example.centinel.data.Theme
import com.example.centinel.data.TransactionType
import java.math.BigDecimal
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class Converters {
    // Enums

    @TypeConverter
    fun fromStatus(value: Status): String = value.name

    @TypeConverter
    fun toStatus(value: String): Status = Status.valueOf(value)

    @TypeConverter
    fun fromTheme(value: Theme): String = value.name

    @TypeConverter
    fun toTheme(value: String): Theme = Theme.valueOf(value)

    @TypeConverter
    fun fromTransactionType(value: TransactionType): String = value.name

    @TypeConverter
    fun toTransactionType(value: String): TransactionType =
        TransactionType.valueOf(value)

    @TypeConverter
    fun fromNotificationStatus(value: NotificationStatus): String =
        value.name

    @TypeConverter
    fun toNotificationStatus(value: String): NotificationStatus =
        NotificationStatus.valueOf(value)

    @TypeConverter
    fun fromRecurrence(value: Recurrence): String = value.name

    @TypeConverter
    fun toRecurrence(value: String): Recurrence =
        Recurrence.valueOf(value)


    // Date and Time

    @TypeConverter
    fun fromLocalDate(value: LocalDate?): String? =
        value?.toString()

    @TypeConverter
    fun toLocalDate(value: String?): LocalDate? =
        value?.let { LocalDate.parse(it) }

    @TypeConverter
    fun fromLocalDateTime(value: LocalDateTime): String =
        value.toString()

    @TypeConverter
    fun toLocalDateTime(value: String): LocalDateTime =
        LocalDateTime.parse(value)

    @TypeConverter
    fun fromLocalTime(value: LocalTime): String =
        value.toString()

    @TypeConverter
    fun toLocalTime(value: String): LocalTime =
        LocalTime.parse(value)


    // Collections

    // For Reminder.daysOfWeek
    @TypeConverter
    fun fromDayOfWeekList(days: List<DayOfWeek>): String =
        days.joinToString(",") { it.name }

    @TypeConverter
    fun toDayOfWeekList(value: String): List<DayOfWeek> =
        if (value.isBlank()) emptyList()
        else value.split(",").map { DayOfWeek.valueOf(it) }


    // Numeric

    @TypeConverter
    fun fromBigDecimal(value: BigDecimal?): String? {
        return value?.toPlainString()
    }

    @TypeConverter
    fun toBigDecimal(value: String?): BigDecimal? {
        return value?.let { BigDecimal(it) }
    }
}