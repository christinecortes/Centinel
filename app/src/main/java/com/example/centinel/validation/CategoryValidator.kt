package com.example.centinel.validation

data class CategoryValidationResult(
    val nameError: String? = null,
    val iconError: String? = null
) {
    val isValid: Boolean
        get() = listOf(nameError, iconError).all { it == null }
}

interface CategoryValidator {
    fun validate(
        name: String,
        iconId: String?
    ): CategoryValidationResult
}

class CategoryValidatorImpl : CategoryValidator {
    override fun validate(
        name: String,
        iconId: String?
    ): CategoryValidationResult {
        return CategoryValidationResult(
            nameError = if (name.isBlank()) "Category name is required" else null,
            iconError = if (iconId == null) "Please select an icon" else null
        )
    }
}
