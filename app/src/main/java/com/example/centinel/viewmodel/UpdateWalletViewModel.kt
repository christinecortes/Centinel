package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.model.Wallet
import com.example.centinel.validation.WalletValidationResult
import com.example.centinel.validation.WalletValidator
import java.math.BigDecimal
import java.time.LocalDateTime

class UpdateWalletViewModel(
    private val validator: WalletValidator
) : ViewModel() {

    // Prefilled state
    var name by mutableStateOf("GCash")
    var currency by mutableStateOf("PHP")

    var hasSubmitted by mutableStateOf(false)
        private set

    var validationResult by mutableStateOf(WalletValidationResult())
        private set

    fun onSaveClicked(onValid: (Wallet) -> Unit) {
        hasSubmitted = true

        validationResult = validator.validateWallet(name, currency)

        if (!validationResult.isValid) return

        val updatedWallet = Wallet(
            walletId = 0,
            userId = 0,
            name = name.trim(),
            currency = currency,
            balance = BigDecimal.ZERO,
            createdAt = LocalDateTime.now()
        )

        onValid(updatedWallet)
    }
}
