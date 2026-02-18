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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.model.DropdownOption
import com.example.centinel.viewmodel.TemplateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTemplateScreen(
    templateId: Long,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: TemplateViewModel = hiltViewModel()
) {

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    val state by viewModel.state.collectAsState()

    var showConfirmDelete by rememberSaveable { mutableStateOf(false) }
    var showCategorySheet by rememberSaveable { mutableStateOf(false) }

    // Load template once
    LaunchedEffect(templateId) {
        viewModel.loadTemplate(templateId)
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

    // Observe wallets & categories like Transaction screen
    LaunchedEffect(templateId) {
        viewModel.observeWallets()
        viewModel.observeCategories()
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Template", style = MaterialTheme.typography.headlineLarge) },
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

                InputCard(
                    label = "Template Name",
                    value = state.templateName,
                    onValueChange = viewModel::onTemplateNameChange,
                    placeholder = "My Template",
                    error = state.templateNameError
                )

                InputCard(
                    label = "Transaction Name",
                    value = state.transactionName,
                    onValueChange = viewModel::onTransactionNameChange,
                    placeholder = "My Transaction",
                    error = state.transactionNameError
                )

                // Category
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
                    text = "Delete Template",
                    onClick = { showConfirmDelete = true }
                )

                ConfirmDeleteDialog(
                    visible = showConfirmDelete,
                    title = "Do you want to delete this template?",
                    message = "This action cannot be undone. Deleting this template will not affect past transactions.",
                    onConfirm = {
                        showConfirmDelete  = false
                        viewModel.deleteTemplate(templateId)
                    },
                    onDismiss = { showConfirmDelete = false }
                )

                SaveButton(
                    onClick = {
                        viewModel.updateTemplate(templateId)
                    },
                    enabled = !state.isSaving
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}