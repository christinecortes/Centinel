package com.example.centinel.ui.pages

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.centinel.ui.model.DropdownOption
import com.example.centinel.data.Recurrence
import com.example.centinel.data.TransactionType
import com.example.centinel.viewmodel.BudgetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBudgetScreen(
    onBack: () -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showCategorySheet by rememberSaveable { mutableStateOf(false) }

    // Navigate back after save
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            viewModel.clearFlags()
            onBack()
        }
    }

    var showInfoDialog by rememberSaveable { mutableStateOf(false) }
    var infoDialogTitle by rememberSaveable { mutableStateOf("") }
    var infoDialogMessage by rememberSaveable { mutableStateOf("") }

    InfoDialog(
        visible = showInfoDialog,
        title = infoDialogTitle,
        message = infoDialogMessage,
        onDismiss = { showInfoDialog = false }
    )

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Budget", style = MaterialTheme.typography.headlineLarge) },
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

        Box(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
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
                        onClick = {
                            val expenseCategories = state.categories.filter {
                                it.transactionType == TransactionType.EXPENSE
                            }

                            if (expenseCategories.isEmpty()) {

                                infoDialogTitle = "No expense categories found"
                                infoDialogMessage =
                                    "Budgets can only be created for expense categories. Please create an expense category first."

                                showInfoDialog = true

                            } else {
                                showCategorySheet = true
                            }
                        }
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
                            onTransferSelected = {}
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
                        onScanClick = { /* optional scanner */ }
                    )

                    TopBoxLabel(label = "Optional")

                    // Note
                    InputCard(
                        label = "Note",
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        placeholder = "Write additional note"
                    )

                    SaveButton(
                        onClick = viewModel::saveBudget,
                        enabled = !state.isSaving
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}