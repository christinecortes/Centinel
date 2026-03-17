package com.example.centinel.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.data.TransactionType
import com.example.centinel.data.local.entity.Category
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.util.IdGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject

data class CategoryState(

    // Form state
    val name: String = "",
    val nameError: String? = null,
    val transactionType: TransactionType = TransactionType.EXPENSE,
    val icon: String? = null,
    val iconError: String? = null,

    // Content state
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategory: Category? = null,

    // Process state
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)

@HiltViewModel
class CategoryViewModel @Inject constructor(
    private val categoryRepository: CategoryRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    //private val userId = "CentinelUser"
    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")
    private val _state = MutableStateFlow(CategoryState())
    val state: StateFlow<CategoryState> = _state.asStateFlow()

    private val _selectedType = MutableStateFlow(TransactionType.EXPENSE)
    val selectedType: StateFlow<TransactionType> = _selectedType.asStateFlow()

    fun setSelectedType(type: TransactionType) {
        _selectedType.value = type
    }

    private var hasLoadedCategory = false

    private val searchFlow = MutableStateFlow("")

    init {
        observeCategories()
    }

    // Search

    fun updateSearchQuery(query: String) {
        _state.update { it.copy(searchQuery = query) }
        searchFlow.value = query
    }

    // Observe lists

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeCategories() {
        viewModelScope.launch {
            searchFlow
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        categoryRepository.getCategoriesByUser(userId)
                    } else {
                        categoryRepository.searchByCategoryName(userId, query)
                    }
                }
                .collect { list ->
                    _state.update { it.copy(categories = list) }
                }
        }
    }

    // Load

    fun loadCategory(categoryId: Long) {
        if (hasLoadedCategory) return

        viewModelScope.launch {
            val category = categoryRepository.getCategoryById(categoryId, userId)
                ?: return@launch

            _state.update {
                it.copy(
                    selectedCategory = category,
                    name = category.name,
                    transactionType = category.transactionType,
                    icon = category.icon
                )
            }

            hasLoadedCategory = true
        }
    }

    // Form updates

    fun onNameChange(value: String) =
        _state.update { it.copy(name = value, nameError = null) }

    fun onTransactionTypeChange(type: TransactionType) =
        _state.update { it.copy(transactionType = type) }

    fun onIconChange(icon: String?) =
        _state.update { it.copy(icon = icon, iconError = null) }

    // Validation

    private fun validate(): Boolean {
        val s = _state.value
        var valid = true

        fun fail(block: CategoryState.() -> CategoryState) {
            valid = false
            _state.update(block)
        }

        if (s.name.isBlank())
            fail { copy(nameError = "Category name is required") }

        if (s.icon.isNullOrBlank())
            fail { copy(iconError = "Please select an icon") }

        return valid
    }

    // Create and Update

    fun saveCategory() {
        if (!validate()) return
        persistCategory(categoryId = null)
    }

    fun updateCategory(categoryId: Long) {
        if (!validate()) return
        persistCategory(categoryId)
    }

    private fun persistCategory(categoryId: Long?) {
        val s = _state.value

        _selectedType.value = s.transactionType

        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {

            val id = categoryId ?: IdGenerator.generateLongId()

            categoryRepository.upsertCategory(
                Category(
                    categoryId = id,
                    userId = userId,
                    name = s.name.trim(),
                    transactionType = s.transactionType,
                    icon = s.icon,
                    isDefault = false,
                    updatedAt = LocalDateTime.now()
                )
            )

            hasLoadedCategory = false

            _state.update { it.copy(isSaved = true) }
        }
    }

    // Delete

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            val category = _state.value.categories
                .firstOrNull { it.categoryId == categoryId }
                ?: return@launch

            categoryRepository.deleteCategory(category)

            _state.update {
                it.copy(isDeleted = true)
            }
        }
    }

    fun getDeleteMessage(type: TransactionType): String =
        when (type) {
            TransactionType.EXPENSE ->
                "Budgets using this category will be deleted. " +
                        "Linked transactions and templates will become uncategorized, " +
                        "but their transaction type will be preserved."

            TransactionType.INCOME ->
                "Transactions and templates using this category will become uncategorized, " +
                        "but their transaction type will be preserved."

            else -> ""
        }

    // Helpers

    fun clearFlags() {
        _state.update {
            it.copy(
                isSaved = false,
                isDeleted = false
            )
        }
    }
}