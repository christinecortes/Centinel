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

class UpdateTransactionViewModel(
    private val validator: TransactionValidator
) : ViewModel() {

    // Prefilled state
    var date by mutableStateOf(LocalDate.of(2025, 9, 17))
    var time by mutableStateOf(LocalTime.of(9, 0))
    var name by mutableStateOf("Coffee")
    var category by mutableStateOf("Food")
    var wallet by mutableStateOf<String?>("GCash")
    var amount by mutableStateOf("105")
    var note by mutableStateOf("Got this from Varacco")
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
