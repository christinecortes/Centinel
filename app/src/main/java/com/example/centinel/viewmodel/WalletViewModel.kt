package com.example.centinel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.data.local.entity.Transaction
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDateTime
import javax.inject.Inject
import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.WalletDetailsView
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.TransactionRepository
import com.example.centinel.data.repository.interfaces.WalletRepository
import com.example.centinel.ui.pages.formatMoney
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import com.example.centinel.util.IdGenerator

data class WalletState(

    // Form state
    val name: String = "",
    val nameError: String? = null,
    val currency: String = "PHP",
    val currencyError: String? = null,
    val balanceInput: String = "",
    val balanceError: String? = null,

    // Content state
    val wallets: List<WalletDetailsView> = emptyList(),
    val searchQuery: String = "",
    val selectedWallet: Wallet? = null,
    val transactions: List<Transaction> = emptyList(),

    // Process state
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)

@HiltViewModel
class WalletViewModel @Inject constructor(
    private val walletRepository: WalletRepository,
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    //private val userId = "CentinelUser"
    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")
    private var hasLoadedWallet = false
    private val _state = MutableStateFlow(WalletState())
    val state: StateFlow<WalletState> = _state.asStateFlow()

    private val searchFlow = MutableStateFlow("")

    init {
        observeWallets()
    }

    // Search

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
        searchFlow.value = query
    }

    // Wallet lists
    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeWallets() {
        viewModelScope.launch {
            searchFlow
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        walletRepository.getWalletDetails(userId)
                    } else {
                        walletRepository.searchByWalletName(userId, query)
                    }
                }
                .collect { wallets ->
                    _state.update { it.copy(wallets = wallets) }
                }
        }
    }

    // Wallet Selection
    fun loadWalletWithTransactions(walletId: Long) {
        viewModelScope.launch {
            val wallet = walletRepository.getWalletById(walletId, userId) ?: return@launch

            _state.update {
                it.copy(selectedWallet = wallet)
            }

            transactionRepository
                .getTransactionsByWallet(walletId, userId)
                .collect { txs ->
                    _state.update { it.copy(transactions = txs) }
                }
        }
    }

    fun deleteTransaction(transaction: Transaction) {
        viewModelScope.launch {
            transactionRepository.deleteTransaction(transaction)
        }
    }

    // Form Updates
    fun onNameChange(value: String) =
        _state.update { it.copy(name = value, nameError = null) }

//    fun onCurrencyChange(value: String?) =
//        _state.update { it.copy(currency = value, currencyError = null) }

    fun onBalanceChange(value: String) =
        _state.update { it.copy(balanceInput = value, balanceError = null) }

    // Validation
    private fun validate(): Boolean {
        val s = _state.value
        var valid = true

        fun error(update: WalletState.() -> WalletState) {
            valid = false
            _state.update { it.update() }
        }

        if (s.name.isBlank())
            error { copy(nameError = "Wallet name is required") }
        else if (s.name.length < 3)
            error { copy(nameError = "Wallet name must be at least 3 characters") }

//        if (s.currency == null)
//            error { copy(currencyError = "Please select a currency") }

        if (s.balanceInput.isNotBlank() && parseBalance() == null)
            error { copy(balanceError = "Invalid amount format") }

        return valid
    }

    // Create and Update

    fun saveWallet() {
        if (!validate()) return
        persistWallet(walletId = null)
    }

    fun updateWallet(walletId: Long) {
        if (!validate()) return
        persistWallet(walletId)
    }

    private fun persistWallet(walletId: Long?) {
        val s = _state.value

        val trimmedName = s.name.trim()

        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {

            val id = walletId ?: IdGenerator.generateLongId()
            val existing = walletId?.let {
                walletRepository.getWalletById(it, userId)
            }

            walletRepository.upsertWallet(
                Wallet(
                    walletId = id,
                    userId = userId,
                    name = trimmedName,
                    initialBalance = parseBalance() ?: BigDecimal.ZERO,
                    currency = s.currency,
                    createdAt = existing?.createdAt ?: LocalDateTime.now(),
                    updatedAt = LocalDateTime.now()
                )
            )
            _state.update { it.copy(isSaved = true) }
        }
    }

    // Load and Delete

    fun loadWallet(walletId: Long) {
        if (hasLoadedWallet) return

        viewModelScope.launch {
            val wallet = walletRepository.getWalletById(walletId, userId) ?: return@launch

            _state.update {
                it.copy(
                    name = wallet.name,
                    currency = wallet.currency,
                    balanceInput = formatMoney(wallet.initialBalance)
                )
            }
        }
        hasLoadedWallet = true
    }

    fun deleteWallet(walletId: Long) {
        viewModelScope.launch {
            walletRepository.getWalletById(walletId, userId)?.let {
                walletRepository.deleteWallet(it)
                _state.update { it.copy(isDeleted = true) }
            }
        }
    }

    // Utils

    private fun parseBalance(): BigDecimal? =
        _state.value.balanceInput
            .replace(",", "")
            .replace("₱", "")
            .trim()
            .toBigDecimalOrNull()

    fun clearSavedFlag() {
        _state.update { it.copy(isSaved = false) }
    }
}