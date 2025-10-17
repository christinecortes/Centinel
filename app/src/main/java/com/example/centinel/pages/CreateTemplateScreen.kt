package com.example.centinel.pages

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTemplateScreen(
    onBack: () -> Unit,
    onSave: () -> Unit = { /* TODO */ }
) {

    var templateName by rememberSaveable { mutableStateOf("") }
    var transactionName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var wallet by rememberSaveable { mutableStateOf<String?>(null) }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Template", style = MaterialTheme.typography.headlineLarge) },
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

                InputCard(
                    label = "Template Name",
                    value = templateName,
                    onValueChange = { templateName = it },
                    placeholder = "My Template"
                )

                InputCard(
                    label = "Transaction Name",
                    value = transactionName,
                    onValueChange = { transactionName = it },
                    placeholder = "My Transaction"
                )

                InputDropdownCard(
                    label = "Category",
                    selected = category,
                    onSelectedChange = { category = it },
                    options = listOf("Grocery", "Food", "Bills", "Rent", "Salary", "Transfer"),
                    placeholder = "Select a category"
                )

                InputDropdownCard(
                    label = "Wallet",
                    selected = wallet,
                    onSelectedChange = { wallet = it },
                    options = listOf("GCash", "Payroll", "Business", "Cash", "Savings"),
                    placeholder = "Select a wallet"
                )

                InputNumberCard(
                    label = "Amount",
                    value = amount,
                    onValueChange = { amount = it },
                    placeholder = "₱0.00",
                    onScanClick = { /* optional scanner */ }
                )

                TopBoxLabel(label = "Optional")

                InputCard(
                    label = "Note",
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "Write additional note"
                )

                SaveButton(onClick = onSave)
            }
        }
    }
}