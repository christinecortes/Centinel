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
fun UpdateTemplateScreen(
    onBack: () -> Unit,
    onSave: () -> Unit = { /* TODO */ }
) {
    var templateName by rememberSaveable { mutableStateOf("Semi-monthly Pay") }
    var transactionName by rememberSaveable { mutableStateOf("Salary") }
    var category by rememberSaveable { mutableStateOf("Salary") }
    var wallet by rememberSaveable { mutableStateOf("Payroll") }
    var amount by rememberSaveable { mutableStateOf("15000") }
    var note by rememberSaveable { mutableStateOf("") }

    var showConfirm by remember { mutableStateOf(false) }
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Update Template", style = MaterialTheme.typography.headlineLarge) },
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
                    value = templateName,
                    onValueChange = { templateName = it },
                    placeholder = "My Template"
                )

                InputCard(
                    label = "Transaction Name",
                    value = transactionName,
                    onValueChange = { transactionName = it },
                    placeholder = "My Transaction"
                )

                InputDropdownCard(
                    label = "Category",
                    selected = category,
                    onSelectedChange = { category = it },
                    options = listOf("Grocery","Food","Salary","Rent","Utilities"),
                    placeholder = "Select a category"
                )

                InputDropdownCard(
                    label = "Wallet",
                    selected = wallet,
                    onSelectedChange = { wallet = it },
                    options = listOf("Payroll","GCash","Business","Cash","Savings"),
                    placeholder = "Select a wallet"
                )

                InputNumberCard(
                    label = "Amount",
                    value = amount,
                    onValueChange = { amount = it },
                    placeholder = "₱0.00",
                    onScanClick = { /* optional */ }
                )

                TopBoxLabel(label = "Optional")

                InputCard(
                    label = "Note",
                    value = note,
                    onValueChange = { note = it },
                    placeholder = "Write additional note"
                )

                DeleteCTAButton(
                    text = "Delete Template",
                    onClick = { showConfirm = true }
                )

                ConfirmDeleteDialog(
                    visible = showConfirm,
                    title = "Do you want to delete this template?",
                    message = "This action cannot be undone. Deleting this template will not affect past transactions.",
                    onConfirm = {
                        showConfirm = false
                        // TODO: delete then navigate back
                    },
                    onDismiss = { showConfirm = false }
                )

                SaveButton(onClick = onSave)

                Spacer(Modifier.height(32.dp))
            }
        }
    }
}