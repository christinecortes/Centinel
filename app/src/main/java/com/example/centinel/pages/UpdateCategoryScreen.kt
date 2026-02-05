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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.centinel.model.Category
import com.example.centinel.viewmodel.UpdateCategoryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateCategoryScreen(
    viewModel: UpdateCategoryViewModel,
    onBack: () -> Unit,
    onSave: (Category) -> Unit
) {
    var isExpense by rememberSaveable { mutableStateOf(false) }
    var name by rememberSaveable { mutableStateOf("Sales") }
    var iconChoice by rememberSaveable { mutableStateOf("$") }


    val chromeColor = MaterialTheme.colorScheme.surfaceContainer
    val errors = viewModel.validationResult
    val showErrors = viewModel.hasSubmitted

    var showConfirm by remember { mutableStateOf(false) }

    var selectedIconId by rememberSaveable { mutableStateOf<String?>(null) }
    var showIconPicker by remember { mutableStateOf(false) }


    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Category", style = MaterialTheme.typography.headlineLarge) },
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

                    CategoryType(
                        isExpense = viewModel.isExpense,
                        onSelectExpense = { viewModel.isExpense = true },
                        onSelectIncome = { viewModel.isExpense = false },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Box(Modifier.weight(1f)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                InputCard(
                                    label = "Name",
                                    value = viewModel.name,
                                    onValueChange = { viewModel.name = it },
                                    placeholder = "My Category",
                                )
                                if (showErrors && errors.nameError != null) {
                                    Text(
                                        text = errors.nameError,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                                    )
                                }
                            }
                        }

                        InputIconCard(
                            label = "Icon",
                            selectedIcon = categoryIcons
                                .find { it.id == viewModel.selectedIconId }
                                ?.icon,
                            onClick = { showIconPicker = true },
                            modifier = Modifier.size(70.dp)
                        )

                        if (showIconPicker) {
                            IconPickerDialog(
                                selectedIconId = selectedIconId,
                                onDismiss = { showIconPicker = false },
                                onIconSelected = {
                                    viewModel.selectedIconId = it.id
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
                        message = "This action cannot be undone. Transactions linked to this category will not be affected.",
                        onConfirm = {
                            showConfirm = false
                            onBack()
                            // TODO: perform delete
                        },
                        onDismiss = { showConfirm = false }
                    )

                    SaveButton(
                        onClick = {
                            viewModel.onSaveClicked(onSave)
                        }
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}