package com.example.centinel.validation

import com.example.centinel.model.TransactionType
import java.math.BigDecimal

data class TemplateValidationResult(
    val templateNameError: String? = null,
    val transactionNameError: String? = null,
    val categoryError: String? = null,
    val walletError: String? = null,
    val amountError: String? = null,
    val transferFeeError: String? = null
) {
    val isValid: Boolean
        get() = listOf(
            templateNameError,
            transactionNameError,
            categoryError,
            walletError,
            amountError,
            transferFeeError
        ).all { it == null }
}

interface TemplateValidator {
    fun validateTemplate(
        templateName: String,
        transactionName: String,
        category: String?,
        wallet: String?,          // EXPENSE OR INCOME
        fromWallet: String?,      // TRANSFER
        toWallet: String?,        // TRANSFER
        amount: String,
        transferFee: String?,
        transactionType: TransactionType
    ): TemplateValidationResult
}


class TemplateValidatorImpl : TemplateValidator {

    override fun validateTemplate(
        templateName: String,
        transactionName: String,
        category: String?,
        wallet: String?,
        fromWallet: String?,
        toWallet: String?,
        amount: String,
        transferFee: String?,
        transactionType: TransactionType
    ): TemplateValidationResult {
        val amountValue = amount.toBigDecimalOrNull()
        val transferFeeValue = transferFee?.toBigDecimalOrNull()

        val walletError = when (transactionType) {
            TransactionType.TRANSFER -> when {
                fromWallet.isNullOrBlank() -> "Wallet is required"
                toWallet.isNullOrBlank() -> "Wallet is required"
                fromWallet == toWallet -> "Cannot select same wallet"
                else -> null
            }
            else -> if (wallet.isNullOrBlank()) "Wallet is required" else null
        }


        return TemplateValidationResult(

            templateNameError = if (templateName.isBlank()) "Template name is required" else null,
            transactionNameError = if (transactionName.isBlank()) "Transaction name is required" else null,
            categoryError = if (category.isNullOrBlank()) "Category is required" else null,
            walletError = walletError,
            amountError = when {
                amountValue == null -> "Enter a valid amount"
                amountValue <= BigDecimal.ZERO -> "Amount must be greater than 0"
                else -> null
            },
            transferFeeError = if (transactionType == TransactionType.TRANSFER &&
                !transferFee.isNullOrBlank() &&
                (transferFeeValue == null || transferFeeValue < BigDecimal.ZERO)
            ) "Transfer fee must be ≥ 0" else null
        )
    }
}