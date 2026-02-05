package com.example.centinel.pages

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
import androidx.compose.material.icons.outlined.CenterFocusWeak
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
import com.example.centinel.model.TransactionType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.centinel.model.Transaction
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.CreateTransactionViewModel
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTransactionScreen(
    viewModel: CreateTransactionViewModel,
    onBack: () -> Unit,
    onSave: (Transaction) -> Unit
) {

    var template by rememberSaveable { mutableStateOf<String?>(null) }
    var date by rememberSaveable { mutableStateOf(LocalDate.now()) }
    var time by rememberSaveable { mutableStateOf(LocalTime.now()) }
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var wallet by rememberSaveable { mutableStateOf<String?>(null) }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    val showErrors = viewModel.hasSubmitted
    val errors = viewModel.validationResult
    var showCategorySheet by remember { mutableStateOf(false) }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    //if transfer is the transactiontype
    var transactionType by rememberSaveable { mutableStateOf(TransactionType.EXPENSE) }
    var fromWallet by rememberSaveable { mutableStateOf<String?>(null) }
    var toWallet by rememberSaveable { mutableStateOf<String?>(null) }
    var transferFee by rememberSaveable { mutableStateOf("") }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Transaction", style = MaterialTheme.typography.headlineLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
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

                InputDropdownCard(
                    label = "Template",
                    selected = viewModel.template,
                    onSelectedChange = { viewModel.template = it },
                    options = listOf("Biweekly Salary", "Taho", "Spotify"),
                    placeholder = "Choose a template"
                )

                TopBoxLabel(label = "Details")

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) {
                        InputDateCard(
                            label = "Date",
                            value = viewModel.date,
                            onValueChange = { viewModel.date = it },
                            placeholder = "Select a date"
                        )
                    }
                    Box(Modifier.weight(1f)) {
                        InputTimeCard(
                            label = "Time",
                            value = viewModel.time,
                            onValueChange = { viewModel.time = it },
                            placeholder = "Select a time",
                            is24Hour = false
                        )
                    }
                }

                Column(modifier = Modifier.fillMaxWidth()) {
                    InputCard(
                        label = "Name",
                        value = viewModel.name,
                        onValueChange = { viewModel.name = it },
                        placeholder = "My Transaction"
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

                var showCategorySheet by remember { mutableStateOf(false) }

                Column(modifier = Modifier.fillMaxWidth()) {
                    CategoryInputCard(
                        name = viewModel.category ?: "Select category",
                        onClick = { showCategorySheet = true }
                    )
                    if (showErrors && errors.categoryError != null) {
                        Text(
                            text = errors.categoryError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                        )
                    }
                }

                if (showCategorySheet) {
                    CategoryPickerBottomSheet(
                        expenseOnly = false,
                        onDismiss = { showCategorySheet = false },
                        onCategorySelected = {
                            viewModel.onCategorySelected(it)
                            showCategorySheet = false
                        }
                    )
                }

                if (viewModel.transactionType == TransactionType.TRANSFER) {

                    Column(modifier = Modifier.fillMaxWidth()) {
                        InputDropdownCard(
                            label = "From Wallet",
                            selected = viewModel.fromWallet,
                            onSelectedChange = { viewModel.fromWallet = it },
                            options = listOf("GCash", "Payroll", "Cash", "Business"),
                            placeholder = "Select source wallet"
                        )
                        if (showErrors && errors.walletError != null) {
                            Text(
                                text = errors.walletError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        InputDropdownCard(
                            label = "To Wallet",
                            selected = viewModel.toWallet,
                            onSelectedChange = { viewModel.toWallet = it },
                            options = listOf("GCash", "Payroll", "Cash", "Business"),
                            placeholder = "Select destination wallet"
                        )
                        if (showErrors && errors.walletError != null) {
                            Text(
                                text = errors.walletError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        InputNumberCard(
                            label = "Amount",
                            value = viewModel.amount,
                            onValueChange = { viewModel.amount = it },
                            placeholder = "₱0.00"
                        )
                        if (showErrors && errors.amountError != null) {
                            Text(
                                text = errors.amountError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            )
                        }
                    }

                    TopBoxLabel(label = "Optional")

                    Column(modifier = Modifier.fillMaxWidth()) {
                        InputNumberCard(
                            label = "Transfer Fee",
                            value = viewModel.transferFee,
                            onValueChange = { viewModel.transferFee = it },
                            placeholder = "₱0.00"
                        )
                        if (showErrors && errors.transferFeeError != null) {
                            Text(
                                text = errors.transferFeeError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            )
                        }
                    }

                    InputCard(
                        label = "Note",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Write additional note"
                    )

                } else {

                    Column(modifier = Modifier.fillMaxWidth()) {
                        InputDropdownCard(
                            label = "Wallet",
                            selected = viewModel.wallet,
                            onSelectedChange = { viewModel.wallet = it },
                            options = listOf("GCash", "Payroll", "Cash", "Business"),
                            placeholder = "Select a wallet"
                        )
                        if (showErrors && errors.walletError != null) {
                            Text(
                                text = errors.walletError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.fillMaxWidth()) {
                        InputNumberCard(
                            label = "Amount",
                            value = viewModel.amount,
                            onValueChange = { viewModel.amount = it },
                            placeholder = "₱0.00"
                        )
                        if (showErrors && errors.amountError != null) {
                            Text(
                                text = errors.amountError,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                            )
                        }
                    }

                    TopBoxLabel(label = "Optional")

                    InputCard(
                        label = "Note",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Write additional note"
                    )

                }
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

@Composable
fun CategoryInputCard(
    name: String,
    placeholder: String = "Select category",
    onClick: () -> Unit
) {
    val isPlaceholder = name == placeholder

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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPickerBottomSheet(
    expenseOnly: Boolean = false,
    onDismiss: () -> Unit,
    onCategorySelected: (String) -> Unit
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
                expenseOnly = expenseOnly,
                onCategorySelected = {
                    onCategorySelected(it)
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
    modifier: Modifier = Modifier,
    expenseOnly: Boolean = false,
    onCategorySelected: (String) -> Unit
) {
    var isExpense by remember { mutableStateOf(true) }
    var isTransfer by remember { mutableStateOf(false) }

    LaunchedEffect(expenseOnly) {
        if (expenseOnly) {
            isExpense = true
            isTransfer = false
        }
    }

    val categories = remember {
        listOf(
            CategoryUi(1, Icons.Outlined.LocalMall, "Clothes", true),
            CategoryUi(2, Icons.Outlined.Restaurant, "Food", true),
            CategoryUi(3, Icons.Outlined.Category, "Groceries", true),
            CategoryUi(4, Icons.Outlined.Home, "Rent", true),
            CategoryUi(5, Icons.Outlined.Flight, "Travel", true),
            CategoryUi(6, Icons.Outlined.LocalOffer, "Wants", true),
            CategoryUi(7, Icons.Outlined.Category, "Salary", false),
            CategoryUi(8, Icons.Outlined.DirectionsCar, "Side Hustle", false),
            CategoryUi(9, Icons.Outlined.LocalCafe, "Coffee", true),
            CategoryUi(10, Icons.Outlined.DirectionsBus, "Transportation", true),
            CategoryUi(11, Icons.Outlined.FitnessCenter, "Health & Fitness", true),
            CategoryUi(12, Icons.Outlined.MedicalServices, "Medical", true),
            CategoryUi(13, Icons.Outlined.School, "Education", true),
            CategoryUi(14, Icons.Outlined.Subscriptions, "Subscriptions", true),
            CategoryUi(15, Icons.Outlined.PhoneAndroid, "Mobile Load", true),
            CategoryUi(16, Icons.Outlined.AttachMoney, "Allowance", false),
            CategoryUi(17, Icons.Outlined.WorkOutline, "Freelance", false),
            CategoryUi(18, Icons.Outlined.TrendingUp, "Investments", false)
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        item {
            SectionTitle("Select a category")
            Spacer(Modifier.height(1.dp))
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
                            onCategorySelected("Transfer")
                        },
                        modifier = Modifier.width(96.dp)
                    )
                }
            }
        }

        items(
            items = categories.filter { it.isExpense == isExpense },
            key = { it.id }
        ) { category ->
            CategoryCard(
                icon = category.icon,
                name = category.name
            ) {
                onCategorySelected(category.name)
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

    if (show) {
        AlertDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    val picked = LocalTime.of(tp.hour, tp.minute)
                    onValueChange(picked)
                    show = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } },
            title = { Text("Pick a time") },
            text  = { TimePicker(state = tp) }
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
    val state = rememberDatePickerState(
        initialSelectedDateMillis = value?.atStartOfDay(ZoneId.systemDefault())
            ?.toInstant()?.toEpochMilli()
    )

    if (show) {
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { millis ->
                        val date = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.systemDefault()).toLocalDate()
                        onValueChange(date)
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
    placeholder: String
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
}

@Composable
fun InputDropdownCard(
    label: String,
    selected: String?,
    onSelectedChange: (String) -> Unit,
    options: List<String>,
    placeholder: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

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
}

@Composable
fun InputNumberCard(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    onScanClick: () -> Unit = {}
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
            IconButton(onClick = onScanClick) {
                Icon(imageVector = Icons.Outlined.CenterFocusWeak, contentDescription = "Scan", tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    }
}