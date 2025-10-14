package com.example.centinel.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.AttachMoney
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ModeNight
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import android.R.attr.maxLines
import android.R.attr.textColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer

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

import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll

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
import androidx.compose.material3.Divider
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.example.centinel.ui.theme.PlusJakartaSans

//@Composable
//fun BudgetsScreen(){
//    Box (modifier = Modifier
//        .fillMaxSize(),
//        contentAlignment = Alignment.Center
//    ){
//        Text(
//            text = "Budgets Screen",
//            style = MaterialTheme.typography.headlineLarge
//        )
//    }
//}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen() {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
        // avoid extra bottom inset padding that could make the bar feel taller
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("", style = MaterialTheme.typography.headlineLarge) },
                navigationIcon = {

                    var search by rememberSaveable { mutableStateOf("") }

                    SearchWithExternalFilter(
                        query = search,
                        onQueryChange = { search = it },
                        onFilterClick = { /* TODO: open filter bottom sheet / dialog */ },
                        modifier = Modifier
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
            // Rounded sheet with elevation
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
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Budget composables
                    Spacer(Modifier.height(12.dp))

                    // Title inside sheet
                    SectionTitle("All Budgets")


                    // Cards
                    BudgetItemCard(
                        icon = Icons.Outlined.ShoppingCart,
                        name = "Monthly Groceries",
                        recurrence = "Monthly",
                        spent = 3500f,
                        limit = 5000f,
                        onClick = { /* open budget details */ }
                    )

                    BudgetItemCard(
                        icon = Icons.Outlined.CreditCard,
                        name = "Pokemon Cards",
                        recurrence = "Monthly",
                        spent = 100f,
                        limit = 500f,
                        onClick = { /* open budget details */ }
                    )

                    BudgetItemCard(
                        icon = Icons.Outlined.Flight,
                        name = "Travel Fund",
                        recurrence = "Yearly",
                        spent = 5000f,
                        limit = 10000f,
                        onClick = { /* open budget details */ }
                    )

                    BudgetItemCard(
                        icon = Icons.Outlined.AttachMoney,
                        name = "Utilities",
                        recurrence = "Monthly",
                        spent = 1800f,
                        limit = 2500f,
                        onClick = { /* open budget details */ }
                    )

                    BudgetItemCard(
                        icon = Icons.Outlined.AccountBalanceWallet,
                        name = "Dining Out",
                        recurrence = "Monthly",
                        spent = 1200f,
                        limit = 3000f,
                        onClick = { /* open budget details */ }
                    )

                    BudgetItemCard(
                        icon = Icons.Outlined.CreditCard,
                        name = "Subscriptions",
                        recurrence = "Monthly",
                        spent = 899f,
                        limit = 1200f,
                        onClick = { /* open budget details */ }
                    )

                    BudgetItemCard(
                        icon = Icons.Outlined.Category,
                        name = "Car Maintenance",
                        recurrence = "Yearly",
                        spent = 12000f,
                        limit = 20000f,
                        onClick = { /* open budget details */ }
                    )

                    BudgetItemCard(
                        icon = Icons.Outlined.NoteAdd,
                        name = "Health & Fitness",
                        recurrence = "Monthly",
                        spent = 1500f,
                        limit = 2500f,
                        onClick = { /* open budget details */ }
                    )

                    // ---- Create Budget CTA ------------------------------------------------
                    CreateBudgetCTA(
                        onClick = { /* TODO: navigate to Create Budget */ }
                    )

                    Spacer(Modifier.height(72.dp))
                }
            }
        }
    }
}

/* ============================== Pieces ============================== */
@Composable
fun BudgetItemCard(
    icon: ImageVector,
    name: String,
    recurrence: String,
    spent: Float,
    limit: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    val outline = Color.DarkGray //MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
    val percent = (spent / limit).coerceIn(0f, 1f)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, outline),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        onClick = onClick
    ) {
        Column(Modifier.padding(14.dp)) {

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(38.dp)
                        .padding(end = 8.dp)
                )

                Text(
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )

            }

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = recurrence,
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "₱${formatMoney(spent)} / ₱${formatMoney(limit)}",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Spacer(Modifier.height(8.dp))

            BudgetProgressBar(percent = percent)
        }
    }
}

@Composable
fun BudgetProgressBar(percent: Float) {
    val p = percent.coerceIn(0f, 1f)
    val barBg = Color(0xFFFDF6CF)   // light yellow
    val barFill = Color(0xFFF6CF74) // warm yellow

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(barBg)
    ) {
        val minFill = 36.dp
        val fillWidth = max(minFill, maxWidth * p)

        // Filled part
        Box(
            modifier = Modifier
                .width(fillWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(barFill)
        ) {

            Text(
                text = "${(p * 100).toInt()}%",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = PlusJakartaSans),
                color = Color.White,
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 8.dp)
            )
        }
    }
}

@Composable
private fun CreateBudgetCTA(
    onClick: () -> Unit,
    dashColor: Color = Blue, //MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
    corner: Dp = 14.dp
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(64.dp)
            .clip(RoundedCornerShape(corner))
            .drawBehind {
                val stroke = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 12f), 0f)
                )
                drawRoundRect(
                    color = dashColor,
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(corner.toPx(), corner.toPx()),
                    style = stroke
                )
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "+",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans),
                color = Blue //MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = "Create Budget",
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans),
                color = Blue //MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

/* ============================== Utils ============================== */

private fun formatMoney(value: Float): String {
    return "%, .0f".format(value).replace(" ", "")
}