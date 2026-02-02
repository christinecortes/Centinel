package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.model.Transaction
import com.example.centinel.model.TransactionType
import com.example.centinel.validation.TransactionValidationResult
import com.example.centinel.validation.TransactionValidator
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class CreateTransactionViewModel(
    private val validator: TransactionValidator
) : ViewModel() {

    // Form state
    var template by mutableStateOf<String?>(null)
    var date by mutableStateOf(LocalDate.now())
    var time by mutableStateOf(LocalTime.now())
    var name by mutableStateOf("")
    var category by mutableStateOf<String?>(null)
    var wallet by mutableStateOf<String?>(null)
    var amount by mutableStateOf("")
    var note by mutableStateOf("")
    var transactionType by mutableStateOf(TransactionType.EXPENSE)
    var fromWallet by mutableStateOf<String?>(null)
    var toWallet by mutableStateOf<String?>(null)
    var transferFee by mutableStateOf("")

    // Validation
    var hasSubmitted by mutableStateOf(false)
        private set
    var validationResult by mutableStateOf(TransactionValidationResult())
        private set

    // Events
    fun onCategorySelected(categoryName: String) {
        category = categoryName
        transactionType = when (categoryName) {
            "Transfer" -> TransactionType.TRANSFER
            "Income" -> TransactionType.INCOME
            else -> TransactionType.EXPENSE
        }

        // Reset conflicting fields
        if (transactionType == TransactionType.TRANSFER) {
            wallet = null
        } else {
            fromWallet = null
            toWallet = null
            transferFee = ""
        }
    }

    fun onSaveClicked(onValid: (Transaction) -> Unit) {
        hasSubmitted = true

        validationResult = validator.validateTransaction(
            name = name,
            category = category,
            wallet = wallet,
            fromWallet = fromWallet,
            toWallet = toWallet,
            amount = amount,
            transferFee = transferFee,
            transactionType = transactionType
        )

        if (!validationResult.isValid) return

        val transaction = Transaction(
            transactionId = 0,
            userId = 0,
            walletId = wallet?.hashCode() ?: 0,
            targetWalletId = if (transactionType == TransactionType.TRANSFER) toWallet?.hashCode() else null,
            dateTime = LocalDateTime.of(date, time),
            name = name.trim(),
            amount = amount.toBigDecimal(),
            transactionType = transactionType,
            note = note.takeIf { it.isNotBlank() },
            categoryId = if (transactionType != TransactionType.TRANSFER) category?.hashCode() else null,
            transferFee = transferFee.takeIf { it.isNotBlank() }?.toBigDecimal(),
            priceImage = null
        )

        onValid(transaction)
    }
}
