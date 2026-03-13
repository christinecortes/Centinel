package com.example.centinel.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.centinel.ui.model.BudgetProgressUi
import com.example.centinel.ui.model.CategorySelectUi
import com.example.centinel.data.Recurrence
import com.example.centinel.ui.model.RecurrenceSelectUi
import com.example.centinel.data.local.entity.Budget
import com.example.centinel.data.local.view.BudgetDetailsView
import com.example.centinel.data.local.view.TransactionDetailsView
import com.example.centinel.data.repository.interfaces.AuthRepository
import com.example.centinel.data.repository.interfaces.BudgetRepository
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.data.repository.interfaces.TransactionRepository
import com.example.centinel.util.CategoryIconMapper
import com.example.centinel.util.IdGenerator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.LocalDateTime
import javax.inject.Inject

data class BudgetState(

    // Form state
    val name: String = "",
    val nameError: String? = null,
    val categoryId: Long? = null,
    val categoryError: String? = null,
    val amountInput: String = "",
    val amountError: String? = null,
    val startDate: LocalDate = LocalDate.now(),
    val endDate: LocalDate? = null,
    val recurrence: Recurrence = Recurrence.ONCE,
    val recurrenceError: String? = null,
    val note: String = "",

    // Content state
    val budgets: List<BudgetDetailsView> = emptyList(),
    val searchQuery: String = "",
    val selectedBudget: Budget? = null,
    val categories: List<CategorySelectUi> = emptyList(),
    val transactions: List<TransactionDetailsView> = emptyList(),
    val recurrenceOptions: List<RecurrenceSelectUi> = emptyList(),

    val spent: BigDecimal = BigDecimal.ZERO,
    val percentage: BigDecimal = BigDecimal.ZERO,
    val isOverspent: Boolean = false,
    val windowStart: LocalDate? = null,
    val windowEnd: LocalDate? = null,
    val budgetProgress: Map<Long, BudgetProgressUi> = emptyMap(),

    // Process state
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val isDeleted: Boolean = false
)

@HiltViewModel
class BudgetViewModel @Inject constructor(
    private val budgetRepository: BudgetRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    //private val userId = "CentinelUser"
    private val userId: String
        get() = authRepository.getCurrentUserId()
            ?: error("User not logged in")
    private val _state = MutableStateFlow(BudgetState())
    val state: StateFlow<BudgetState> = _state.asStateFlow()
    private var hasLoadedBudget = false

    private val searchFlow = MutableStateFlow("")

    private inline fun update(block: BudgetState.() -> BudgetState) {
        _state.update { it.block() }
    }

    init {
        observeBudgets()
        loadRecurrenceOptions()
        observeCategories()
    }

    // Search

    fun updateSearchQuery(query: String) {
        update { copy(searchQuery = query) }
        searchFlow.value = query
    }

    // Observe lists

    @OptIn(ExperimentalCoroutinesApi::class)
    private fun observeBudgets() {
        viewModelScope.launch {

            val budgetsFlow = searchFlow
                .flatMapLatest { query ->
                    if (query.isBlank()) {
                        budgetRepository.getBudgetDetails(userId)
                    } else {
                        budgetRepository.searchByBudgetName(userId, query)
                    }
                }

            combine(
                budgetsFlow,
                transactionRepository.getAllTransactionDetails(userId)
            ) { budgets, transactions ->

                val progressMap = budgets.associate { budget ->

                    val categoryId =
                        budget.categoryId ?: return@associate budget.budgetId to BudgetProgressUi(
                            spent = BigDecimal.ZERO,
                            percent = 0f,
                            isOverspent = false
                        )

                    val window = getCurrentWindow(
                        startDate = budget.startDate,
                        recurrence = budget.recurrence
                    )

                    val spent = transactions
                        .filter {
                            it.transactionType.name == "EXPENSE" &&
                                    it.categoryId == categoryId &&
                                    !it.dateTime.toLocalDate().isBefore(window.start) &&
                                    !it.dateTime.toLocalDate().isAfter(window.end)
                        }
                        .fold(BigDecimal.ZERO) { acc, tx ->
                            acc + tx.amount
                        }

                    val percent =
                        if (budget.amountLimit > BigDecimal.ZERO)
                            spent.divide(
                                budget.amountLimit,
                                4,
                                RoundingMode.HALF_UP
                            ).toFloat()
                        else 0f

                    budget.budgetId to BudgetProgressUi(
                        spent = spent,
                        percent = percent,
                        isOverspent = percent > 1f
                    )
                }

                budgets to progressMap
            }.collect { (budgets, progressMap) ->
                update {
                    copy(
                        budgets = budgets,
                        budgetProgress = progressMap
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

    fun loadBudget(budgetId: Long) {
        if (hasLoadedBudget) return

        viewModelScope.launch {
            val budget = budgetRepository.getBudgetById(budgetId, userId)
                ?: return@launch

            update {
                copy(
                    selectedBudget = budget,
                    name = budget.name,
                    categoryId = budget.categoryId,
                    amountInput = budget.amountLimit.toPlainString(),
                    startDate = budget.startDate,
                    endDate = budget.endDate,
                    recurrence = budget.recurrence,
                    note = budget.note.orEmpty()
                )
            }

            hasLoadedBudget = true
        }
    }

    private data class BudgetWindow(
        val start: LocalDate,
        val end: LocalDate
    )

    private fun getCurrentWindow(
        startDate: LocalDate,
        recurrence: Recurrence
    ): BudgetWindow {

        val today = LocalDate.now()

        if (recurrence == Recurrence.ONCE) {
            return BudgetWindow(startDate, startDate)
        }

        if (today.isBefore(startDate)) {
            return BudgetWindow(
                start = startDate,
                end = calculateEnd(startDate, recurrence)
            )
        }

        val periodsPassed = when (recurrence) {
            Recurrence.WEEKLY ->
                java.time.temporal.ChronoUnit.WEEKS.between(startDate, today)

            Recurrence.MONTHLY ->
                java.time.temporal.ChronoUnit.MONTHS.between(startDate, today)

            Recurrence.YEARLY ->
                java.time.temporal.ChronoUnit.YEARS.between(startDate, today)

            else -> 0
        }

        val periodStart = when (recurrence) {
            Recurrence.WEEKLY -> startDate.plusWeeks(periodsPassed)
            Recurrence.MONTHLY -> startDate.plusMonths(periodsPassed)
            Recurrence.YEARLY -> startDate.plusYears(periodsPassed)
            else -> startDate
        }

        return BudgetWindow(
            start = periodStart,
            end = calculateEnd(periodStart, recurrence)
        )
    }

    private fun calculateEnd(
        start: LocalDate,
        recurrence: Recurrence
    ): LocalDate =
        when (recurrence) {
            Recurrence.WEEKLY -> start.plusWeeks(1).minusDays(1)
            Recurrence.MONTHLY -> start.plusMonths(1).minusDays(1)
            Recurrence.YEARLY -> start.plusYears(1).minusDays(1)
            else -> start
        }

    fun loadTransactionsForBudget(budgetId: Long) {

        viewModelScope.launch(Dispatchers.IO) {

            val budget = budgetRepository.getBudgetById(budgetId, userId)
                ?: return@launch

            val categoryId = budget.categoryId ?: return@launch

            val window = getCurrentWindow(
                startDate = budget.startDate,
                recurrence = budget.recurrence
            )

            transactionRepository
                .getBudgetTransactions(
                    userId = userId,
                    categoryId = categoryId,
                    startDate = window.start,
                    endDate = window.end
                )
                .collect { list ->

                    val spent = list.fold(BigDecimal.ZERO) { acc, tx ->
                        acc + tx.amount
                    }

                    val percent =
                        if (budget.amountLimit > BigDecimal.ZERO)
                            spent.divide(budget.amountLimit, 4, RoundingMode.HALF_UP)
                        else BigDecimal.ZERO

                    withContext(Dispatchers.Main) {
                        update {
                            copy(
                                transactions = list,
                                spent = spent,
                                percentage = percent,
                                isOverspent = percent > BigDecimal.ONE,
                                windowStart = window.start,
                                windowEnd = window.end
                            )
                        }
                    }
                }
        }
    }

    private fun loadRecurrenceOptions() {
        val options = Recurrence.entries.map {
            RecurrenceSelectUi(
                value = it,
                label = it.name.lowercase()
                    .replaceFirstChar { c -> c.uppercase() }
            )
        }

        update { copy(recurrenceOptions = options) }
    }

    // Form updates

    fun onNameChange(value: String) =
        update { copy(name = value, nameError = null) }

    fun onCategoryChange(id: Long?) =
        update { copy(categoryId = id, categoryError = null) }

    fun onAmountChange(value: String) =
        update { copy(amountInput = value, amountError = null) }

    fun onStartDateChange(value: LocalDate) =
        update { copy(startDate = value) }

    fun onEndDateChange(value: LocalDate?) =
        update { copy(endDate = value) }

    fun onRecurrenceChange(value: Recurrence) {
        update {
            copy(
                recurrence = value,
                recurrenceError = null
            )
        }
    }

    fun onNoteChange(value: String) =
        update { copy(note = value) }

    fun onCategorySelected(categoryId: Long) {
        update {
            copy(
                categoryId = categoryId,
                categoryError = null
            )
        }
    }

    // Validation

    private fun validate(): Boolean {
        val s = _state.value
        var valid = true

        fun fail(block: BudgetState.() -> BudgetState) {
            valid = false
            update(block)
        }

        if (s.name.isBlank())
            fail { copy(nameError = "Budget name is required") }

        if (s.categoryId == null)
            fail { copy(categoryError = "Category is required") }

        if (parseAmount() == null)
            fail { copy(amountError = "Invalid amount") }

        return valid
    }

    // Create and Update
    fun saveBudget() {
        if (!validate()) return
        persistBudget(budgetId = null)
    }

    fun updateBudget(budgetId: Long) {
        if (!validate()) return
        persistBudget(budgetId)
    }

    private fun persistBudget(budgetId: Long?) {
        val s = _state.value

        _state.update { it.copy(isSaving = true) }

        viewModelScope.launch {

            val id = budgetId ?: IdGenerator.generateLongId()

            budgetRepository.upsertBudget(
                s.toEntity(id)
            )

            hasLoadedBudget = false
            _state.update { it.copy(isSaved = true) }
        }
    }

    // Delete

    fun deleteBudget(budgetId: Long) {
        viewModelScope.launch {
            val budget = budgetRepository.getBudgetById(budgetId, userId)
                ?: return@launch

            budgetRepository.deleteBudget(budget)

            update { copy(isDeleted = true) }
        }
    }

    fun deleteTransaction(transactionId: Long) {
        viewModelScope.launch {

            val transaction = transactionRepository
                .getTransactionById(transactionId, userId)
                ?: return@launch

            transactionRepository.deleteTransaction(transaction)
        }
    }

    // Helpers

    private fun parseAmount(): BigDecimal? =
        _state.value.amountInput.cleanMoney()

    fun clearFlags() {
        update { copy(isSaved = false, isDeleted = false) }
    }

    private fun BudgetState.toEntity(budgetId: Long) = Budget(
        budgetId = budgetId,
        userId = userId,
        categoryId = categoryId,
        name = name.trim(),
        amountLimit = parseAmount()!!,
        note = note.trim().ifBlank { null },
        startDate = startDate,
        endDate = endDate,
        recurrence = recurrence,
        updatedAt = LocalDateTime.now()
    )
}