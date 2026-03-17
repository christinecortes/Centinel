package com.example.centinel.ui.pages

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.centinel.data.TransactionType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.centinel.ui.model.CategorySelectUi
import com.example.centinel.ui.model.DropdownOption
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.TransactionViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTransactionScreen(
    onBack: () -> Unit,
    viewModel: TransactionViewModel = hiltViewModel()
) {

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val state by viewModel.state.collectAsStateWithLifecycle()

    var showCategorySheet by rememberSaveable { mutableStateOf(false) }

    // Navigation effect after save
    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            viewModel.clearFlags()
            onBack()
        }
    }

    // Load dropdown data
    LaunchedEffect(Unit) {
        viewModel.observeWallets()
        viewModel.observeCategories()
        viewModel.observeTemplates()
    }

    var selectedTemplateId by rememberSaveable { mutableStateOf<Long?>(null) }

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
                title = { Text("Create Transaction", style = MaterialTheme.typography.headlineLarge) },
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
    ) { inner ->
        Surface(
            modifier = Modifier
                .padding(inner)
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

                TopBoxLabel(label = "Apply template")

                if (state.templates.isEmpty()) {

                    EmptyDropdownCard(
                        label = "Template",
                        placeholder = "Choose a template",
                        message = "Create a template first to quickly fill in transaction details with one tap."
                    ) { message ->
                        infoDialogTitle = "No templates found"
                        infoDialogMessage = message
                        showInfoDialog = true
                    }

                } else {

                    InputDropdownCard(
                        label = "Template",
                        selectedId = selectedTemplateId,
                        options = state.templates.map {
                            DropdownOption(it.templateId, it.templateName)
                        },
                        onSelectedChange = { id ->
                            selectedTemplateId = id
                            viewModel.applyTemplate(id)
                        },
                        placeholder = "Choose a template"
                    )
                }

                TopBoxLabel(label = "Details")

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(Modifier.weight(1f)) {
                        InputDateCard(
                            label = "Date",
                            value = state.date,
                            onValueChange = viewModel::onDateChange,
                            placeholder = "Select a date"
                        )
                    }
                    Box(Modifier.weight(1f)) {
                        InputTimeCard(
                            label = "Time",
                            value = state.time,
                            onValueChange = viewModel::onTimeChange,
                            placeholder = "Select a time",
                            is24Hour = false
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
                            placeholder = "Select source wallet",
                            error = state.walletError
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
                            placeholder = "Select destination wallet",
                            error = state.targetWalletError
                        )
                    }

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
                            placeholder = "Select a wallet",
                            error = state.walletError
                        )
                    }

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

                SaveButton(
                    onClick = viewModel::saveTransaction,
                    enabled = !state.isSaving
                )
                Spacer(Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun CategoryInputCard(
    name: String,
    placeholder: String = "Select category",
    error: String? = null,
    onClick: () -> Unit
) {
    val isPlaceholder = name == placeholder

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        OutlinedCard(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, Color.DarkGray),
            modifier = Modifier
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
                    text = "Category",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold,
                        color = if (isPlaceholder)
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }

        InputErrorText(error = error)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerBottomSheet(
    categories: List<CategorySelectUi>,
    expenseOnly: Boolean = false,
    onDismiss: () -> Unit,
    onCategorySelected: (Long) -> Unit,
    onTransferSelected: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(600.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CategoryPickerContent(
                categories = categories,
                expenseOnly = expenseOnly,
                onTransferSelected = {
                    onTransferSelected()
                    onDismiss()
                },
                onCategorySelected = { categoryId ->
                    onCategorySelected(categoryId)
                    onDismiss()
                }
            )
        }
    }
}

@Composable
fun TransferType(
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .35f)
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier
            .height(34.dp)
            .clickable { onClick() },
        shape = shape,
        color = bg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outline.copy(alpha = .25f)
        )
    ) {
        SegButton(
            text = "Transfer",
            selected = selected,
            onClick = onClick,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerContent(
    categories: List<CategorySelectUi>,
    expenseOnly: Boolean = false,
    onCategorySelected: (Long) -> Unit,
    onTransferSelected: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isExpense by remember { mutableStateOf(true) }
    var isTransfer by remember { mutableStateOf(false) }

    LaunchedEffect(expenseOnly) {
        if (expenseOnly) {
            isExpense = true
            isTransfer = false
        }
    }

    val filteredCategories = remember(categories, isExpense) {
        categories.filter {
            it.transactionType == if (isExpense)
                TransactionType.EXPENSE
            else
                TransactionType.INCOME
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            SectionTitle("Select a category")
            Spacer(Modifier.height(4.dp))
        }

        item {
            if (!expenseOnly) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CategoryType(
                        isExpense = isExpense,
                        onSelectExpense = {
                            isExpense = true
                            isTransfer = false
                        },
                        onSelectIncome = {
                            isExpense = false
                            isTransfer = false
                        },
                        modifier = Modifier.weight(1f)
                    )

                    Spacer(Modifier.width(8.dp))

                    TransferType(
                        selected = isTransfer,
                        onClick = {
                            isTransfer = true
                            onTransferSelected()
                        },
                        modifier = Modifier.width(96.dp)
                    )
                }
            }
        }

        items(
            items = filteredCategories,
            key = { it.id }
        ) { category ->
            CategoryCard(
                icon = category.icon,
                name = category.name
            ) {
                isTransfer = false
                onCategorySelected(category.id)
            }
        }

        item {
            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
fun TopBoxLabel(
    label: String
){
    Text(
        text = label,
        style = MaterialTheme.typography.labelLarge.copy(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.SemiBold,
            fontSize = 18.sp
        )
    )
}

@Composable
fun SaveButton(
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(42.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Blue,
            contentColor = Color.White
        )
    ) {
        Text(
            "Save",
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.SemiBold
            )
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputTimeCard(
    label: String = "Time",
    value: LocalTime?,
    onValueChange: (LocalTime) -> Unit,
    placeholder: String = "Select a time",
    is24Hour: Boolean = false,
) {
    var show by remember { mutableStateOf(false) }
    val tp = rememberTimePickerState(
        is24Hour = is24Hour,
        initialHour = value?.hour ?: 9,
        initialMinute = value?.minute ?: 0
    )

    LaunchedEffect(value) {
        value?.let {
            tp.hour = it.hour
            tp.minute = it.minute
        }
    }

    if (show) {

        val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

        AlertDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val picked = LocalTime.of(tp.hour, tp.minute)
                        onValueChange(picked)
                        show = false
                    }
                ) { Text("OK") }
            },
            dismissButton = {
                TextButton(onClick = { show = false }) {
                    Text("Cancel")
                }
            },
            title = {
                Text(
                    text = "Pick a time",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    )
                )
            },
            text = {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {

                    if (isLandscape) {
                        // horizontal mode
                        TimeInput(
                            state = tp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        // vertical mode
                        TimePicker(
                            state = tp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        )
    }

    val text = value?.let {
        if (is24Hour) it.format(DateTimeFormatter.ofPattern("HH:mm"))
        else it.format(DateTimeFormatter.ofPattern("h:mm a"))
    } ?: ""

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable { show = true },
        border = BorderStroke(1.dp, Color.DarkGray),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = text.ifEmpty { placeholder },
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
                color = if (text.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InputDateCard(
    label: String = "Date",
    value: LocalDate?,
    onValueChange: (LocalDate) -> Unit,
    placeholder: String = "Select a date",
) {
    var show by remember { mutableStateOf(false) }

    val state = rememberDatePickerState()

    LaunchedEffect(value) {
        value?.let {
            state.selectedDateMillis = it
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .toEpochMilli()
        }
    }

    if (show) {
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        state.selectedDateMillis?.let { millis ->
                            val date = Instant.ofEpochMilli(millis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onValueChange(date)
                        }
                    }
                    show = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } }
        ) {
            DatePicker(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    }

    val text = value?.format(DateTimeFormatter.ofPattern("MMM d, yyyy")) ?: ""

    OutlinedCard(
        modifier = Modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable { show = true },
        border = BorderStroke(1.dp, Color.DarkGray),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Text(
                text = text.ifEmpty { placeholder },
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold
                ),
                color = if (text.isEmpty())
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                else
                    MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun InputCard(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String? = null
) {
    val isError = error != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OutlinedCard(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.DarkGray),
            modifier = Modifier.fillMaxWidth().height(70.dp)
        ) {
            Column(
                modifier = Modifier.padding(18.dp, 12.dp).fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                )
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    ),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.fillMaxWidth(),
                    decorationBox = { inner ->
                        if (value.isEmpty()) {
                            Text(
                                placeholder,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                )
                            )
                        }
                        inner()
                    }
                )
            }
        }
        InputErrorText(error = error)
    }
}

@Composable
fun InputErrorText(
    error: String?,
    modifier: Modifier = Modifier
) {
    if (error.isNullOrBlank()) return

    Text(
        text = error,
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = PlusJakartaSans
        ),
        modifier = modifier.padding(start = 8.dp)
    )
}

@Composable
fun InputDropdownCard(
    label: String,
    selected: String?,
    onSelectedChange: (String) -> Unit,
    options: List<String>,
    placeholder: String,
    error: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(modifier) {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .clickable { expanded = true },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, Color.DarkGray)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )

                        Text(
                            text = selected ?: placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold
                            ),
                            color = if (selected == null)
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                            else
                                MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(if (expanded) 180f else 0f)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(14.dp)
            ) {
                options.forEach { option ->
                    val isSelected = option == selected

                    DropdownMenuItem(
                        text = {
                            Text(
                                option,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                )
                            )
                        },
                        onClick = {
                            onSelectedChange(option)
                            expanded = false
                        },
                        trailingIcon = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
            }
        }
        // Reusable error text
        InputErrorText(error = error)
    }

}

// ID based input dropdown card (overloaded for now)
@Composable
fun InputDropdownCard(
    label: String,
    selectedId: Long?,
    options: List<DropdownOption>,
    onSelectedChange: (Long) -> Unit,
    placeholder: String,
    error: String? = null,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    val selectedLabel = options.firstOrNull { it.id == selectedId }?.label

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box {
            OutlinedCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .clickable { expanded = true },
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(1.dp, Color.DarkGray)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )

                        Text(
                            text = selectedLabel ?: placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.Bold
                            ),
                            color =
                                if (selectedLabel == null)
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                else
                                    MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.ExpandMore,
                        contentDescription = "Expand",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.rotate(if (expanded) 180f else 0f)
                    )
                }
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                shape = RoundedCornerShape(14.dp)
            ) {
                options.forEach { option ->
                    val isSelected = option.id == selectedId

                    DropdownMenuItem(
                        text = {
                            Text(
                                option.label,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = PlusJakartaSans,
                                    fontWeight =
                                        if (isSelected) FontWeight.SemiBold
                                        else FontWeight.Normal
                                )
                            )
                        },
                        onClick = {
                            onSelectedChange(option.id)
                            expanded = false
                        },
                        trailingIcon = {
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Outlined.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    )
                }
            }
        }
        InputErrorText(error = error)
    }
}

@Composable
fun InputNumberCard(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    error: String? = null,
    onScanClick: () -> Unit = {}
) {
    val isError = error != null

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OutlinedCard(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.DarkGray),
            modifier = Modifier.fillMaxWidth().height(70.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(18.dp, 12.dp, 6.dp, 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                    )
                    BasicTextField(
                        value = value,
                        onValueChange = { new ->
                            val filtered = new.filter { it.isDigit() || it == '.' }
                            if (filtered.count { it == '.' } <= 1) onValueChange(filtered)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        ),
                        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { inner ->
                            if (value.isEmpty()) {
                                Text(
                                    placeholder,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                    )
                                )
                            }
                            inner()
                        }
                    )
                }
                // Camera scanner (pending feature)
//                IconButton(onClick = onScanClick) {
//                    Icon(imageVector = Icons.Outlined.CenterFocusWeak, contentDescription = "Scan", tint = MaterialTheme.colorScheme.onSurface)
//                }
            }
        }
        // Reusable error text
        InputErrorText(error = error)
    }
}

@Composable
fun SafeBackButton(
    modifier: Modifier = Modifier,
    onBack: () -> Unit,
    disabled: Boolean = false
) {
    var navigating by remember { mutableStateOf(false) }

    val blockClick = navigating || disabled

    IconButton(
        onClick = {
            if (!blockClick) {
                navigating = true
                onBack()
            }
        },
        enabled = true,
        modifier = modifier
    ) {
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Back"
        )
    }
}

@Composable
fun InfoDialog(
    visible: Boolean,
    title: String,
    message: String,
    buttonText: String = "Okay",
    onDismiss: () -> Unit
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

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                ) {
                    Text(
                        buttonText,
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

@Composable
fun EmptyDropdownCard(
    label: String,
    placeholder: String,
    message: String,
    error: String? = null,
    onShowDialog: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        OutlinedCard(
            modifier = Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clickable { onShowDialog(message) },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, Color.DarkGray),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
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

                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                )
            }
        }
        InputErrorText(error = error)
    }
}