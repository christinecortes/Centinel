package com.example.centinel.validation

import java.math.BigDecimal
import java.time.LocalDate

data class BudgetValidationResult(
    val nameError: String? = null,
    val categoryError: String? = null,
    val startDateError: String? = null,
    val recurrenceError: String? = null,
    val amountError: String? = null
) {
    val isValid: Boolean
        get() = listOf(
            nameError,
            categoryError,
            startDateError,
            recurrenceError,
            amountError
        ).all { it == null }
}

interface BudgetValidator {
    fun validateBudget(
        name: String,
        category: String?,
        startDate: LocalDate?,
        recurrence: String?,
        amount: String
    ): BudgetValidationResult
}

class BudgetValidatorImpl : BudgetValidator {

    override fun validateBudget(
        name: String,
        category: String?,
        startDate: LocalDate?,
        recurrence: String?,
        amount: String
    ): BudgetValidationResult {

        val today = LocalDate.now()
        val amountValue = amount.toBigDecimalOrNull()

        return BudgetValidationResult(
            nameError =
                if (name.isBlank()) "Name is required" else null,

            categoryError =
                if (category == null) "Select at least one" else null,

            startDateError =
                if (startDate == null) "Date is required" else null,

            recurrenceError =
                if (recurrence == null) "Recurrence is required" else null,

            amountError =
                when {
                    amountValue == null ->
                        "Enter a valid amount"
                    amountValue <= BigDecimal.ZERO ->
                        "Amount must be greater than 0"
                    else -> null
                }
        )
    }
}