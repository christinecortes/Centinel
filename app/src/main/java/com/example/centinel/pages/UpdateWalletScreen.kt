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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.WalletViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateWalletScreen(
    walletId: Long,
    onBack: () -> Unit,
    onDeleted: () -> Unit,
    viewModel: WalletViewModel = hiltViewModel()
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }

    val state by viewModel.state.collectAsState()

    LaunchedEffect(walletId) {
        viewModel.loadWallet(walletId)
    }

    LaunchedEffect(state.isSaved, state.isDeleted) {
        when {
            state.isSaved -> {
                viewModel.clearSavedFlag()
                onBack()
            }
            state.isDeleted -> {
                viewModel.clearSavedFlag()
                onDeleted()
            }
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Wallet", style = MaterialTheme.typography.headlineLarge) },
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

                    InputCard(
                        label = "Name",
                        value = state.name,
                        onValueChange = viewModel::onNameChange,
                        placeholder = "My Wallet",
                        error = state.nameError
                    )

                    InputDropdownCard(
                        label = "Currency",
                        selected = state.currency,
                        onSelectedChange = viewModel::onCurrencyChange,
                        options = listOf("PHP"), // Philippine Peso is only the option for now
                        placeholder = "Select currency",
                        error = state.currencyError
                    )

                    DeleteCTAButton(
                        text = "Delete Wallet",
                        onClick = { showDeleteConfirm = true }
                    )

                    ConfirmDeleteDialog(
                        visible = showDeleteConfirm,
                        title = "Do you want to delete this wallet?",
                        message = "Transactions and templates associated with this wallet will also be removed. This action cannot be undone.",
                        onConfirm = {
                            showDeleteConfirm = false
                            viewModel.deleteWallet(walletId)
                        },
                        onDismiss = { showDeleteConfirm = false }
                    )

                    SaveButton(
                        onClick = {
                            viewModel.updateWallet(walletId)
                        },
                        enabled = !state.isSaving
                    )

                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun ConfirmDeleteDialog(
    visible: Boolean,
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "Confirm",
    cancelText: String = "Cancel",
    cancelContainer: Color = MaterialTheme.colorScheme.surfaceVariant,
    cancelContent: Color = MaterialTheme.colorScheme.onSurface,
    confirmContainer: Color = MaterialTheme.colorScheme.onSurface,
    confirmContent: Color = MaterialTheme.colorScheme.surface
) {
    if (!visible) return

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 2.dp,
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .widthIn(min = 280.dp, max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = PlusJakartaSans
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = cancelContainer,
                            contentColor = cancelContent
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            cancelText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = confirmContainer,
                            contentColor = confirmContent
                        )
                    ) {
                        Text(
                            confirmText,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            }
        }
    }
}
