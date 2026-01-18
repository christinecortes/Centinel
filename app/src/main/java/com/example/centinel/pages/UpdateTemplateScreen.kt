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
import com.example.centinel.model.TransactionType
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTemplateScreen(
    onBack: () -> Unit,
    onSave: () -> Unit = { /* TODO */ }
) {
    var templateName by rememberSaveable { mutableStateOf("Semi-monthly Pay") }
    var transactionName by rememberSaveable { mutableStateOf("Salary") }
    var category by rememberSaveable { mutableStateOf("Salary") }
    var wallet by rememberSaveable { mutableStateOf("Payroll") }
    var amount by rememberSaveable { mutableStateOf("15000") }
    var note by rememberSaveable { mutableStateOf("") }

    var showConfirm by remember { mutableStateOf(false) }
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    //if transfer is the transactiontype
    var transactionType by rememberSaveable { mutableStateOf(TransactionType.EXPENSE) }
    var fromWallet by rememberSaveable { mutableStateOf<String?>(null) }
    var toWallet by rememberSaveable { mutableStateOf<String?>(null) }
    var transferFee by rememberSaveable { mutableStateOf("") }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Template", style = MaterialTheme.typography.headlineLarge) },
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

                var showCategorySheet by remember { mutableStateOf(false) }

                CategoryInputCard(
                    name = category ?: "Select category",
                    onClick = { showCategorySheet = true }
                )

                if (showCategorySheet) {
                    CategoryPickerBottomSheet(
                        expenseOnly = false,
                        onDismiss = {
                            showCategorySheet = false
                        },
                        onCategorySelected = { categoryName ->
                            category = categoryName
                            transactionType = when (categoryName) {
                                "Transfer" -> TransactionType.TRANSFER
                                "Income"   -> TransactionType.INCOME
                                else       -> TransactionType.EXPENSE
                            }
                            showCategorySheet = false
                        }
                    )
                }

                if (transactionType == TransactionType.TRANSFER) {

                    InputDropdownCard(
                        label = "From Wallet",
                        selected = fromWallet,
                        onSelectedChange = { fromWallet = it },
                        options = listOf("GCash", "Payroll", "Cash", "Business"),
                        placeholder = "Select source wallet"
                    )

                    InputDropdownCard(
                        label = "To Wallet",
                        selected = toWallet,
                        onSelectedChange = { toWallet = it },
                        options = listOf("GCash", "Payroll", "Cash", "Business"),
                        placeholder = "Select destination wallet"
                    )

                    InputNumberCard(
                        label = "Amount",
                        value = amount,
                        onValueChange = { amount = it },
                        placeholder = "₱0.00"
                    )

                    TopBoxLabel(label = "Optional")

                    InputNumberCard(
                        label = "Transfer Fee",
                        value = transferFee,
                        onValueChange = { transferFee = it },
                        placeholder = "₱0.00"
                    )

                    InputCard(
                        label = "Note",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Write additional note"
                    )

                } else {

                    InputDropdownCard(
                        label = "Wallet",
                        selected = wallet,
                        onSelectedChange = { wallet = it },
                        options = listOf("GCash", "Payroll", "Cash", "Business"),
                        placeholder = "Select a wallet"
                    )

                    InputNumberCard(
                        label = "Amount",
                        value = amount,
                        onValueChange = { amount = it },
                        placeholder = "₱0.00"
                    )

                    TopBoxLabel(label = "Optional")

                    InputCard(
                        label = "Note",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Write additional note"
                    )

                }

                DeleteCTAButton(
                    text = "Delete Template",
                    onClick = { showConfirm = true }
                )

                ConfirmDeleteDialog(
                    visible = showConfirm,
                    title = "Do you want to delete this template?",
                    message = "This action cannot be undone. Deleting this template will not affect past transactions.",
                    onConfirm = {
                        showConfirm = false
                        // TODO: delete then navigate back
                    },
                    onDismiss = { showConfirm = false }
                )

                SaveButton(onClick = onSave)
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}