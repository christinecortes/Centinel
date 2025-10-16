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
import androidx.compose.material.icons.outlined.Delete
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
fun CreateTransactionScreen(onBack: () -> Unit) {
    var template by rememberSaveable { mutableStateOf<String?>(null) }
    var date by rememberSaveable { mutableStateOf<LocalDate?>(null) }
    var time by rememberSaveable { mutableStateOf<LocalTime?>(null) }
    var name by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf<String?>(null) }
    var wallet by rememberSaveable { mutableStateOf<String?>(null) }
    var amount by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Transaction", style = MaterialTheme.typography.headlineLarge) },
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
        },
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
                    .padding(16.dp, 0.dp, 16.dp, 0.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Spacer(modifier = Modifier.height(16.dp))

                TopBoxLabel(label = "Apply Template")

//                InputDropdownCard(
//                    label = "Template",
//                    placeholder = "Select a template",
//                    options = listOf("Biweekly Salary", "Taho", "Spotify"),
//                )
                InputDropdownCard(
                    label = "Template",
                    selected = template,
                    onSelectedChange = { template = it },
                    options = listOf("Biweekly Salary", "Taho", "Spotify"),
                    placeholder = "Select template"
                )

                TopBoxLabel(label = "Details")

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Box(Modifier.weight(1f)) {
                        //InputDateCard()

                        InputDateCard(
                            label = "Date",
                            value = date,
                            onValueChange = { date = it },
                            placeholder = "Select a date"
                        )

                        //InputDateCard(value = date, onValueChange = { date = it }, label = "Date")
                    }
                    Box(Modifier.weight(1f)) {
                        //InputTimeCard()
                        InputTimeCard(
                            label = "Time",
                            value = time,
                            onValueChange = { time = it },
                            placeholder = "Select a time",
                            is24Hour = false
                        )
                    }
                }

                InputCard(
                    label = "Name",
                    value = name,
                    onValueChange = { name = it },
                    placeholder = "My Transaction"
                )

                InputDropdownCard(
                    label = "Category",
                    selected = category,
                    onSelectedChange = { category = it },
                    options = listOf("Food", "Transport", "Bills", "Income", "Transfer"),
                    placeholder = "Select category"
                )

                InputDropdownCard(
                    label = "Wallet",
                    selected = wallet,
                    onSelectedChange = { wallet = it },
                    options = listOf("GCash", "Payroll", "Cash", "Business"),
                    placeholder = "Select wallet"
                )

                InputNumberCard(
                    label = "Amount",
                    value = amount,
                    onValueChange = { amount = it },
                    placeholder = "₱0.00",
                    onScanClick = { /* open scanner */ }
                )

                //InputCard(label = "Name", placeholder = "My Transaction")
//                InputDropdownCard(
//                    label = "Category",
//                    placeholder = "Select category",
//                    options = listOf("Transfer", "Expense", "Income"),
//                )
//                InputDropdownCard(
//                    label = "Wallet",
//                    placeholder = "Select category",
//                    options = listOf("GCash", "Payroll", "Cash", "Business"),
//                )
//                InputNumberCard(
//                    label = "Amount",
//                    placeholder = "₱0.00",
//                    onScanClick = { /* open scanner */ }
//                )
                TopBoxLabel(label = "Optional")
                //InputCard(label = "Note", placeholder = "Write additional note")
                InputCard(
                    label = "Note",
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "Write additional note"
                )

                SaveButton(onClick = { /* TODO */ })
                Spacer(Modifier.height(8.dp))
            }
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
    onClick: () -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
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

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun InputTimeCard(
//    label: String = "Time",
//    placeholder: String = "Select a time",
//    is24Hour: Boolean = false,
//    onPicked: (LocalTime) -> Unit = {}
//) {
//    var showTime by remember { mutableStateOf(false) }
//    var display by rememberSaveable { mutableStateOf("") }
//    val timeState = rememberTimePickerState(is24Hour = is24Hour)
//
//    if (showTime) {
//        AlertDialog(
//            onDismissRequest = { showTime = false },
//            confirmButton = {
//                TextButton(onClick = {
//                    val time = LocalTime.of(timeState.hour, timeState.minute)
//                    display = if (is24Hour)
//                        time.format(DateTimeFormatter.ofPattern("HH:mm"))
//                    else
//                        time.format(DateTimeFormatter.ofPattern("h:mm a"))
//                    onPicked(time)
//                    showTime = false
//                }) { Text("OK") }
//            },
//            dismissButton = { TextButton(onClick = { showTime = false }) { Text("Cancel") } },
//            title = { Text("Pick a time") },
//            text  = { TimePicker(state = timeState) }
//        )
//    }
//
//    OutlinedCard(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(70.dp)
//            .clickable { showTime = true },
//        border = BorderStroke(1.dp, Color.DarkGray),
//        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
//    ) {
//        Column(
//            Modifier
//                .fillMaxSize()
//                .padding(horizontal = 18.dp, vertical = 12.dp),
//            verticalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = label,
//                style = MaterialTheme.typography.labelLarge.copy(
//                    fontFamily = PlusJakartaSans,
//                    fontWeight = FontWeight.SemiBold
//                )
//            )
//            Text(
//                text = if (display.isEmpty()) placeholder else display,
//                style = MaterialTheme.typography.bodyLarge.copy(
//                    fontFamily = PlusJakartaSans,
//                    fontWeight = FontWeight.Bold
//                ),
//                color = if (display.isEmpty())
//                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
//                else MaterialTheme.colorScheme.onSurface
//            )
//        }
//    }
//}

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
                text = if (text.isEmpty()) placeholder else text,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
                color = if (text.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

//@OptIn(ExperimentalMaterial3Api::class)
//@Composable
//fun InputDateCard(
//    label: String = "Date",
//    placeholder: String = "Select a date",
//    onPicked: (LocalDate) -> Unit = {}
//) {
//    var showDate by remember { mutableStateOf(false) }
//    var display by rememberSaveable { mutableStateOf("") }
//    val dateState = rememberDatePickerState()
//
//    if (showDate) {
//        DatePickerDialog(
//            onDismissRequest = { showDate = false },
//            confirmButton = {
//                TextButton(onClick = {
//                    dateState.selectedDateMillis?.let { millis ->
//                        val date = Instant.ofEpochMilli(millis)
//                            .atZone(ZoneId.systemDefault()).toLocalDate()
//                        display = date.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))
//                        onPicked(date)
//                    }
//                    showDate = false
//                }) { Text("OK") }
//            },
//            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancel") } }
//        ) { DatePicker(state = dateState) }
//    }
//
//    OutlinedCard(
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(70.dp)
//            .clickable { showDate = true },
//        border = BorderStroke(1.dp, Color.DarkGray),
//        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
//    ) {
//        Column(
//            Modifier
//                .fillMaxSize()
//                .padding(horizontal = 18.dp, vertical = 12.dp),
//            verticalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = label,
//                style = MaterialTheme.typography.labelLarge.copy(
//                    fontFamily = PlusJakartaSans,
//                    fontWeight = FontWeight.SemiBold
//                )
//            )
//            Text(
//                text = if (display.isEmpty()) placeholder else display,
//                style = MaterialTheme.typography.bodyLarge.copy(
//                    fontFamily = PlusJakartaSans,
//                    fontWeight = FontWeight.Bold
//                ),
//                color = if (display.isEmpty())
//                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
//                else MaterialTheme.colorScheme.onSurface
//            )
//        }
//    }
//}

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
                        val date = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDate()
                        onValueChange(date)
                    }
                    show = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Cancel") } }
        ) { DatePicker(state = state) }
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
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
            )
            Text(
                text = if (text.isEmpty()) placeholder else text,
                style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
                color = if (text.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
//@Composable
//fun InputCard(
//    label: String,
//    placeholder: String
//) {
//    var text by remember { mutableStateOf("") }
//
//    OutlinedCard(
//        colors = CardDefaults.cardColors(
//            containerColor = MaterialTheme.colorScheme.surface,
//        ),
//        border = BorderStroke(1.dp, Color.DarkGray),
//        modifier = Modifier
//            .fillMaxWidth()
//            .size(width = 240.dp, height = 70.dp)
//    ) {
//        Column(
//            modifier = Modifier
//                .padding(18.dp, 12.dp)
//                .fillMaxSize(),
//            verticalArrangement = Arrangement.SpaceBetween
//        ) {
//            Text(
//                text = label,
//                style = MaterialTheme.typography.labelLarge.copy(
//                    fontFamily = PlusJakartaSans,
//                    fontWeight = FontWeight.SemiBold
//                )
//            )
//            BasicTextField(
//                value = text,
//                onValueChange = { text = it },
//                singleLine = true,
//                textStyle = MaterialTheme.typography.bodyLarge.copy(
//                    fontFamily = PlusJakartaSans,
//                    fontWeight = FontWeight.Bold,
//                    color = MaterialTheme.colorScheme.onSurface
//                ),
//                modifier = Modifier.fillMaxWidth(),
//                decorationBox = { innerTextField ->
//                    if (text.isEmpty()) {
//                        Text(
//                            text = placeholder,
//                            style = MaterialTheme.typography.bodyLarge.copy(
//                                fontFamily = PlusJakartaSans,
//                                fontWeight = FontWeight.Bold,
//                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
//                            )
//                        )
//                    }
//                    innerTextField()
//                }
//            )
//        }
//    }
//}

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

//@Composable
//fun InputDropdownCard(
//    label: String,
//    placeholder: String,
//    options: List<String>
//) {
//    var expanded by remember { mutableStateOf(false) }
//    var selected by rememberSaveable { mutableStateOf<String?>(null) }
//
//    Box {
//        OutlinedCard(
//            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
//            border = BorderStroke(1.dp, Color.DarkGray),
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(70.dp)
//                .clickable { expanded = true }
//        ) {
//            Row(
//                modifier = Modifier
//                    .fillMaxSize()
//                    .padding(horizontal = 18.dp, vertical = 12.dp),
//                verticalAlignment = Alignment.CenterVertically
//            ) {
//                Column(
//                    modifier = Modifier
//                        .weight(1f)
//                        .fillMaxHeight(),
//                    verticalArrangement = Arrangement.SpaceBetween
//                ) {
//                    Text(
//                        text = label,
//                        style = MaterialTheme.typography.labelLarge.copy(
//                            fontFamily = PlusJakartaSans,
//                            fontWeight = FontWeight.SemiBold
//                        )
//                    )
//                    Text(
//                        text = selected ?: placeholder,
//                        style = MaterialTheme.typography.bodyLarge.copy(
//                            fontFamily = PlusJakartaSans,
//                            fontWeight = FontWeight.Bold,
//                        color = if (selected == null)
//                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
//                        else
//                            MaterialTheme.colorScheme.onSurface
//                    ),
//                    maxLines = 1
//                    )
//                }
//
//                Icon(
//                    imageVector = Icons.Default.ArrowDropDown,
//                    contentDescription = "Expand",
//                    tint = MaterialTheme.colorScheme.onSurface
//                )
//            }
//        }
//
//        DropdownMenu(
//            expanded = expanded,
//            onDismissRequest = { expanded = false }
//        ) {
//            options.forEach { option ->
//                DropdownMenuItem(
//                    text = { Text(option) },
//                    onClick = {
//                        selected = option
//                        expanded = false
//                    }
//                )
//            }
//        }
//    }
//}

@Composable
fun InputDropdownCard(
    label: String,
    selected: String?,
    onSelectedChange: (String) -> Unit,
    options: List<String>,
    placeholder: String
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        OutlinedCard(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color.DarkGray),
            modifier = Modifier.fillMaxWidth().height(70.dp).clickable { expanded = true }
        ) {
            Row(
                modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.SemiBold)
                    )
                    Text(
                        text = selected ?: placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = PlusJakartaSans, fontWeight = FontWeight.Bold),
                        color = if (selected == null)
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                        else MaterialTheme.colorScheme.onSurface,
                        maxLines = 1
                    )
                }
                Icon(Icons.Default.ArrowDropDown, contentDescription = "Expand", tint = MaterialTheme.colorScheme.onSurface)
            }
        }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option) },
                    onClick = {
                        onSelectedChange(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

//@Composable
//fun InputNumberCard(
//    label: String,
//    placeholder: String,
//    onScanClick: () -> Unit = {}
//) {
//    var text by rememberSaveable { mutableStateOf("") }
//
//    OutlinedCard(
//        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
//        border = BorderStroke(1.dp, Color.DarkGray),
//        modifier = Modifier
//            .fillMaxWidth()
//            .height(70.dp)
//    ) {
//        Row(
//            modifier = Modifier
//                .fillMaxSize()
//                .padding(18.dp, 12.dp, 6.dp, 12.dp),
//            verticalAlignment = Alignment.CenterVertically,
//            horizontalArrangement = Arrangement.SpaceBetween
//        ) {
//            Column(
//                modifier = Modifier
//                    .weight(1f)
//                    .fillMaxHeight(),
//                verticalArrangement = Arrangement.SpaceBetween
//            ) {
//                Text(
//                    text = label,
//                    style = MaterialTheme.typography.labelLarge.copy(
//                        fontFamily = PlusJakartaSans,
//                        fontWeight = FontWeight.SemiBold
//                    )
//                )
//
//                BasicTextField(
//                    value = text,
//                    onValueChange = { new ->
//                        val filtered = new.filter { it.isDigit() || it == '.' }
//                        if (filtered.count { it == '.' } <= 1) text = filtered
//                    },
//                    singleLine = true,
//                    keyboardOptions = KeyboardOptions(
//                        keyboardType = KeyboardType.Number,
//                        imeAction = ImeAction.Done
//                    ),
//                    textStyle = MaterialTheme.typography.bodyLarge.copy(
//                        fontFamily = PlusJakartaSans,
//                        fontWeight = FontWeight.Bold,
//                        color = MaterialTheme.colorScheme.onSurface
//                    ),
//                    modifier = Modifier.fillMaxWidth(),
//                    decorationBox = { inner ->
//                        if (text.isEmpty()) {
//                            Text(
//                                text = placeholder,
//                                style = MaterialTheme.typography.bodyLarge.copy(
//                                    fontFamily = PlusJakartaSans,
//                                    fontWeight = FontWeight.Bold,
//                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
//                                )
//                            )
//                        }
//                        inner()
//                    }
//                )
//            }
//
//            IconButton(onClick = onScanClick) {
//                Icon(
//                    imageVector = Icons.Outlined.CenterFocusWeak,
//                    contentDescription = "Scan",
//                    tint = MaterialTheme.colorScheme.onSurface
//                )
//            }
//        }
//    }
//}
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