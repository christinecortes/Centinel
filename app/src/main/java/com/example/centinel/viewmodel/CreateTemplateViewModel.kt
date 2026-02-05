package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.model.Template
import com.example.centinel.model.TransactionType
import com.example.centinel.validation.TemplateValidationResult
import com.example.centinel.validation.TemplateValidator

class CreateTemplateViewModel(
    private val validator: TemplateValidator
) : ViewModel() {

    /* ---------- Form State ---------- */

    var templateName by mutableStateOf("")
    var transactionName by mutableStateOf("")
    var category by mutableStateOf<String?>(null)

    // Non-transfer
    var wallet by mutableStateOf<String?>(null)

    // Transfer
    var fromWallet by mutableStateOf<String?>(null)
    var toWallet by mutableStateOf<String?>(null)
    var transferFee by mutableStateOf("")

    var amount by mutableStateOf("")
    var note by mutableStateOf("")

    var transactionType by mutableStateOf(TransactionType.EXPENSE)
        private set

    /* ---------- Validation ---------- */

    var hasSubmitted by mutableStateOf(false)
        private set

    var validationResult by mutableStateOf(TemplateValidationResult())
        private set

    /* ---------- Events ---------- */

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

    fun onSaveClicked(onValid: (Template) -> Unit) {
        hasSubmitted = true

        validationResult = validator.validateTemplate(
            templateName = templateName,
            transactionName = transactionName,
            category = category,
            wallet = wallet,
            fromWallet = fromWallet,
            toWallet = toWallet,
            amount = amount,
            transferFee = transferFee,
            transactionType = transactionType
        )

        if (!validationResult.isValid) return

        val template = Template(
            templateId = 0,
            userId = 0,
            templateName = templateName.trim(),
            transactionName = transactionName.trim(),
            amount = amount.toBigDecimal(),
            walletId = wallet?.hashCode() ?: 0,
            targetWalletId =
                if (transactionType == TransactionType.TRANSFER)
                    toWallet?.hashCode()
                else null,
            transactionType = transactionType,
            categoryId =
                if (transactionType != TransactionType.TRANSFER)
                    category?.hashCode()
                else null,
            note = note.takeIf { it.isNotBlank() },
            transferFee =
                transferFee.takeIf { it.isNotBlank() }?.toBigDecimal()
        )

        onValid(template)
    }
}

