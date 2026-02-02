package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.model.Budget
import com.example.centinel.model.Recurrence
import com.example.centinel.validation.BudgetValidationResult
import com.example.centinel.validation.BudgetValidator
import java.time.LocalDate

class CreateBudgetViewModel(
    private val validator: BudgetValidator
) : ViewModel() {

    // Form state
    var name by mutableStateOf("")
    var category by mutableStateOf<String?>(null)
    var startDate by mutableStateOf<LocalDate?>(null)
    var recurrence by mutableStateOf<String?>(null)
    var amount by mutableStateOf("")
    var note by mutableStateOf("")

    // UI state
    var hasSubmitted by mutableStateOf(false)
        private set

    var validationResult by mutableStateOf(BudgetValidationResult())
        private set

    fun onSaveClicked(onValid: (Budget) -> Unit) {
        hasSubmitted = true

        validationResult = validator.validateBudget(
            name = name,
            category = category,
            startDate = startDate,
            recurrence = recurrence,
            amount = amount
        )

        if (!validationResult.isValid) return

        val budget = Budget(
            budgetId = 0,
            userId = 0,
            categoryId = category!!.hashCode(), // temp
            name = name.trim(),
            amountLimit = amount.toBigDecimal(),
            note = note.takeIf { it.isNotBlank() },
            startDate = startDate!!,
            endDate = null,
            recurrence = recurrence!!.toRecurrence()
        )

        onValid(budget)
    }
}

private fun String.toRecurrence(): Recurrence =
    when (this) {
        "Daily" -> Recurrence.DAILY
        "Weekly" -> Recurrence.WEEKLY
        "Monthly" -> Recurrence.MONTHLY
        "Quarterly" -> Recurrence.QUARTERLY
        "Yearly" -> Recurrence.YEARLY
        else -> Recurrence.MONTHLY
    }

