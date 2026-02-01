package com.example.centinel.domain.validation

import android.util.Patterns

class ValidatePasswordUseCase {
    val passwordPattern = Regex(
        "^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@\$!%*#?&])[A-Za-z\\d@\$!%*#?&]{6,}$"
    )
    operator fun invoke(password: String): ValidationResult {
        return when {
            password.isBlank() ->
                ValidationResult.Error("Password cannot be empty")
            password.length < 6 ->
                ValidationResult.Error("Password must be atleast 6 characters")
            !passwordPattern.matches(password) ->
                ValidationResult.Error("Password must contain letters, numbers, and special characters")
            else ->
                ValidationResult.Success
        }
    }
}