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
import com.example.centinel.viewmodel.TransactionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTransactionScreen(
    transactionId: Long,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: TransactionViewModel = hiltViewModel()
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val state by viewModel.state.collectAsState()
    var showConfirmDelete by rememberSaveable { mutableStateOf(false) }
    var showCategorySheet by rememberSaveable { mutableStateOf(false) }

    // Load transaction once
    LaunchedEffect(transactionId) {
        viewModel.loadTransaction(transactionId)
    }

    // Navigation effects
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

    LaunchedEffect(Unit) {
        viewModel.observeWallets()
        viewModel.observeCategories()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Transaction", style = MaterialTheme.typography.headlineLarge) },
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(Modifier.weight(1f)) {
                            InputDateCard(
                                value = state.date,
                                onValueChange = viewModel::onDateChange,
                                label = "Date"
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            InputTimeCard(
                                value = state.time,
                                onValueChange = viewModel::onTimeChange,
                                label = "Time"
                            )
                        }
                    }

                    InputCard(
                        label = "Name",
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        placeholder = "My Transaction",
                        error = state.nameError
                    )

                    val categoryLabel =
                        if (state.transactionType == TransactionType.TRANSFER) {
                            "Transfer"
                        } else {
                            state.categories
                                .firstOrNull { it.id == state.categoryId }
                                ?.name ?: "Select category"
                        }

                    CategoryInputCard(
                        name = categoryLabel,
                        error = state.categoryError,
                        onClick = { showCategorySheet = true }
                    )

                    if (showCategorySheet) {
                        CategoryPickerBottomSheet(
                            categories = state.categories,
                            expenseOnly = false,
                            onDismiss = { showCategorySheet = false },
                            onCategorySelected = { categoryId ->
                                viewModel.onCategorySelected(categoryId)
                                showCategorySheet = false
                            },
                            onTransferSelected = {
                                viewModel.onTransferSelected()
                                showCategorySheet = false
                            }
                        )
                    }

                    if (state.transactionType == TransactionType.TRANSFER) {

                        InputDropdownCard(
                            label = "From Wallet",
                            selectedId = state.walletId,
                            options = state.wallets.map {
                                DropdownOption(it.id, it.name)
                            },
                            onSelectedChange = viewModel::onWalletChange,
                            placeholder = "Select source wallet",
                            error = state.walletError
                        )

                        InputDropdownCard(
                            label = "To Wallet",
                            selectedId = state.targetWalletId,
                            options = state.wallets.map {
                                DropdownOption(it.id, it.name)
                            },
                            onSelectedChange = viewModel::onTargetWalletChange,
                            placeholder = "Select destination wallet",
                            error = state.targetWalletError
                        )


                        InputNumberCard(
                            label = "Amount",
                            value = state.amountInput,
                            onValueChange = viewModel::onAmountChange,
                            placeholder = "₱0.00",
                            error = state.amountError
                        )

                        TopBoxLabel(label = "Optional")

                        InputNumberCard(
                            label = "Transfer Fee",
                            value = state.transferFeeInput,
                            onValueChange = viewModel::onTransferFeeChange,
                            placeholder = "₱0.00",
                            error = state.transferFeeError
                        )

                        InputCard(
                            label = "Note",
                            value = state.note,
                            onValueChange = viewModel::onNoteChange,
                            placeholder = "Write additional note"
                        )

                    } else {

                        InputDropdownCard(
                            label = "Wallet",
                            selectedId = state.walletId,
                            options = state.wallets.map {
                                DropdownOption(it.id, it.name)
                            },
                            onSelectedChange = viewModel::onWalletChange,
                            placeholder = "Select a wallet",
                            error = state.walletError
                        )

                        InputNumberCard(
                            label = "Amount",
                            value = state.amountInput,
                            onValueChange = viewModel::onAmountChange,
                            placeholder = "₱0.00",
                            error = state.amountError
                        )

                        TopBoxLabel(label = "Optional")

                        InputCard(
                            label = "Note",
                            value = state.note,
                            onValueChange = viewModel::onNoteChange,
                            placeholder = "Write additional note"
                        )

                    }

                    DeleteCTAButton(
                        text = "Delete Transaction",
                        onClick = { showConfirmDelete = true }
                    )

                    ConfirmDeleteDialog(
                        visible = showConfirmDelete,
                        title = "Do you want to delete this transaction?",
                        message = "This action will remove the transaction and cannot be undone.",
                        onConfirm = {
                            showConfirmDelete = false
                            viewModel.deleteTransaction(transactionId)
                        },
                        onDismiss = { showConfirmDelete = false }
                    )

                    SaveButton(
                        onClick = {
                            viewModel.updateTransaction(transactionId)
                        },
                        enabled = !state.isSaving
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}