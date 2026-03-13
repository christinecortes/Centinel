package com.example.centinel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.ui.model.CategorySelectUi
import com.example.centinel.data.TransactionType
import com.example.centinel.ui.model.WalletSelectUi
import com.example.centinel.data.local.entity.Transaction
import com.example.centinel.data.local.view.TemplateDetailsView
import com.example.centinel.data.local.view.TransactionDetailsView
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.data.repository.interfaces.TemplateRepository
import com.example.centinel.data.repository.interfaces.TransactionRepository
import com.example.centinel.data.repository.interfaces.WalletRepository
import com.example.centinel.util.CategoryIconMapper
import com.example.centinel.util.IdGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import javax.inject.Inject

data class TransactionState(

    // Form state
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now(),
    val name: String = "",
    val nameError: String? = null,
    val transactionType: TransactionType = TransactionType.EXPENSE,
    val walletId: Long? = null,
    val walletError: String? = null,
    val targetWalletId: Long? = null,
    val targetWalletError: String? = null,
    val categoryId: Long? = null,
    val categoryError: String? = null,
    val amountInput: String = "",
    val amountError: String? = null,
    val transferFeeInput: String = "",
    val transferFeeError: String? = null,
    val note: String = "",

    // Content state
    val transactions: List<TransactionDetailsView> = emptyList(),
    val searchQuery: String = "",
    val selectedTransaction: Transaction? = null,
    val categories: List<CategorySelectUi> = emptyList(),
    val wallets: List<WalletSelectUi> = emptyList(),
    val templates: List<TemplateDetailsView> = emptyList(),

    // Process state
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)

val TransactionState.isTransfer: Boolean
    get() = transactionType == TransactionType.TRANSFER

@HiltViewModel
class TransactionViewModel @Inject constructor(
    private val transactionRepository: TransactionRepository,
    private val categoryRepository: CategoryRepository,
    private val walletRepository: WalletRepository,
    private val templateRepository: TemplateRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    //private val userId = "CentinelUser"
    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")

    private val _state = MutableStateFlow(TransactionState())
    val state: StateFlow<TransactionState> = _state.asStateFlow()

    private var hasLoadedTransaction = false

    private val searchFlow = MutableStateFlow("")

    //helper
    private inline fun update(block: TransactionState.() -> TransactionState) {
        _state.update { it.block() }
    }

    init {
        observeAllTransactions()
        observeWallets()
        observeCategories()
    }

    // Search

    fun updateSearchQuery(query: String) {
        update { copy(searchQuery = query) }
        searchFlow.value = query
    }

    // Observe lists

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeAllTransactions() {
        viewModelScope.launch {
            searchFlow
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        transactionRepository.getAllTransactionDetails(userId)
                    } else {
                        transactionRepository.searchByTransactionName(userId, query)
                    }
                }
                .collect { list ->
                    update { copy(transactions = list) }
                }
        }
    }

    fun observeTemplates() {
        viewModelScope.launch {
            templateRepository.getTemplates(userId)
                .collect { list ->
                    update { copy(templates = list) }
                }
        }
    }

    fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.getCategoriesByUser(userId).collect { list ->
                _state.update {
                    it.copy(
                        categories = list.map { category ->
                            CategorySelectUi(
                                id = category.categoryId,
                                name = category.name,
                                transactionType = category.transactionType,
                                icon = CategoryIconMapper.fromKey(category.icon)
                            )
                        }
                    )
                }
            }
        }
    }
    fun observeWallets() {
        viewModelScope.launch {
            walletRepository.getWalletsByUser(userId).collect { list ->
                update {
                    copy(
                        wallets = list.map {
                            WalletSelectUi(
                                id = it.walletId,
                                name = it.name
                            )
                        }
                    )
                }
            }
        }
    }

    // Load

    fun loadTransaction(transactionId: Long) {
        if (hasLoadedTransaction) return

        viewModelScope.launch {
            val tx = transactionRepository.getTransactionById(transactionId, userId) ?: return@launch

            _state.update {
                it.copy(
                    selectedTransaction = tx,
                    date = tx.dateTime.toLocalDate(),
                    time = tx.dateTime.toLocalTime(),
                    name = tx.name,
                    transactionType = tx.transactionType,
                    walletId = tx.walletId,
                    targetWalletId = tx.targetWalletId,
                    categoryId = tx.categoryId,
                    amountInput = tx.amount.toPlainString(),
                    transferFeeInput = tx.transferFee?.toPlainString() ?: "",
                    note = tx.note.orEmpty()
                )
            }

            hasLoadedTransaction = true
        }
    }


    // Form updates
    fun onNameChange(value: String) = update { copy(name = value, nameError = null) }
    fun onDateChange(value: LocalDate) = update { copy(date = value) }
    fun onTimeChange(value: LocalTime) = update { copy(time = value) }
    fun onAmountChange(value: String) = update { copy(amountInput = value, amountError = null) }
    fun onTransferFeeChange(value: String) =
        update { copy(transferFeeInput = value, transferFeeError = null) }
    fun onNoteChange(value: String) = update { copy(note = value) }
    fun onWalletChange(walletId: Long?) =
        update { copy(walletId = walletId, walletError = null, targetWalletError = null) }
    fun onTargetWalletChange(walletId: Long?) =
        update { copy(targetWalletId = walletId, targetWalletError = null, walletError = null) }
    fun onCategorySelected(categoryId: Long) {
        val category = _state.value.categories.firstOrNull { it.id == categoryId }
            ?: return

        _state.update {
            it.copy(
                categoryId = categoryId,
                transactionType = category.transactionType,
                categoryError = null
            )
        }
    }
    fun onTransferSelected() {
        update {
            copy(
                transactionType = TransactionType.TRANSFER,
                categoryId = null,
                categoryError = null
            )
        }
    }

    fun applyTemplate(templateId: Long) {
        viewModelScope.launch {
            val template = templateRepository.getTemplateById(templateId, userId)
                ?: return@launch

            update {
                copy(
                    name = template.transactionName,
                    transactionType = template.transactionType,
                    walletId = template.walletId,
                    targetWalletId = template.targetWalletId,
                    categoryId = template.categoryId,
                    amountInput = template.amount.toPlainString(),
                    transferFeeInput = template.transferFee?.toPlainString() ?: "",
                    note = template.note.orEmpty(),

                    // Clear errors
                    nameError = null,
                    walletError = null,
                    targetWalletError = null,
                    categoryError = null,
                    amountError = null,
                    transferFeeError = null
                )
            }
        }
    }

    // Validation
    private fun validate(): Boolean {
        val s = _state.value
        var valid = true

        fun fail(block: TransactionState.() -> TransactionState) {
            valid = false
            update(block)
        }

        if (s.name.trim().isBlank())
            fail { copy(nameError = "Transaction name is required") }

        if (s.walletId == null)
            fail { copy(walletError = "Wallet is required") }

        // Category (required for non-transfer)
        if (
            s.transactionType != TransactionType.TRANSFER &&
            s.categoryId == null
        ) {
            fail { copy(categoryError = "Category is required") }
        }

        if (s.isTransfer) {
            if (s.walletId == null)
                fail { copy(walletError = "Source wallet is required") }

            if (s.targetWalletId == null)
                fail { copy(targetWalletError = "Destination wallet is required") }

            if (
                s.walletId != null &&
                s.targetWalletId != null &&
                s.walletId == s.targetWalletId
                )
                fail {
                    copy(
                        walletError = "Wallets must be different",
                        targetWalletError = "Wallets must be different"
                    )
                }
        }

        if (parseAmount() == null)
            fail { copy(amountError = "Invalid amount") }

        return valid
    }

    // Create and Update
    fun saveTransaction() {
        if (!validate()) return
        persistTransaction(transactionId = null)
    }

    fun updateTransaction(transactionId: Long) {
        if (!validate()) return
        persistTransaction(transactionId)
    }

    private fun persistTransaction(transactionId: Long?) {
        val s = _state.value

        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {

            val id = transactionId ?: IdGenerator.generateLongId()

            transactionRepository.upsertTransaction(
                s.toEntity(id)
            )

            hasLoadedTransaction = false
            _state.update { it.copy(isSaved = true) }
        }
    }

    // Delete
    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {
            val transaction = transactionRepository.getTransactionById(transactionId, userId)
                ?: return@launch

            transactionRepository.deleteTransaction(transaction)

            _state.update {
                it.copy(isDeleted = true)
            }
        }
    }

    // Utils
    private fun parseAmount(): BigDecimal? =
        _state.value.amountInput.cleanMoney()

    private fun parseTransferFee(): BigDecimal? =
        _state.value.transferFeeInput.cleanMoney()

    fun clearFlags() {
        update { copy(isSaved = false, isDeleted = false) }
    }

    private fun TransactionState.toEntity(transactionId: Long) = Transaction(
        transactionId = transactionId,
        userId = userId,
        walletId = walletId!!,
        targetWalletId = if (isTransfer) targetWalletId else null,
        dateTime = LocalDateTime.of(date, time),
        name = name.trim(),
        amount = parseAmount()!!,
        transactionType = transactionType,
        note = note.trim().ifBlank { null },
        categoryId = if (isTransfer) null else categoryId,
        transferFee = if (isTransfer) parseTransferFee() else null,
        priceImage = null,
        updatedAt = LocalDateTime.now()
    )

}

fun String.cleanMoney(): BigDecimal? =
    replace(",", "")
        .replace("₱", "")
        .trim()
        .toBigDecimalOrNull()