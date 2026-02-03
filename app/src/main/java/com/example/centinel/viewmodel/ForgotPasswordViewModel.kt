package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.validation.UserValidator

class ForgotPasswordViewModel : ViewModel() {
    var email by mutableStateOf("")
    var emailError by mutableStateOf<String?>(null)

    fun onEmailChange(newValue: String) {
        email = newValue
        emailError = null
    }

    fun sendResetLink(
        onSendReset: () -> Unit,
        onSuccess: () -> Unit
    ) {
        emailError = UserValidator.validateEmail(email)

        if (emailError == null) {
            onSendReset()
            onSuccess()
        }
    }
}

// No database yet