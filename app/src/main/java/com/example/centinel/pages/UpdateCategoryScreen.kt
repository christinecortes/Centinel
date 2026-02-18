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
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.model.TransactionType
import com.example.centinel.util.CategoryIconMapper
import com.example.centinel.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateCategoryScreen(
    categoryId: Long,
    onBack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel()
) {

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    val state by viewModel.state.collectAsState()

    var showConfirm by remember { mutableStateOf(false) }
    var showIconPicker by remember { mutableStateOf(false) }

    // Load category once
    LaunchedEffect(categoryId) {
        viewModel.loadCategory(categoryId)
    }

    // Handle Save / Delete navigation
    LaunchedEffect(state.isSaved, state.isDeleted) {
        if (state.isSaved || state.isDeleted) {
            viewModel.clearFlags()
            onBack()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Category", style = MaterialTheme.typography.headlineLarge) },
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

                    // Transaction Type
                    CategoryType(
                        isExpense = state.transactionType == TransactionType.EXPENSE,
                        onSelectExpense = {
                            viewModel.onTransactionTypeChange(TransactionType.EXPENSE)
                        },
                        onSelectIncome = {
                            viewModel.onTransactionTypeChange(TransactionType.INCOME)
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Box(Modifier.weight(1f)) {
                            InputCard(
                                label = "Name",
                                value = state.name,
                                onValueChange = viewModel::onNameChange,
                                placeholder = "My Category",
                                error = state.nameError
                            )

                        }

                        InputIconCard(
                            label = "Icon",
                            selectedIcon = CategoryIconMapper
                                .fromKey(state.icon),
                            onClick = { showIconPicker = true },
                            modifier = Modifier.size(70.dp)
                        )

                        if (showIconPicker) {
                            IconPickerDialog(
                                selectedIconId = state.icon,
                                onDismiss = { showIconPicker = false },
                                onIconSelected = {
                                    viewModel.onIconChange(it.id)
                                    showIconPicker = false
                                }
                            )
                        }

                    }

                    DeleteCTAButton(
                        text = "Delete Category",
                        onClick = { showConfirm = true }
                    )

                    ConfirmDeleteDialog(
                        visible = showConfirm,
                        title = "Do you want to delete this category?",
                        message = viewModel.getDeleteMessage(state.transactionType),//"This action cannot be undone. Transactions linked to this category will not be affected.",
                        onConfirm = {
                            showConfirm = false
                            viewModel.deleteCategory(categoryId)
                        },
                        onDismiss = { showConfirm = false }
                    )

                    // Save Button
                    SaveButton(
                        onClick = {
                            viewModel.updateCategory(categoryId)
                        },
                        enabled = !state.isSaving
                    )

                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}