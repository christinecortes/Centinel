package com.example.centinel.data.remote.mapper

import com.example.centinel.data.TransactionType
import com.example.centinel.data.local.entity.Transaction
import com.example.centinel.data.remote.dto.TransactionRemoteDto
import java.math.BigDecimal
import java.time.*

object TransactionRemoteMapper {

    fun Transaction.toDto(): TransactionRemoteDto {
        return TransactionRemoteDto(
            transactionId = transactionId.toString(),
            userId = userId,
            walletId = walletId.toString(),
            targetWalletId = targetWalletId?.toString(),
            dateTime = dateTime
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
            name = name,
            amount = amount.toString(),
            transactionType = transactionType.name,
            note = note,
            categoryId = categoryId?.toString(),
            transferFee = transferFee?.toString(),
            priceImage = priceImage,
            updatedAt = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun TransactionRemoteDto.toEntity(): Transaction {
        return Transaction(
            transactionId = transactionId.toLong(),
            userId = userId,
            walletId = walletId.toLong(),
            targetWalletId = targetWalletId?.toLong(),
            dateTime = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(dateTime),
                ZoneId.systemDefault()
            ),
            name = name,
            amount = BigDecimal(amount),
            transactionType = TransactionType.valueOf(transactionType),
            note = note,
            categoryId = categoryId?.toLong(),
            transferFee = transferFee?.let { BigDecimal(it) },
            priceImage = priceImage,
            updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(updatedAt),
                ZoneId.systemDefault()
            )
        )
    }
}