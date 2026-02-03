package com.example.centinel.pages

import UpdateBudgetViewModel
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.centinel.model.Budget
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateBudgetScreen(
    viewModel: UpdateBudgetViewModel,
    onBack: () -> Unit,
    onSave: (Budget) -> Unit
) {

    var name by rememberSaveable { mutableStateOf("Monthly Groceries") }
    var category by rememberSaveable { mutableStateOf("Grocery") }
    var startDate by rememberSaveable { mutableStateOf<LocalDate?>(LocalDate.of(2025, 6, 1)) }
    var recurrence by rememberSaveable { mutableStateOf("Monthly") }
    var amount by rememberSaveable { mutableStateOf("5000") }
    var note by rememberSaveable { mutableStateOf("") }

    val errors = viewModel.validationResult
    val showErrors = viewModel.hasSubmitted

    var showConfirm by remember { mutableStateOf(false) }
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    var showCategorySheet by remember { mutableStateOf(false) }



    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Budget", style = MaterialTheme.typography.headlineLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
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
                Column(modifier = Modifier.fillMaxWidth()) {
                    InputCard(
                        label = "Name",
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        placeholder = "My Budget"
                    )
                    if (showErrors && errors.nameError != null) {
                        Text(
                            text = errors.nameError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                // Category
                var showCategorySheet by remember { mutableStateOf(false) }

                Column(modifier = Modifier.fillMaxWidth()) {
                    CategoryInputCard(
                        name = viewModel.category ?: "Select category",
                        onClick = { showCategorySheet = true }
                    )
                    if (showErrors && errors.categoryError != null) {
                        Text(
                            text = errors.categoryError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                if (showCategorySheet) {
                    CategoryPickerBottomSheet(
                        expenseOnly = true,
                        onDismiss = { showCategorySheet = false },
                        onCategorySelected = { categoryName ->
                            viewModel.category = categoryName
                        }
                    )
                }

                InputDateCard(
                    label = "Starting Date",
                    value = viewModel.startDate,
                    onValueChange = { viewModel.startDate = it },
                    placeholder = "Select a date"
                )


                // Recurrence
                InputDropdownCard(
                    label = "Recurrence",
                    selected = viewModel.recurrence,
                    onSelectedChange = { viewModel.recurrence = it },
                    options = listOf("Daily", "Weekly", "Monthly", "Yearly"),
                    placeholder = "Select recurrence"
                )

                // Amount
                Column(modifier = Modifier.fillMaxWidth()) {
                    InputNumberCard(
                        label = "Amount",
                        value = viewModel.amount,
                        onValueChange = { viewModel.amount = it },
                        placeholder = "₱0.00",
                        onScanClick = { /* optional */ }
                    )
                    if (showErrors && errors.amountError != null) {
                        Text(
                            text = errors.amountError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                TopBoxLabel(label = "Optional")

                // Note
                InputCard(
                    label = "Note",
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "Write additional note"
                )

                DeleteCTAButton(
                    text = "Delete Budget",
                    onClick = { showConfirm = true }
                )

                ConfirmDeleteDialog(
                    visible = showConfirm,
                    title = "Do you want to delete this budget?",
                    message = "This action cannot be undone. Transactions associated with this budget will not be affected.",
                    onConfirm = {
                        showConfirm = false
                        onBack()
                    }, // TODO: delete then navigate back
                    onDismiss = { showConfirm = false }
                )

                SaveButton(
                    onClick = {
                        viewModel.onSaveClicked(onSave)
                    }
                )
                Spacer(Modifier.height(32.dp))

            }
        }
    }
}