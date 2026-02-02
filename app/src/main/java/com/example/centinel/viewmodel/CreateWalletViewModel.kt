package com.example.centinel.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.centinel.model.Wallet
import com.example.centinel.validation.WalletValidationResult
import com.example.centinel.validation.WalletValidator
import java.time.LocalDateTime

class CreateWalletViewModel(
    private val validator: WalletValidator
) : ViewModel() {

    var name by mutableStateOf("")
    var currency by mutableStateOf<String?>(null)
    var amount by mutableStateOf("")

    var hasSubmitted by mutableStateOf(false)
        private set

    var validationResult by mutableStateOf(WalletValidationResult())
        private set

    fun onSaveClicked(onValid: (Wallet) -> Unit) {
        hasSubmitted = true

        validationResult = validator.validateWallet(name, currency, amount)

        if (!validationResult.isValid) return

        val wallet = Wallet(
            walletId = 0,
            userId = 0,
            name = name.trim(),
            currency = currency!!,
            balance = amount.toBigDecimal(),
            createdAt = LocalDateTime.now()
        )

        onValid(wallet)
    }
}

