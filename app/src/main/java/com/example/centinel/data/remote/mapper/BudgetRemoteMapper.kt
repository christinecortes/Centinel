package com.example.centinel.data.remote.mapper

import com.example.centinel.data.Recurrence
import com.example.centinel.data.local.entity.Budget
import com.example.centinel.data.remote.dto.BudgetRemoteDto
import java.math.BigDecimal
import java.time.*

object BudgetRemoteMapper {

    fun Budget.toDto(): BudgetRemoteDto {
        return BudgetRemoteDto(
            budgetId = budgetId.toString(),
            userId = userId,
            categoryId = categoryId?.toString(),
            name = name,
            amountLimit = amountLimit.toString(),
            note = note,
            startDate = startDate.toEpochDay(),
            endDate = endDate?.toEpochDay(),
            recurrence = recurrence.name,
            updatedAt = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun BudgetRemoteDto.toEntity(): Budget {
        return Budget(
            budgetId = budgetId.toLong(),
            userId = userId,
            categoryId = categoryId?.toLong(),
            name = name,
            amountLimit = BigDecimal(amountLimit),
            note = note,
            startDate = LocalDate.ofEpochDay(startDate),
            endDate = endDate?.let { LocalDate.ofEpochDay(it) },
            recurrence = Recurrence.valueOf(recurrence),
            updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(updatedAt),
                ZoneId.systemDefault()
            )
        )
    }
}