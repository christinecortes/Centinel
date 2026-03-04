package com.example.centinel.data.remote.mapper

import com.example.centinel.data.TransactionType
import com.example.centinel.data.local.entity.Category
import com.example.centinel.data.remote.dto.CategoryRemoteDto
import java.time.LocalDateTime
import java.time.ZoneId

object CategoryRemoteMapper {

    fun Category.toDto(): CategoryRemoteDto {
        return CategoryRemoteDto(
            categoryId = categoryId.toString(),
            userId = userId,
            name = name,
            transactionType = transactionType.name,
            icon = icon,
            isDefault = isDefault,
            updatedAt = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun CategoryRemoteDto.toEntity(): Category {
        return Category(
            categoryId = categoryId.toLong(),
            userId = userId,
            name = name,
            transactionType = TransactionType.valueOf(transactionType),
            icon = icon,
            isDefault = isDefault,
            updatedAt = LocalDateTime.ofInstant(
                java.time.Instant.ofEpochMilli(updatedAt),
                ZoneId.systemDefault()
            )
        )
    }
}