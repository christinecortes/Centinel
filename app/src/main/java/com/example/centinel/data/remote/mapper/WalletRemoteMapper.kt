package com.example.centinel.data.remote.mapper

import com.example.centinel.data.remote.dto.WalletRemoteDto
import com.example.centinel.data.local.entity.Wallet
import java.math.BigDecimal
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId

object WalletRemoteMapper {

    fun Wallet.toDto(): WalletRemoteDto {
        return WalletRemoteDto(
            walletId = walletId.toString(),
            userId = userId,
            name = name,
            initialBalance = initialBalance.toString(),
            currency = currency,
            createdAt = createdAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli(),
            updatedAt = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun WalletRemoteDto.toEntity(): Wallet {
        return Wallet(
            walletId = walletId.toLong(),
            userId = userId,
            name = name,
            initialBalance = BigDecimal(initialBalance),
            currency = currency,
            createdAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(createdAt),
                ZoneId.systemDefault()
            ),
            updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(updatedAt),
                ZoneId.systemDefault()
            )
        )
    }
}