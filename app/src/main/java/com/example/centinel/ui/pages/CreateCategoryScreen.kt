package com.example.centinel.ui.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.centinel.ui.model.CategoryIcon
import com.example.centinel.data.TransactionType
import com.example.centinel.ui.model.categoryIcons
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.util.CategoryIconMapper
import com.example.centinel.viewmodel.CategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCategoryScreen(
    initialType: TransactionType,
    onBack: () -> Unit,
    viewModel: CategoryViewModel = hiltViewModel()
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    val state by viewModel.state.collectAsStateWithLifecycle()

    var showIconPicker by remember { mutableStateOf(false) }

    LaunchedEffect(initialType) {
        viewModel.onTransactionTypeChange(initialType)
    }

    // Navigate back after save
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            viewModel.clearFlags()
            onBack()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Category", style = MaterialTheme.typography.headlineLarge) },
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
                            modifier = Modifier.size(70.dp),
                            isError = state.iconError != null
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
                    SaveButton(
                        onClick = viewModel::saveCategory,
                        enabled = !state.isSaving
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun InputIconCard(
    label: String,
    selectedIcon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val borderColor = if (isError)
        MaterialTheme.colorScheme.error
    else
        Color.DarkGray

    val isPlaceholder = selectedIcon == Icons.Outlined.Category

    OutlinedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp, 12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = selectedIcon,
                    contentDescription = null,
                    tint = if (isPlaceholder)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun IconPickerDialog(
    selectedIconId: String?,
    onDismiss: () -> Unit,
    onIconSelected: (CategoryIcon) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Choose an icon",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categoryIcons) { item ->
                        val selected = item.id == selectedIconId

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { onIconSelected(item) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (selected)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}