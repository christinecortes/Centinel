package com.example.centinel.ui.state

data class InputFieldState (
    val value: String = "",
    val error: String? = null,
    val isTouched: Boolean = false
) {
    fun isValid(): Boolean {
        return value.isNotBlank() && error == null
    }
}