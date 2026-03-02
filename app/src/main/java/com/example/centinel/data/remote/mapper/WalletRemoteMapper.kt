package com.example.centinel.data.remote.mapper

import com.example.centinel.data.remote.dto.WalletRemoteDto
import com.example.centinel.data.local.entity.Wallet
import java.time.Instant
import java.time.ZoneId

object WalletRemoteMapper {

    fun toDto(wallet: Wallet): WalletRemoteDto {
        return WalletRemoteDto(
            walletId = wallet.walletId,
            name = wallet.name,
            initialBalance = wallet.initialBalance.toPlainString(),
            currency = wallet.currency,
            createdAt = wallet.createdAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun toEntity(dto: WalletRemoteDto, userId: String): Wallet {
        return Wallet(
            walletId = dto.walletId,
            userId = userId,
            name = dto.name,
            initialBalance = dto.initialBalance.toBigDecimal(),
            currency = dto.currency,
            createdAt = Instant.ofEpochMilli(dto.createdAt)
                .atZone(ZoneId.systemDefault())
                .toLocalDateTime()
        )
    }
}