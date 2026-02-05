package com.example.centinel.validation

import com.example.centinel.model.TransactionType
import java.math.BigDecimal

data class TransactionValidationResult(
    val nameError: String? = null,
    val categoryError: String? = null,
    val walletError: String? = null,
    val amountError: String? = null,
    val transferFeeError: String? = null
) {
    val isValid: Boolean
        get() = listOf(
            nameError,
            categoryError,
            walletError,
            amountError,
            transferFeeError
        ).all { it == null }
}

interface TransactionValidator {
    fun validateTransaction(
        name: String,
        category: String?,
        wallet: String?,
        fromWallet: String?,
        toWallet: String?,
        amount: String,
        transferFee: String?,
        transactionType: TransactionType
    ): TransactionValidationResult
}

class TransactionValidatorImpl : TransactionValidator {
    override fun validateTransaction(
        name: String,
        category: String?,
        wallet: String?,
        fromWallet: String?,
        toWallet: String?,
        amount: String,
        transferFee: String?,
        transactionType: TransactionType
    ): TransactionValidationResult {
        val amountValue = amount.toBigDecimalOrNull()
        val transferFeeValue = transferFee?.toBigDecimalOrNull()

        val walletError = when (transactionType) {
            TransactionType.TRANSFER -> when {
                fromWallet.isNullOrBlank() -> "Wallet is required"
                toWallet.isNullOrBlank() -> "Wallet is required"
                fromWallet == toWallet -> "Selected wallets must be different"
                else -> null
            }
            else -> if (wallet.isNullOrBlank()) "Wallet is required" else null
        }

        return TransactionValidationResult(
            nameError = if (name.isBlank()) "Transaction name is required" else null,
            categoryError = if (category.isNullOrBlank()) "Select at least one" else null,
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
