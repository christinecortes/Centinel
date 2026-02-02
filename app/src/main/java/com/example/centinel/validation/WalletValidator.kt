package com.example.centinel.validation

import java.math.BigDecimal

data class WalletValidationResult(
    val nameError: String? = null,
    val currencyError: String? = null,
    val amountError: String? = null
) {
    val isValid: Boolean
        get() = listOf(nameError, currencyError, amountError).all { it == null }
}

interface WalletValidator {
    fun validateWallet(name: String, currency: String?, amount: String): WalletValidationResult

    // new function for update wallet
    fun validateWallet(name: String, currency: String?): WalletValidationResult
}


class WalletValidatorImpl : WalletValidator {
    override fun validateWallet(name: String, currency: String?, amount: String): WalletValidationResult {
        val amountValue = amount.toBigDecimalOrNull()
        return WalletValidationResult(
            nameError = if (name.isBlank()) "Wallet name is required" else null,
            currencyError = if (currency.isNullOrBlank()) "Currency is required" else null,
            amountError = when {
                amountValue == null -> "Enter a valid amount"
                amountValue < BigDecimal.ZERO -> "Amount cannot be negative"
                else -> null
            }
        )
    }

    override fun validateWallet(name: String, currency: String?): WalletValidationResult {
        return WalletValidationResult(
            nameError = if (name.isBlank()) "Wallet name is required" else null,
            currencyError = if (currency.isNullOrBlank()) "Currency is required" else null,
            amountError = null // no amount validation here
        )
    }
}

