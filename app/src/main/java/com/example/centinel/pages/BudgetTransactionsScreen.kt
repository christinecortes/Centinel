package com.example.centinel.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.centinel.model.TransactionType
import com.example.centinel.ui.theme.RedExpense

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetTransactionsScreen(
    onBack: () -> Unit,
    budgetName: String = "Monthly Groceries",
    onUpdateBudget: () -> Unit,
    onOpenTransaction: () -> Unit = {}
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val transactions = remember {
        mutableStateListOf(
            TransactionUi(1, RedExpense, "17 September 2025", "Coffee", 105f, TransactionType.EXPENSE),
            TransactionUi(2, RedExpense, "16 September 2025", "Stuff’d", 275f, TransactionType.EXPENSE),
            TransactionUi(4, RedExpense, "15 September 2025", "Groceries", 1240f, TransactionType.EXPENSE),
            TransactionUi(5, RedExpense, "14 September 2025", "Grab Ride", 320f, TransactionType.EXPENSE),
            TransactionUi(6, RedExpense, "13 September 2025", "Lunch", 180f, TransactionType.EXPENSE),
            TransactionUi(7, RedExpense, "12 September 2025", "Netflix Subscription", 499f, TransactionType.EXPENSE),
            TransactionUi(8, RedExpense, "11 September 2025", "Milk Tea", 165f, TransactionType.EXPENSE),
        )
    }

    var transactionToDelete by remember { mutableStateOf<TransactionUi?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Budget Transactions", style = MaterialTheme.typography.headlineLarge) },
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
            // Rounded sheet
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {

                    item {
                        Spacer(Modifier.height(16.dp))
                        SectionTitle("$budgetName History")
                    }

                    items(
                        items = transactions,
                        key = { it.id }
                    ) { tx ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                transactionToDelete = tx
                            }
                        ) {
                            TransactionHistoryCard(
                                accent = tx.accent,
                                date = tx.labelTop,
                                title = tx.title,
                                amount = tx.amount,
                                type = tx.type,
                                onClick = onOpenTransaction
                            )
                        }
                    }

                    item {
                        UpdateCTAButton(
                            text = "Update Budget",
                            onClick = onUpdateBudget
                        )
                        Spacer(Modifier.height(64.dp))
                    }
                }

                transactionToDelete?.let { tx ->
                    SimpleConfirmDeleteDialog(
                        title = "Do you want to delete this transaction?",
                        message = "This action will remove the transaction and cannot be undone.",
                        onConfirm = {
                            transactions.remove(tx)
                            transactionToDelete = null
                        },
                        onDismiss = {
                            transactionToDelete = null
                        }
                    )
                }
            }
        }
    }
}