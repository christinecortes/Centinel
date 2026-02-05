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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBudgetScreen(
    onBack: () -> Unit,
    onSave: () -> Unit = { /* TODO */ }
) {
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var startDate by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var recurrence by rememberSaveable { mutableStateOf<String?>(null) }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Budget", style = MaterialTheme.typography.headlineLarge) },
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
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "My Budget"
                    )

                    // Category
                    var showCategorySheet by remember { mutableStateOf(false) }

                    CategoryInputCard(
                        name = category ?: "Select category",
                        onClick = { showCategorySheet = true }
                    )

                    if (showCategorySheet) {
                        CategoryPickerBottomSheet(
                            expenseOnly = true,
                            onDismiss = { showCategorySheet = false },
                            onCategorySelected = { categoryName ->
                                category = categoryName
                            }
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
                                value = startDate,
                                onValueChange = { startDate = it },
                                placeholder = "Select a date"
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            InputDropdownCard(
                                label = "Recurrence",
                                selected = recurrence,
                                onSelectedChange = { recurrence = it },
                                options = listOf("Daily", "Weekly", "Monthly", "Quarterly", "Yearly"),
                                placeholder = "Select recurrence"
                            )
                        }
                    }

                    // Amount
                    InputNumberCard(
                        label = "Amount",
                        value = amount,
                        onValueChange = { amount = it },
                        placeholder = "₱0.00",
                        onScanClick = { /* optional scanner */ }
                    )

                    TopBoxLabel(label = "Optional")

                    // Note
                    InputCard(
                        label = "Note",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Write additional note"
                    )

                    SaveButton(onClick = onSave)
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}