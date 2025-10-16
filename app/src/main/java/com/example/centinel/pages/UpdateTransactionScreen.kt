package com.example.centinel.pages

import android.R.attr.maxLines
import android.R.attr.textColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.CenterFocusWeak
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.material3.surfaceColorAtElevation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.GreenToggle
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedDelete
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateTransactionScreen(
    onBack: () -> Unit,
    onSave: () -> Unit = { /* TODO */ }
) {
    var date by rememberSaveable { mutableStateOf<LocalDate?>(LocalDate.of(2025, 9, 17)) }
    var time by rememberSaveable { mutableStateOf<LocalTime?>(LocalTime.of(9, 0)) }
    var name by rememberSaveable { mutableStateOf("Coffee") }
    var category by rememberSaveable { mutableStateOf("Food") }
    var wallet by rememberSaveable { mutableStateOf("GCash") }
    var amount by rememberSaveable { mutableStateOf("105") }
    var note by rememberSaveable { mutableStateOf("Got this from Varacco") }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    var showConfirm by remember { mutableStateOf(false) }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Transaction", style = MaterialTheme.typography.headlineLarge) },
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

//                    var date by rememberSaveable { mutableStateOf<LocalDate?>(LocalDate.of(2025, 9, 17)) }
//                    var time by rememberSaveable { mutableStateOf<LocalTime?>(LocalTime.of(9, 0)) }
//                    var name by rememberSaveable { mutableStateOf("Coffee") }
//                    var category by rememberSaveable { mutableStateOf("Food") }
//                    var wallet by rememberSaveable { mutableStateOf("GCash") }
//                    var amount by rememberSaveable { mutableStateOf("105") }
//                    var note by rememberSaveable { mutableStateOf("") }

                    //InputDateCard(value = date, onValueChange = { date = it }, label = "Date")

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {

                        //Box(Modifier.weight(1f)) { InputDateCard(label = "Date") }

                        Box(Modifier.weight(1f)) {
                            InputDateCard(value = date, onValueChange = { date = it }, label = "Date")
                        }

                        //Box(Modifier.weight(1f)) { InputTimeCard(label = "Time") }
                        Box(Modifier.weight(1f)) {
                            InputTimeCard(value = time, onValueChange = { time = it }, label = "Time")
                        }
                    }

                    // Name
                    //InputCard(label = "Name", placeholder = "Coffee")

                    InputCard(label = "Name", value = name, onValueChange = { name = it }, placeholder = "My Transaction")


//                    // Category
//                    InputDropdownCard(
//                        label = "Category",
//                        placeholder = "Food",
//                        options = listOf("Food", "Transport", "Shopping", "Bills", "Income", "Transfer")
//                    )
                    InputDropdownCard(
                        label = "Category",
                        selected = category,
                        onSelectedChange = { category = it },
                        options = listOf("Food","Transport","Bills","Income","Transfer"),
                        placeholder = "Select category"
                    )

//                    // Wallet
//                    InputDropdownCard(
//                        label = "Wallet",
//                        placeholder = "GCash",
//                        options = listOf("GCash", "Payroll", "Business", "Cash")
//                    )
                    InputDropdownCard(label = "Wallet",
                        selected = wallet,
                        onSelectedChange = { wallet = it },
                        options = listOf("GCash","Payroll","Business","Cash"),
                        placeholder = "Select wallet"
                    )


                    // Amount (with scan icon)
//                    InputNumberCard(
//                        label = "Amount",
//                        placeholder = "₱105",
//                        onScanClick = { /* open scanner */ }
//                    )
                    InputNumberCard(
                        label = "Amount",
                        value = amount,
                        onValueChange = { amount = it },
                        placeholder = "₱0.00",
                        onScanClick = { /* open scanner */ }
                    )

                    TopBoxLabel("Optional")

                    //InputCard(label = "Note", placeholder = "Write additional note")
                    InputCard(
                        label = "Note",
                        value = note,
                        onValueChange = { note = it },
                        placeholder = "Write additional note"
                    )

//                    InputCard(
//                        label = "Name",
//                        placeholder = "My Wallet"
//                    )
//
//                    InputDropdownCard(
//                        label = "Currency",
//                        placeholder = "Choose a currency",
//                        options = listOf("PHP", "USD", "EUR", "JPY")
//                    )

//                    InputNumberCard(
//                        label = "Balance",
//                        placeholder = "₱0.00",
//                        onScanClick = { /* optional */ }
//                    )

                    DeleteCTAButton(
                        text = "Delete Transaction",
                        onClick = { showConfirm = true }
                    )

                    ConfirmDeleteDialogStyled(
                        visible = showConfirm,
                        title = "Do you want to delete this transaction?",
                        message = "This action will remove the transaction and cannot be undone.",
                        onConfirm = {
                            showConfirm = false
                        },
                        onDismiss = { showConfirm = false }
                    )

                    SaveButton(onClick = onSave)

                    Spacer(Modifier.height(16.dp))
                }
            }

        }
    }
}
