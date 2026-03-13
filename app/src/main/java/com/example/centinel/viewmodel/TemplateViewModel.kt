package com.example.centinel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.ui.model.CategorySelectUi
import com.example.centinel.data.TransactionType
import com.example.centinel.ui.model.WalletSelectUi
import com.example.centinel.data.local.entity.Template
import com.example.centinel.data.local.view.TemplateDetailsView
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.data.repository.interfaces.TemplateRepository
import com.example.centinel.data.repository.interfaces.WalletRepository
import com.example.centinel.util.CategoryIconMapper
import com.example.centinel.util.IdGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.math.BigDecimal
import java.time.LocalDateTime
import javax.inject.Inject

data class TemplateState(

    // Form state
    val templateName: String = "",
    val templateNameError: String? = null,
    val transactionName: String = "",
    val transactionNameError: String? = null,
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
    val templates: List<TemplateDetailsView> = emptyList(),
    val searchQuery: String = "",
    val selectedTemplate: Template? = null,
    val wallets: List<WalletSelectUi> = emptyList(),
    val categories: List<CategorySelectUi> = emptyList(),

    // Process state
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false,
    val isLoaded: Boolean = false
)

val TemplateState.isTransfer: Boolean
    get() = transactionType == TransactionType.TRANSFER

@HiltViewModel
class TemplateViewModel @Inject constructor(
    private val templateRepository: TemplateRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    //private val userId = "CentinelUser"
    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")

    private val _state = MutableStateFlow(TemplateState())
    val state: StateFlow<TemplateState> = _state.asStateFlow()

    private val searchFlow = MutableStateFlow("")

    private inline fun update(block: TemplateState.() -> TemplateState) {
        _state.update { it.block() }
    }

    init {
        observeTemplates()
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
    private fun observeTemplates() {
        viewModelScope.launch {
            searchFlow
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        templateRepository.getTemplates(userId)
                    } else {
                        templateRepository.searchByTemplateName(userId, query)
                    }
                }
                .collect { list ->
                    update { copy(templates = list) }
                }
        }
    }

    fun observeWallets() {
        viewModelScope.launch {
            walletRepository.getWalletsByUser(userId)
                .collect { list ->
                    update {
                        copy(
                            wallets = list.map {
                                WalletSelectUi(it.walletId, it.name)
                            }
                        )
                    }
                }
        }
    }

    fun observeCategories() {
        viewModelScope.launch {
            categoryRepository.getCategoriesByUser(userId)
                .collect { list ->
                    update {
                        copy(
                            categories = list.map {
                                CategorySelectUi(
                                    id = it.categoryId,
                                    name = it.name,
                                    transactionType = it.transactionType,
                                    icon = CategoryIconMapper.fromKey(it.icon)
                                )
                            }
                        )
                    }
                }
        }
    }

    // Load

    fun loadTemplate(templateId: Long) {
        viewModelScope.launch {
            val template = templateRepository
                .getTemplateById(templateId, userId)
                ?: return@launch

            update {
                copy(
                    selectedTemplate = template,
                    templateName = template.templateName,
                    transactionName = template.transactionName,
                    transactionType = template.transactionType,
                    walletId = template.walletId,
                    targetWalletId = template.targetWalletId,
                    categoryId = template.categoryId,
                    amountInput = template.amount.toPlainString(),
                    transferFeeInput = template.transferFee?.toPlainString() ?: "",
                    note = template.note.orEmpty()
                )
            }
        }
    }

    // Form updates

    fun onTemplateNameChange(value: String) =
        update { copy(templateName = value, templateNameError = null) }

    fun onTransactionNameChange(value: String) =
        update { copy(transactionName = value, transactionNameError = null) }

    fun onAmountChange(value: String) =
        update { copy(amountInput = value, amountError = null) }

    fun onTransferFeeChange(value: String) =
        update { copy(transferFeeInput = value, transferFeeError = null) }

    fun onNoteChange(value: String) =
        update { copy(note = value) }

    fun onWalletChange(id: Long?) =
        update { copy(walletId = id, walletError = null, targetWalletError = null) }

    fun onTargetWalletChange(id: Long?) =
        update { copy(targetWalletId = id, targetWalletError = null, walletError = null) }

    fun onCategorySelected(categoryId: Long) {
        val category = _state.value.categories.firstOrNull { it.id == categoryId }
            ?: return

        update {
            copy(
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

    // Validation

    private fun validate(): Boolean {
        val s = _state.value
        var valid = true

        fun fail(block: TemplateState.() -> TemplateState) {
            valid = false
            update(block)
        }

        if (s.templateName.isBlank())
            fail { copy(templateNameError = "Template name is required") }

        if (s.transactionName.isBlank())
            fail { copy(transactionNameError = "Transaction name is required") }

        if (parseAmount() == null)
            fail { copy(amountError = "Invalid amount") }

        if (s.isTransfer) {
            if (s.walletId == null)
                fail { copy(walletError = "Source wallet is required") }

            if (s.targetWalletId == null)
                fail { copy(targetWalletError = "Destination wallet is required") }

            if (s.walletId != null &&
                s.targetWalletId != null &&
                s.walletId == s.targetWalletId
            )
                fail {
                    copy(
                        walletError = "Wallets must be different",
                        targetWalletError = "Wallets must be different"
                    )
                }
        } else {
            if (s.walletId == null)
                fail { copy(walletError = "Wallet is required") }

            if (s.categoryId == null)
                fail { copy(categoryError = "Category is required") }
        }

        return valid
    }

    // Create and Update

    fun saveTemplate() {
        if (!validate()) return
        persistTemplate(templateId = null)
    }

    fun updateTemplate(templateId: Long) {
        if (!validate()) return
        persistTemplate(templateId)
    }

    private fun persistTemplate(templateId: Long?) {
        val s = _state.value

        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {

            val id = templateId ?: IdGenerator.generateLongId()

            templateRepository.upsertTemplate(
                s.toEntity(id)
            )

            _state.update { it.copy(isSaved = true) }
        }
    }

    // Delete

    fun deleteTemplate(templateId: Long) {
        viewModelScope.launch {
            val template = templateRepository.getTemplateById(templateId, userId)
                ?: return@launch

            templateRepository.deleteTemplate(template)

            update { copy(isDeleted = true) }
        }
    }

    // Helpers

    private fun parseAmount(): BigDecimal? =
        _state.value.amountInput.cleanMoney()

    private fun parseTransferFee(): BigDecimal? =
        _state.value.transferFeeInput.cleanMoney()

    fun clearFlags() {
        update { copy(isSaved = false, isDeleted = false) }
    }

    private fun TemplateState.toEntity(templateId: Long) = Template(
        templateId = templateId,
        userId = userId,
        templateName = templateName.trim(),
        transactionName = transactionName.trim(),
        amount = parseAmount()!!,
        walletId = walletId!!,
        targetWalletId = if (isTransfer) targetWalletId else null,
        transactionType = transactionType,
        categoryId = if (isTransfer) null else categoryId,
        note = note.trim().ifBlank { null },
        transferFee = if (isTransfer) parseTransferFee() else null,
        updatedAt = LocalDateTime.now()
    )
}
