package com.example.centinel.data.remote.mapper

import com.example.centinel.data.TransactionType
import com.example.centinel.data.local.entity.Template
import com.example.centinel.data.remote.dto.TemplateRemoteDto
import java.math.BigDecimal
import java.time.*

object TemplateRemoteMapper {

    fun Template.toDto(): TemplateRemoteDto {
        return TemplateRemoteDto(
            templateId = templateId.toString(),
            userId = userId,
            templateName = templateName,
            transactionName = transactionName,
            amount = amount.toString(),
            walletId = walletId.toString(),
            targetWalletId = targetWalletId?.toString(),
            transactionType = transactionType.name,
            categoryId = categoryId?.toString(),
            note = note,
            transferFee = transferFee?.toString(),
            updatedAt = updatedAt
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        )
    }

    fun TemplateRemoteDto.toEntity(): Template {
        return Template(
            templateId = templateId.toLong(),
            userId = userId,
            templateName = templateName,
            transactionName = transactionName,
            amount = BigDecimal(amount),
            walletId = walletId.toLong(),
            targetWalletId = targetWalletId?.toLong(),
            transactionType = TransactionType.valueOf(transactionType),
            categoryId = categoryId?.toLong(),
            note = note,
            transferFee = transferFee?.let { BigDecimal(it) },
            updatedAt = LocalDateTime.ofInstant(
                Instant.ofEpochMilli(updatedAt),
                ZoneId.systemDefault()
            )
        )
    }
}