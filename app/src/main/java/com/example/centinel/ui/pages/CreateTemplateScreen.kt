package com.example.centinel.ui.pages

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
import com.example.centinel.data.TransactionType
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
import com.example.centinel.viewmodel.TemplateViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTemplateScreen(
    onBack: () -> Unit,
    viewModel: TemplateViewModel = hiltViewModel()
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    var showCategorySheet by rememberSaveable { mutableStateOf(false) }

    // Navigate back once saved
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
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Template", style = MaterialTheme.typography.headlineLarge) },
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
                    error = state.templateNameError,
                    placeholder = "My Template"
                )

                InputCard(
                    label = "Transaction Name",
                    value = state.transactionName,
                    onValueChange = viewModel::onTransactionNameChange,
                    error = state.transactionNameError,
                    placeholder = "My Transaction"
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
                        onCategorySelected = { id ->
                            viewModel.onCategorySelected(id)
                            showCategorySheet = false
                        },
                        onTransferSelected = {
                            viewModel.onTransferSelected()
                            showCategorySheet = false
                        }
                    )
                }

                if (state.transactionType == TransactionType.TRANSFER) {

                    if (state.wallets.isEmpty()) {

                        EmptyDropdownCard(
                            label = "From Wallet",
                            placeholder = "Select source wallet",
                            message = "Please create a wallet first before adding a transaction.",
                            error = state.walletError
                        ) { message ->
                            infoDialogTitle = "No wallets found"
                            infoDialogMessage = message
                            showInfoDialog = true
                        }

                    } else {

                        InputDropdownCard(
                            label = "From Wallet",
                            selectedId = state.walletId,
                            options = state.wallets.map {
                                DropdownOption(it.id, it.name)
                            },
                            onSelectedChange = viewModel::onWalletChange,
                            error = state.walletError,
                            placeholder = "Select source wallet"
                        )
                    }

                    if (state.wallets.size < 2)  {

                        val dialogTitle =
                            if (state.wallets.isEmpty())
                                "No wallets found"
                            else
                                "Not enough wallets"

                        val message =
                            if (state.wallets.isEmpty())
                                "Please create a wallet first before adding a transaction."
                            else
                                "Transfers require two wallets. Please create another wallet to transfer funds."

                        EmptyDropdownCard(
                            label = "To Wallet",
                            placeholder = "Select destination wallet",
                            message = message,
                            error = state.targetWalletError
                        ) {
                            infoDialogTitle = dialogTitle
                            infoDialogMessage = message
                            showInfoDialog = true
                        }

                    } else {

                        InputDropdownCard(
                            label = "To Wallet",
                            selectedId = state.targetWalletId,
                            options = state.wallets.map {
                                DropdownOption(it.id, it.name)
                            },
                            onSelectedChange = viewModel::onTargetWalletChange,
                            error = state.targetWalletError,
                            placeholder = "Select destination wallet"
                        )
                    }

                    InputNumberCard(
                        label = "Amount",
                        value = state.amountInput,
                        onValueChange = viewModel::onAmountChange,
                        error = state.amountError,
                        placeholder = "₱0.00"
                    )

                    TopBoxLabel(label = "Optional")

                    InputNumberCard(
                        label = "Transfer Fee",
                        value = state.transferFeeInput,
                        onValueChange = viewModel::onTransferFeeChange,
                        error = state.transferFeeError,
                        placeholder = "₱0.00"
                    )

                    InputCard(
                        label = "Note",
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        placeholder = "Write additional note"
                    )

                } else {

                    if (state.wallets.isEmpty()) {

                        EmptyDropdownCard(
                            label = "Wallet",
                            placeholder = "Select a wallet",
                            message = "Please create a wallet first before adding a transaction.",
                            error = state.walletError
                        ) { message ->
                            infoDialogTitle = "No wallets found"
                            infoDialogMessage = message
                            showInfoDialog = true
                        }

                    } else {

                        InputDropdownCard(
                            label = "Wallet",
                            selectedId = state.walletId,
                            options = state.wallets.map {
                                DropdownOption(it.id, it.name)
                            },
                            onSelectedChange = viewModel::onWalletChange,
                            error = state.walletError,
                            placeholder = "Select a wallet"
                        )
                    }

                    InputNumberCard(
                        label = "Amount",
                        value = state.amountInput,
                        onValueChange = viewModel::onAmountChange,
                        error = state.amountError,
                        placeholder = "₱0.00"
                    )

                    TopBoxLabel(label = "Optional")

                    InputCard(
                        label = "Note",
                        value = state.note,
                        onValueChange = viewModel::onNoteChange,
                        placeholder = "Write additional note"
                    )

                }
                SaveButton(
                    onClick = viewModel::saveTemplate,
                    enabled = !state.isSaving
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}