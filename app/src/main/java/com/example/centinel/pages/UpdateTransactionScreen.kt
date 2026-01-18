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
import java.time.LocalDate
import java.time.LocalTime

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTransactionScreen(
    onBack: () -> Unit,
    onSave: () -> Unit = { /* TODO */ }
) {
    var date by rememberSaveable { mutableStateOf<LocalDate?>(LocalDate.of(2025, 9, 17)) }
    var time by rememberSaveable { mutableStateOf<LocalTime?>(LocalTime.of(9, 0)) }
    var name by rememberSaveable { mutableStateOf("Coffee") }
    var category by rememberSaveable { mutableStateOf("Food") }
    var wallet by rememberSaveable { mutableStateOf("GCash") }
    var amount by rememberSaveable { mutableStateOf("105") }
    var note by rememberSaveable { mutableStateOf("Got this from Varacco") }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    var showConfirm by remember { mutableStateOf(false) }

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
                title = { Text("Update Transaction", style = MaterialTheme.typography.headlineLarge) },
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.weight(1f)) {
                            InputDateCard(
                                value = date,
                                onValueChange = { date = it },
                                label = "Date"
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            InputTimeCard(
                                value = time,
                                onValueChange = { time = it },
                                label = "Time"
                            )
                        }
                    }

                    InputCard(
                        label = "Name",
                        value = name,
                        onValueChange = { name = it },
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
                        text = "Delete Transaction",
                        onClick = { showConfirm = true }
                    )

                    ConfirmDeleteDialog(
                        visible = showConfirm,
                        title = "Do you want to delete this transaction?",
                        message = "This action will remove the transaction and cannot be undone.",
                        onConfirm = {
                            showConfirm = false
                        },
                        onDismiss = { showConfirm = false }
                    )

                    SaveButton(onClick = onSave)
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}
