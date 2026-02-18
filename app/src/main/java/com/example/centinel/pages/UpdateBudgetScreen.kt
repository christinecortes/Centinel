package com.example.centinel.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.model.DropdownOption
import com.example.centinel.model.Recurrence
import com.example.centinel.viewmodel.BudgetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateBudgetScreen(
    budgetId: Long,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    val state by viewModel.state.collectAsState()

    var showConfirmDelete by rememberSaveable { mutableStateOf(false) }
    var showCategorySheet by rememberSaveable { mutableStateOf(false) }

    // Load budget
    LaunchedEffect(budgetId) {
        viewModel.loadBudget(budgetId)
    }

    // Navigation flags
    LaunchedEffect(state.isSaved, state.isDeleted) {
        when {
            state.isSaved -> {
                viewModel.clearFlags()
                onBack()
            }
            state.isDeleted -> {
                viewModel.clearFlags()
                onDeleted()
            }
        }
    }

    // Observe categories
    LaunchedEffect(Unit) {
        viewModel.observeCategories()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Budget", style = MaterialTheme.typography.headlineLarge) },
                navigationIcon = {
                    SafeBackButton(
                        onBack = onBack,
                        disabled = state.isSaving
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = chromeColor,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    navigationIconContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        Surface(
            modifier = Modifier
                .padding(innerPadding)
                .padding(top = 8.dp)
                .fillMaxSize(),
            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Spacer(Modifier.height(16.dp))

                TopBoxLabel(label = "Details")

                // Name
                InputCard(
                    label = "Name",
                    value = state.name,
                    onValueChange = viewModel::onNameChange,
                    placeholder = "My Budget",
                    error = state.nameError
                )

                // Category
                val categoryLabel =
                    state.categories
                        .firstOrNull { it.id == state.categoryId }
                        ?.name ?: "Select category"

                CategoryInputCard(
                    name = categoryLabel,
                    error = state.categoryError,
                    onClick = { showCategorySheet = true }
                )

                if (showCategorySheet) {
                    CategoryPickerBottomSheet(
                        categories = state.categories,
                        expenseOnly = true,
                        onDismiss = { showCategorySheet = false },
                        onCategorySelected = { id ->
                            viewModel.onCategorySelected(id)
                            showCategorySheet = false
                        },
                        onTransferSelected = { }
                    )
                }

                // Start date, Recurrence
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(Modifier.weight(1f)) {
                        InputDateCard(
                            label = "Starting Date",
                            value = state.startDate,
                            onValueChange = viewModel::onStartDateChange,
                            placeholder = "Select a date"
                        )
                    }
                    Box(Modifier.weight(1f)) {
                        // Recurrence
                        InputDropdownCard(
                            label = "Recurrence",
                            selectedId = state.recurrence.ordinal.toLong(),
                            options = state.recurrenceOptions.map {
                                DropdownOption(
                                    id = it.value.ordinal.toLong(),
                                    label = it.label
                                )
                            },
                            onSelectedChange = { id ->
                                val recurrence = Recurrence.entries[id.toInt()]
                                viewModel.onRecurrenceChange(recurrence)
                            },
                            placeholder = "Select recurrence",
                            error = state.recurrenceError
                        )
                    }
                }

                // Amount
                InputNumberCard(
                    label = "Amount",
                    value = state.amountInput,
                    onValueChange = viewModel::onAmountChange,
                    placeholder = "₱0.00",
                    error = state.amountError,
                    onScanClick = { /* optional */ }
                )

                TopBoxLabel(label = "Optional")

                // Note
                InputCard(
                    label = "Note",
                    value = state.note,
                    onValueChange = viewModel::onNoteChange,
                    placeholder = "Write additional note",
                )

                DeleteCTAButton(
                    text = "Delete Budget",
                    onClick = { showConfirmDelete = true }
                )

                ConfirmDeleteDialog(
                    visible = showConfirmDelete,
                    title = "Do you want to delete this budget?",
                    message = "This action cannot be undone. Transactions associated with this budget will not be affected.",
                    onConfirm = {
                        showConfirmDelete = false
                        viewModel.deleteBudget(budgetId)
                    },
                    onDismiss = { showConfirmDelete = false }
                )

                SaveButton(
                    onClick = {
                        viewModel.updateBudget(budgetId)
                    },
                    enabled = !state.isSaving
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}