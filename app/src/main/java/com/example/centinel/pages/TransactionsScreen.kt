package com.example.centinel.pages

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
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Divider
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.example.centinel.ui.theme.GreenIncome
import com.example.centinel.ui.theme.GreenIncomeAmount
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedExpense
import com.example.centinel.ui.theme.RedExpenseAmount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onOpenTransaction: () -> Unit = {}
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    Scaffold(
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
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp), // gap below the app bar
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

                    SectionTitle("All Transactions")

                    DayHeader(title = "Today", date = "17 September 2025")

                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "GCash",
                        title = "Coffee",
                        amountText = "- ₱105",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )
                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "Business",
                        title = "Oil Change",
                        amountText = "- ₱50,000",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))

                    DayHeader(title = "Yesterday", date = "16 September 2025")

                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "GCash",
                        title = "Stuff’d",
                        amountText = "- ₱275",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )
                    TransactionCard(
                        accent = GreenIncome,
                        labelTop = "Business",
                        title = "Food Sales",
                        amountText = "+ ₱120,000",
                        isPositive = true,
                        onClick = onOpenTransaction
                    )
                    TransactionCard(
                        accent = GreenIncome,
                        labelTop = "Payroll",
                        title = "Semi-monthly Pay",
                        amountText = "+ ₱15,000",
                        isPositive = true,
                        onClick = onOpenTransaction
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))

                    DayHeader(title = "Monday", date = "15 September 2025")

                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "Cash",
                        title = "Groceries",
                        amountText = "- ₱1,280",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )
                    TransactionCard(
                        accent = GreenIncome,
                        labelTop = "Business",
                        title = "Freelance Payment",
                        amountText = "+ ₱8,500",
                        isPositive = true,
                        onClick = onOpenTransaction
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))

                    DayHeader(title = "Sunday", date = "14 September 2025")

                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "GCash",
                        title = "Grab Ride",
                        amountText = "- ₱215",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )
                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "Payroll",
                        title = "Electricity Bill",
                        amountText = "- ₱3,420",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))

                    DayHeader(title = "Saturday", date = "13 September 2025")

                    TransactionCard(
                        accent = GreenIncome,
                        labelTop = "Savings",
                        title = "Interest Earned",
                        amountText = "+ ₱145",
                        isPositive = true,
                        onClick = onOpenTransaction
                    )
                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "Business",
                        title = "Office Supplies",
                        amountText = "- ₱980",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))

                    DayHeader(title = "Friday", date = "12 September 2025")

                    TransactionCard(
                        accent = RedExpense,
                        labelTop = "Cash",
                        title = "Rent",
                        amountText = "- ₱12,000",
                        isPositive = false,
                        onClick = onOpenTransaction
                    )
                    TransactionCard(
                        accent = GreenIncome,
                        labelTop = "Payroll",
                        title = "Reimbursement",
                        amountText = "+ ₱2,150",
                        isPositive = true,
                        onClick = onOpenTransaction
                    )

                    Spacer(Modifier.height(72.dp))
                }
            }
        }
    }
}

@Composable
fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge.copy(
            fontFamily = PlusJakartaSans,
            fontWeight = FontWeight.Bold
        ),
        color = MaterialTheme.colorScheme.onSurface,
        modifier = modifier
    )
}

@Composable
fun DayHeader(title: String, date: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Bold
            ),
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = date,
            style = MaterialTheme.typography.labelLarge.copy(
                fontFamily = PlusJakartaSans,
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
fun TransactionCard(
    accent: Color,
    labelTop: String,
    title: String,
    amountText: String,
    isPositive: Boolean,
    onClick: () -> Unit = {}
) {
    val outline = Color.DarkGray
    val amountColor = if (isPositive) GreenIncomeAmount else RedExpenseAmount
    val corner = 14.dp

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        border = BorderStroke(1.dp, outline),
        color = MaterialTheme.colorScheme.surface,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(12.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = corner,
                            bottomStart = corner,
                            topEnd = 0.dp,
                            bottomEnd = 0.dp
                        )
                    )
                    .background(accent)
            )

            Spacer(Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) {
                Text(
                    text = labelTop,
                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = PlusJakartaSans),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = amountText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold
                ),
                color = amountColor,
                modifier = Modifier.padding(end = 12.dp, top = 12.dp, bottom = 12.dp)
            )
        }
    }
}