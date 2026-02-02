package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.model.Category
import com.example.centinel.model.TransactionType
import com.example.centinel.validation.CategoryValidationResult
import com.example.centinel.validation.CategoryValidator

class UpdateCategoryViewModel(
    private val validator: CategoryValidator
) : ViewModel() {

    var name by mutableStateOf("Sales")
    var isExpense by mutableStateOf(false)
    var selectedIconId by mutableStateOf("salary")

    var hasSubmitted by mutableStateOf(false)
        private set

    var validationResult by mutableStateOf(CategoryValidationResult())
        private set

    fun onSaveClicked(onValid: (Category) -> Unit) {
        hasSubmitted = true

        validationResult = validator.validate(
            name = name,
            iconId = selectedIconId
        )

        if (!validationResult.isValid) return

        val updatedCategory = Category(
            categoryId = 1,
            userId = 0,
            name = name.trim(),
            transactionType = if (isExpense)
                TransactionType.EXPENSE
            else
                TransactionType.INCOME,
            icon = selectedIconId,
            isDefault = false
        )

        onValid(updatedCategory)
    }
}
