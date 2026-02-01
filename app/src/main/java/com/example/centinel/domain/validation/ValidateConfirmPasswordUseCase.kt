package com.example.centinel.domain.validation

class ValidateConfirmPasswordUseCase() {
    operator fun invoke(
        password: String,
        confirmPassword: String
    ): ValidationResult {
        return when {
            confirmPassword.isBlank() ->
                ValidationResult.Error("Please re-enter your password")
            password != confirmPassword ->
                ValidationResult.Error("Passwords do not match")
            else ->
                ValidationResult.Success
        }
    }
}