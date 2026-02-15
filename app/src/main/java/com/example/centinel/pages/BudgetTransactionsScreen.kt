package com.example.centinel.pages

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.model.view.TransactionDetailsView
import com.example.centinel.util.Formatter
import com.example.centinel.viewmodel.BudgetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetTransactionsScreen(
    budgetId: Long,
    onBack: () -> Unit,
    onUpdateBudget: () -> Unit,
    onOpenTransaction: (Long) -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsState()
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    var transactionToDelete by remember { mutableStateOf<TransactionDetailsView?>(null) }

    LaunchedEffect(budgetId) {
        viewModel.loadBudget(budgetId)
        viewModel.loadTransactionsForBudget(budgetId)
    }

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
                        SectionTitle("${state.selectedBudget?.name} History")
                    }

                    items(
                        items = state.transactions,
                        key = { it.transactionId }
                    ) { tx ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                transactionToDelete = tx
                            }
                        ) {
                            TransactionHistoryCard(
                                accent = Formatter.accent(tx.transactionType),
                                date = Formatter.fullDate(tx.dateTime),
                                title = tx.transactionName,
                                amount = tx.amount,
                                type = tx.transactionType,
                                onClick = {
                                    onOpenTransaction(tx.transactionId)
                                }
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
                            viewModel.deleteTransaction(tx.transactionId)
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