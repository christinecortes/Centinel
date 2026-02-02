package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.validation.UserValidator

class SignUpViewModel : ViewModel() {
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")

    var emailError by mutableStateOf<String?>(null)
    var passwordError by mutableStateOf<String?>(null)
    var confirmPasswordError by mutableStateOf<String?>(null)

    fun onEmailChange(newValue: String) {
        email = newValue
        emailError = null
    }

    fun onPasswordChange(newValue: String) {
        password = newValue
        passwordError = null
    }

    fun onConfirmPasswordChange(newValue: String) {
        confirmPassword = newValue
        confirmPasswordError = null
    }

    fun signUp(onSuccess: () -> Unit) {
        emailError = UserValidator.validateEmail(email)
        passwordError = UserValidator.validatePassword(password)
        confirmPasswordError = UserValidator.validateConfirmPassword(password, confirmPassword)

        if (emailError == null && passwordError == null && confirmPasswordError == null) {
            // No database yet, so we just trigger success
            onSuccess()
        }
    }
}
