package com.example.centinel.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.centinel.model.TransactionType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.centinel.ui.theme.GreenIncome
import com.example.centinel.ui.theme.GreenIncomeAmount
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedExpense
import com.example.centinel.ui.theme.RedExpenseAmount
import com.example.centinel.ui.theme.YellowTransferAmount

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletTransactionsScreen(
    onBack: () -> Unit,
    walletName: String = "GCash",
    onUpdateWallet: () -> Unit,
    onOpenTransaction: () -> Unit = {}
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val transactions = remember {
        mutableStateListOf(
            TransactionUi(1, RedExpense, "17 September 2025", "Coffee", 105f, TransactionType.EXPENSE),
            TransactionUi(2, RedExpense, "16 September 2025", "Lunch", 280f, TransactionType.EXPENSE),
            TransactionUi(3, GreenIncome, "15 September 2025", "Salary", 15000f, TransactionType.INCOME),
            TransactionUi(4, YellowTransferAmount, "14 September 2025", "Payroll → GCash", 5000f, TransactionType.TRANSFER),
            TransactionUi(5, RedExpense, "13 September 2025", "Groceries", 1350f, TransactionType.EXPENSE),
            TransactionUi(6, YellowTransferAmount, "12 September 2025", "GCash → Cash", 2000f, TransactionType.TRANSFER),
            TransactionUi(7, GreenIncome, "11 September 2025", "Freelance Payment", 8500f, TransactionType.INCOME),
            TransactionUi(8, RedExpense, "10 September 2025", "Netflix Subscription", 499f, TransactionType.EXPENSE),
            TransactionUi(9, RedExpense, "09 September 2025", "Jeepney Fare", 40f, TransactionType.EXPENSE),
            TransactionUi(10, YellowTransferAmount, "08 September 2025", "Savings Deposit", 3000f, TransactionType.TRANSFER),
            TransactionUi(11, GreenIncome, "07 September 2025", "Side Hustle", 1800f, TransactionType.INCOME),
            TransactionUi(12, RedExpense, "06 September 2025", "Milk Tea", 120f, TransactionType.EXPENSE),
            TransactionUi(13, RedExpense, "05 September 2025", "Electric Bill", 2100f, TransactionType.EXPENSE)
        )
    }

    var transactionToDelete by remember { mutableStateOf<TransactionUi?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Wallet Transactions", style = MaterialTheme.typography.headlineLarge) },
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
            // Rounded sheet
            Surface(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(13.dp)
                ) {

                    item {
                        Spacer(Modifier.height(16.dp))
                        SectionTitle("$walletName History")
                    }

                    items(
                        items = transactions,
                        key = { it.id }
                    ) { tx ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                transactionToDelete = tx
                            }
                        ) {
                            TransactionHistoryCard(
                                accent = tx.accent,
                                date = tx.labelTop,
                                title = tx.title,
                                amount = tx.amount,
                                type = tx.type,
                                onClick = onOpenTransaction
                            )
                        }
                    }

                    item {
                        UpdateCTAButton(
                            text = "Update Wallet",
                            onClick = onUpdateWallet
                        )
                        Spacer(Modifier.height(64.dp))
                    }
                }

                transactionToDelete?.let { tx ->
                    SimpleConfirmDeleteDialog(
                        title = "Do you want to delete this transaction?",
                        message = "This action will remove the transaction and cannot be undone.",
                        onConfirm = {
                            transactions.remove(tx)
                            transactionToDelete = null
                        },
                        onDismiss = {
                            transactionToDelete = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun UpdateCTAButton(
    text: String = "Update",
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Color = GreenIncomeAmount,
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
        border = BorderStroke(1.5.dp, accent),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.Transparent,
            contentColor = accent,
            disabledContentColor = accent.copy(alpha = 0.5f)
        )
    ) {
        Icon(
            imageVector = Icons.Outlined.Edit,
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
fun TransactionHistoryCard(
    accent: Color,
    date: String,
    title: String,
    amount: Float,
    type: TransactionType,
    onClick: () -> Unit = {}
) {
    val amountColor = when (type) {
        TransactionType.INCOME -> GreenIncomeAmount
        TransactionType.EXPENSE -> RedExpenseAmount
        TransactionType.TRANSFER -> YellowTransferAmount
    }

    val amountText = when (type) {
        TransactionType.INCOME -> "+ ₱${formatMoney(amount)}"
        TransactionType.EXPENSE -> "- ₱${formatMoney(amount)}"
        TransactionType.TRANSFER -> "₱${formatMoney(amount)}"
    }

    val corner = 14.dp
    val outline = Color.DarkGray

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
                    .padding(vertical = 14.dp)
            ) {
                Text(
                    text = date,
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