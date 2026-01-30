package com.example.centinel.domain.validation

import android.util.Patterns

class ValidateEmailUseCase {
    operator fun invoke(email: String): ValidationResult {
        return when {
            email.isBlank() ->
                ValidationResult.Error("Email cannot be empty")
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                ValidationResult.Error("Enter valid email address")
            else ->
                ValidationResult.Success
        }
    }
}
