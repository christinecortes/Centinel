package com.example.centinel.ui.pages

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.NoteAdd
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.centinel.ui.theme.GreenIncome
import com.example.centinel.ui.theme.GreenIncomeAmount
import com.example.centinel.ui.theme.GreenToggle
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedDelete
import com.example.centinel.viewmodel.AuthEvent
import com.example.centinel.viewmodel.AuthViewModel
import com.example.centinel.viewmodel.SettingsViewModel
import com.example.centinel.viewmodel.UserViewModel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onSignOut: () -> Unit,
    onManageCategories: () -> Unit = {},
    onManageTemplates: () -> Unit = {},
    userViewModel: UserViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel(),
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val userState by userViewModel.state.collectAsStateWithLifecycle()
    val authState by authViewModel.state.collectAsStateWithLifecycle()

    val context = LocalContext.current
    var showSyncConfirm by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        authViewModel.event.collect { event ->
            when (event) {
                is AuthEvent.ShowToast -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                }
                is AuthEvent.ShowToastAndNavigate -> {
                    Toast.makeText(context, event.message, Toast.LENGTH_SHORT).show()
                    onSignOut()
                }
            }
        }
    }

    var defaultWallet by rememberSaveable { mutableStateOf("GCash") }
    var mainCurrency by rememberSaveable { mutableStateOf("PHP") }

    var showWalletSheet by remember { mutableStateOf(false) }
    var showCurrencySheet by remember { mutableStateOf(false) }


    //var nickname by rememberSaveable { mutableStateOf("John") }
    var showNickDialog by rememberSaveable { mutableStateOf(false) }
    var showDeleteAccountConfirm by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }

    // Export dialog state
    var showExport by remember { mutableStateOf(false) }
    var exportStart by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var exportEnd by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var exportFormat by rememberSaveable { mutableStateOf<String?>(null) }

    // Alarm dialog state
    var showAlarmDialog by remember { mutableStateOf(false) }
    var alarmEnabled by rememberSaveable { mutableStateOf(false) }
    var alarmTime by rememberSaveable { mutableStateOf<LocalTime?>(null) }
    var alarmDays by rememberSaveable { mutableStateOf(setOf<DayOfWeek>()) }

    val alarmLabel = remember(alarmEnabled, alarmTime) {
        if (!alarmEnabled) "Off" else alarmTime?.format(DateTimeFormatter.ofPattern("h:mm a")) ?: "Time"
    }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Settings", style = MaterialTheme.typography.headlineLarge) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = chromeColor,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Spacer(Modifier.height(16.dp))

                    // Pending features
//                    // Change Theme
//                    TopBoxLabel(label = "Change Theme")
//                    SettingToggleCard(
//                        label = "Dark Mode",
//                        icon = Icons.Outlined.ModeNight
//                    )
//
//                    // Use Screen Lock
//                    TopBoxLabel(label = "Use Screen Lock")
//                    SettingToggleCard(
//                        label = "Passcode",
//                        icon = Icons.Outlined.Lock
//                    )
//
//                    // Set Reminder
//                    TopBoxLabel(label = "Set Reminder")
//                    SettingNavCard(
//                        label = alarmLabel,
//                        icon = Icons.Outlined.NotificationsActive,
//                        onClick = { showAlarmDialog = true }
//                    )
//
//                    AlarmDialog(
//                        visible = showAlarmDialog,
//                        enabled = alarmEnabled,
//                        time = alarmTime,
//                        days = alarmDays,
//                        onEnabledChange = { alarmEnabled = it },
//                        onTimeChange = { alarmTime = it },
//                        onToggleDay = { d -> alarmDays = if (d in alarmDays) alarmDays - d else alarmDays + d },
//                        onSave = {
//                            showAlarmDialog = false
//                        },
//                        onDismiss = { showAlarmDialog = false }
//                    )

                    // Change Nickname
                    TopBoxLabel(label = "Change Nickname")
                    SettingNavCard(
                        label = userState.nickname,
                        icon = Icons.Outlined.AccountCircle,
                        onClick = { showNickDialog = true }
                    )

                    NicknameDialog(
                        visible = showNickDialog,
                        currentName = userState.nickname,
                        onDismiss = { showNickDialog = false },
                        onSave = { newName ->
                            userViewModel.updateNickname(newName)
                            showNickDialog = false
                        }
                    )

//                    // Change Default Wallet (pending feature)
//                    TopBoxLabel(label = "Change Default Wallet")
//                    SettingNavCard(
//                        label = "GCash",
//                        icon = Icons.Outlined.AccountBalanceWallet,
//                        onClick = { showWalletSheet = true /* TODO: navigate to choose wallet */ }
//                    )
//
//                    // Change Main Currency (pending feature)
//                    TopBoxLabel(label = "Change Main Currency")
//                    SettingNavCard(
//                        label = "PHP",
//                        icon = Icons.Outlined.AttachMoney,
//                        onClick = { showCurrencySheet = true /* TODO: navigate to currency picker */ }
//                    )
//
//                    // Wallet picker sheet
//                    if (showWalletSheet) {
//                        BottomPickerSheet(
//                            title = "Choose Default Wallet",
//                            items = listOf("GCash", "Payroll", "Cash", "Business", "Savings"),
//                            selected = defaultWallet,
//                            onSelect = { defaultWallet = it },
//                            onDismiss = { showWalletSheet = false }
//                        )
//                    }
//
//                    // Currency picker sheet
//                    if (showCurrencySheet) {
//                        BottomPickerSheet(
//                            title = "Choose Main Currency",
//                            items = listOf("PHP", "USD", "EUR", "JPY", "AUD", "GBP"),
//                            selected = mainCurrency,
//                            onSelect = { mainCurrency = it },
//                            onDismiss = { showCurrencySheet = false }
//                        )
//                    }

                    // Manage Categories
                    TopBoxLabel(label = "Manage Categories")
                    SettingNavCard(
                        label = "Categories",
                        icon = Icons.Outlined.Category,
                        onClick = onManageCategories
                    )

                    // Manage Templates
                    TopBoxLabel(label = "Manage Templates")
                    SettingNavCard(
                        label = "Templates",
                        icon = Icons.AutoMirrored.Outlined.NoteAdd,
                        onClick = onManageTemplates
                    )

                    // Export Data
                    TopBoxLabel(label = "Export Transactions")
                    SettingNavCard(
                        label = "Download",
                        icon = Icons.Outlined.Backup,
                        onClick = { showExport = true }
                    )

                    // Show the dialog
                    ExportDataDialog(
                        visible = showExport,
                        startDate = exportStart,
                        endDate = exportEnd,
                        format = exportFormat,
                        onStartChange = { exportStart = it },
                        onEndChange = { exportEnd = it },
                        onFormatChange = { exportFormat = it },
                        onExport = { start, end, format ->
                            when (format) {
                                "CSV (.csv)" -> {
                                    settingsViewModel.exportTransactionsCsv(context, start, end)
                                }
                                "JSON (.json)" -> {
                                    settingsViewModel.exportTransactionsJson(context, start, end)
                                }
                                "PDF (.pdf)" -> {
                                    settingsViewModel.exportTransactionsPdf(context, start, end)
                                }
                            }
                            showExport = false
                            exportStart = null
                            exportEnd = null
                            exportFormat = null
                            Toast.makeText(context, "File exported to Downloads", Toast.LENGTH_LONG).show()
                        },
                        onDismiss = {
                            showExport = false
                        }
                    )

                    DeleteAccountDialog(
                        visible = showDeleteAccountConfirm,
                        isLoading = authState.isDeleting,
                        onConfirm = {
                            showDeleteAccountConfirm = false
                            authViewModel.deleteAccount()
                        },
                        onDismiss = { showDeleteAccountConfirm = false }
                    )

                    SignOutDialog(
                        visible = showSignOutConfirm,
                        isLoading = authState.isSigningOut,
                        onConfirm = {
                            showSignOutConfirm = false
                            authViewModel.signOut()
                        },
                        onDismiss = { showSignOutConfirm = false }
                    )

                    SyncDataDialog(
                        visible = showSyncConfirm,
                        isLoading = authState.isSyncing,
                        onConfirm = {
                            showSyncConfirm = false
                            authViewModel.syncData()
                        },
                        onDismiss = { showSyncConfirm = false }
                    )

                    TopBoxLabel(label = "Manage Account")
                    SyncDataButton(
                        text = if (authState.isSyncing) "Syncing..." else "Sync Data",
                        onClick = {
                            if (!authState.isSyncing) {
                                showSyncConfirm = true
                            }
                        }
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(Modifier.weight(1f)) {
                            DeleteAccountButton(
                                text = if (authState.isDeleting) "Processing..." else "Delete Account",
                                onClick = {
                                    if (!authState.isSigningOut && !authState.isDeleting) {
                                        showDeleteAccountConfirm = true
                                    }
                                },
                                enabled = true
                            )
                        }
                        Box(Modifier.weight(1f)) {
                            SignOutButton(
                                text = if (authState.isSigningOut) "Signing Out..." else "Sign Out",
                                onClick = {
                                    if (!authState.isSigningOut && !authState.isDeleting) {
                                        showSignOutConfirm = true
                                    }
                                },
                                enabled = true
                            )
                        }
                    }

                    Spacer(Modifier.height(72.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomPickerSheet(
    title: String,
    items: List<String>,
    selected: String?,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        //dragHandle = { ModalBottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = PlusJakartaSans),
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(12.dp))

            // List of options
            items.forEach { item ->
                val isSelected = item == selected
                ListItem(
                    headlineContent = {
                        Text(
                            text = item,
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    },
                    trailingContent = {
                        if (isSelected) Icon(Icons.Filled.Check, contentDescription = null)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onSelect(item)
                            onDismiss()
                        }
                        .padding(horizontal = 4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun SettingToggleCard(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    var checked by rememberSaveable { mutableStateOf(false) }

    OutlinedCard(

        border = BorderStroke(1.dp, Color.DarkGray),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable { checked = !checked }
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                )
            )
            Spacer(Modifier.weight(1f))
            Switch(
                checked = checked,
                onCheckedChange = { checked = it },
                colors = SwitchDefaults.colors(
                    checkedTrackColor = GreenToggle,
                    checkedThumbColor = Color.White
                )
            )
        }
    }
}

@Composable
fun SettingNavCard(
    label: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    OutlinedCard(
        border = BorderStroke(1.dp, Color.DarkGray),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = "Go",
                tint = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun DeleteCTAButton(
    modifier: Modifier = Modifier,
    text: String = "Delete",
    onClick: () -> Unit,
    danger: Color = RedDelete,
    corner: Dp = 10.dp,
    height: Dp = 44.dp,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(corner),
        border = BorderStroke(1.5.dp, danger),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = danger,
            disabledContentColor = danger.copy(alpha = 0.5f)
        )
    ) {
        Icon(
            imageVector = Icons.Outlined.Delete,
            contentDescription = null
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlusJakartaSans
            )
        )
    }
}

@Composable
fun NicknameDialog(
    visible: Boolean,
    currentName: String,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "What’s your nickname?",
    message: String = "Your nickname will only be displayed on the home tab.",
    saveText: String = "Save",
    cancelText: String = "Cancel",
    cancelContainer: Color = MaterialTheme.colorScheme.surfaceVariant,
    cancelContent: Color = MaterialTheme.colorScheme.onSurface,
    confirmContainer: Color = MaterialTheme.colorScheme.onSurface,
    confirmContent: Color = MaterialTheme.colorScheme.surface
) {
    if (!visible) return

    var name by rememberSaveable { mutableStateOf(currentName) }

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
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = PlusJakartaSans),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                InputCard(
                    label = "Nickname",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "My Nickname"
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
                        onClick = { onSave(name) },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = confirmContainer,
                            contentColor = confirmContent
                        )
                    ) {
                        Text(
                            saveText,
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

@Composable
fun ExportDataDialog(
    visible: Boolean,
    startDate: LocalDate?,
    endDate: LocalDate?,
    format: String?,
    onStartChange: (LocalDate) -> Unit,
    onEndChange: (LocalDate) -> Unit,
    onFormatChange: (String) -> Unit,
    onExport: (start: LocalDate, end: LocalDate, format: String) -> Unit,
    onDismiss: () -> Unit,
    title: String = "Want a copy?",
    subtitle: String = "Select your dates and file type to create a copy of your transaction history."
) {
    if (!visible) return

    // simple validation
    val canExport = remember(startDate, endDate, format) {
        startDate != null && endDate != null && format != null && !startDate.isAfter(endDate)
    }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 2.dp,
            shadowElevation = 8.dp,
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .widthIn(min = 300.dp, max = 420.dp),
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
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = PlusJakartaSans),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Starting Date
                InputDateCard(
                    label = "Starting Date",
                    value = startDate,
                    onValueChange = onStartChange,
                    placeholder = "Select date"
                )

                // Ending Date
                InputDateCard(
                    label = "Ending Date",
                    value = endDate,
                    onValueChange = onEndChange,
                    placeholder = "Select date"
                )

                // Export Format
                InputDropdownCard(
                    label = "Export Format",
                    selected = format,
                    onSelectedChange = onFormatChange,
                    options = listOf("CSV (.csv)", "PDF (.pdf)", "JSON (.json)"),
                    placeholder = "Select a file type"
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Cancel (light)
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    // Export (dark)
                    Button(
                        onClick = {
                            if (canExport) onExport(startDate!!, endDate!!, format!!)
                        },
                        enabled = canExport,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface,
                            contentColor = MaterialTheme.colorScheme.surface,
                            disabledContainerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                            disabledContentColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
                        )
                    ) {
                        Text(
                            "Export",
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

@Composable
fun AlarmDialog(
    visible: Boolean,
    enabled: Boolean,
    time: LocalTime?,
    days: Set<DayOfWeek>,
    onEnabledChange: (Boolean) -> Unit,
    onTimeChange: (LocalTime) -> Unit,
    onToggleDay: (DayOfWeek) -> Unit,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    title: String = "When do you want to be reminded?",
    subtitle: String = "This allows the app to notify you to log your transactions for the day."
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
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp)
                    .widthIn(min = 300.dp, max = 420.dp),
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
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = PlusJakartaSans),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Alarm toggle row
                OutlinedCard(
                    border = BorderStroke(1.dp, Color.DarkGray),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NotificationsActive,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = "Alarm",
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = enabled,
                            onCheckedChange = onEnabledChange,
                            colors = SwitchDefaults.colors(
                                checkedTrackColor = GreenToggle,
                                checkedThumbColor = Color.White
                            )
                        )
                    }
                }

                if (enabled) {
                    InputTimeCard(
                        label = "Time",
                        value = time,
                        onValueChange = onTimeChange,
                        placeholder = "Select time",
                        is24Hour = false
                    )

                    RepeatDaysCard(
                        selected = days,
                        onToggle = onToggleDay
                    )
                }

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
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Button(
                        onClick = onSave,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface,
                            contentColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            "Save",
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

@Composable
fun RepeatDaysCard(
    selected: Set<DayOfWeek>,
    onToggle: (DayOfWeek) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        border = BorderStroke(1.dp, Color.DarkGray),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(18.dp, 12.dp, 18.dp, 0.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Repeat",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Spacer(modifier = Modifier.width(10.dp))
            DayOfWeek.entries.forEach { day ->
                val isSelected = day in selected
                RepeatDayChip(
                    label = when (day) {
                        DayOfWeek.MONDAY -> "Mon"
                        DayOfWeek.TUESDAY -> "Tues"
                        DayOfWeek.WEDNESDAY -> "Wed"
                        DayOfWeek.THURSDAY -> "Thurs"
                        DayOfWeek.FRIDAY -> "Fri"
                        DayOfWeek.SATURDAY -> "Sat"
                        DayOfWeek.SUNDAY -> "Sun"
                    },
                    selected = isSelected,
                    onClick = { onToggle(day) }
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun RepeatDayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans
                )
            )
        },
        shape = RoundedCornerShape(12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            labelColor = MaterialTheme.colorScheme.onSurface,
            selectedContainerColor = MaterialTheme.colorScheme.primary,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimary
        ),
        border = if (selected) null else FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = false
        )
    )
}

@Composable
fun SyncDataButton(
    text: String = "Sync Data",
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.5.dp, GreenIncomeAmount),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = GreenIncomeAmount,
            disabledContentColor = GreenIncomeAmount.copy(alpha = 0.5f)
        )
    ) {
        Text(
            text,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.ExtraBold
            )
        )
    }
}

@Composable
fun SyncDataDialog(
    visible: Boolean,
    isLoading: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    if (!visible) return

    Dialog(onDismissRequest = { if (!isLoading) onDismiss() }) {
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
                    text = "Do you want to sync your data?",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.Bold
                    )
                )

                Text(
                    text = "This action will synchronize your local data with the cloud. Make sure you have an internet connection.",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = PlusJakartaSans
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Button(
                        onClick = onDismiss,
                        enabled = !isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Text(
                            "Cancel",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = PlusJakartaSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }

                    Button(
                        onClick = onConfirm,
                        enabled = !isLoading,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.onSurface,
                            contentColor = MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Text(
                            if (isLoading) "Syncing..." else "Sync",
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