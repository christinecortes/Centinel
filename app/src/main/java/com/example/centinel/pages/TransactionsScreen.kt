package com.example.centinel.pages

import android.R.attr.type
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxState
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.window.Dialog
import com.example.centinel.model.TransactionType
import com.example.centinel.ui.theme.GreenIncome
import com.example.centinel.ui.theme.GreenIncomeAmount
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedExpense
import com.example.centinel.ui.theme.RedExpenseAmount
import com.example.centinel.ui.theme.YellowTransfer
import com.example.centinel.ui.theme.YellowTransferAmount

data class TransactionUi(
    val id: Int,
    val accent: Color,
    val labelTop: String,
    val title: String,
    val amount: Float,
    val type: TransactionType
)


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(
    onOpenTransaction: () -> Unit = {}
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    var showConfirm by remember { mutableStateOf(false) }

    val transactions = remember {
        mutableStateListOf(
            TransactionUi(1, RedExpense, "GCash", "Coffee", 105f, TransactionType.EXPENSE),
            TransactionUi(2, GreenIncome, "Salary", "Allowance", 5000f, TransactionType.INCOME),
            TransactionUi(3, YellowTransfer, "Transfer", "Payroll to GCash", 10000f, TransactionType.TRANSFER),
            TransactionUi(4, YellowTransfer, "Transfer", "GCash to Cash", 2000f, TransactionType.TRANSFER),
            TransactionUi(5, RedExpense, "GCash", "Lunch", 280f, TransactionType.EXPENSE),
            TransactionUi(6, RedExpense, "Cash", "Jeepney Fare", 40f, TransactionType.EXPENSE),
            TransactionUi(7, RedExpense, "GCash", "Spotify Subscription", 149f, TransactionType.EXPENSE),
            TransactionUi(8, GreenIncome, "Freelance", "Website Project", 8500f, TransactionType.INCOME),
            TransactionUi(9, RedExpense, "Card", "Groceries", 1350f, TransactionType.EXPENSE),
            TransactionUi(10, YellowTransfer, "Transfer", "Savings Deposit", 3000f, TransactionType.TRANSFER),
            TransactionUi(11, RedExpense, "GCash", "Milk Tea", 120f, TransactionType.EXPENSE),
            TransactionUi(12, GreenIncome, "Side Hustle", "Photo Editing", 1800f, TransactionType.INCOME),
            TransactionUi(13, RedExpense, "Card", "Electric Bill", 2100f, TransactionType.EXPENSE),
            TransactionUi(14, YellowTransfer, "Transfer", "GCash to Bank", 5000f, TransactionType.TRANSFER)
        )
    }

    var transactionToDelete by remember { mutableStateOf<TransactionUi?>(null) }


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

                LazyColumn(
                    modifier = Modifier
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {

                    item {
                        Spacer(Modifier.height(24.dp))
                        SectionTitle("All Transactions")
                    }
                    items(
                        items = transactions,
                        key = { it.id }
                    ) { transaction ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                transactionToDelete = transaction
                            }
                        ) {
                            TransactionCard(
                                accent = transaction.accent,
                                labelTop = transaction.labelTop,
                                title = transaction.title,
                                amount = transaction.amount,
                                type = transaction.type,
                                onClick = onOpenTransaction
                            )
                        }
                    }
                    item {
                        Spacer(Modifier.height(72.dp))
                    }
                }

                transactionToDelete?.let { transaction ->
                        SimpleConfirmDeleteDialog(
                            onConfirm = {
                                transactions.remove(transaction)
                                transactionToDelete = null
                            },
                            onDismiss = {
                                transactionToDelete = null
                            }
                        )
                    }
                //divider, dayheader, transactioncard flow sample (pending feature)
////                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))
////
////                    DayHeader(title = "Saturday", date = "13 September 2025")
////
////                    TransactionCard(
////                        accent = GreenIncome,
////                        labelTop = "Savings",
////                        title = "Interest Earned",
////                        amountText = "+ ₱145",
////                        isPositive = true,
////                        onClick = onOpenTransaction
////                    )
////                    TransactionCard(
////                        accent = RedExpense,
////                        labelTop = "Business",
////                        title = "Office Supplies",
////                        amountText = "- ₱980",
////                        isPositive = false,
////                        onClick = onOpenTransaction
////                    )
////
////                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = .25f))
////
////                    DayHeader(title = "Friday", date = "12 September 2025")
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
fun formatMoney(value: Float): String {
    return "%,.0f".format(value)
}

@Composable
fun TransactionCard(
    accent: Color,
    labelTop: String,
    title: String,
    amount: Float,
    type: TransactionType,
    onClick: () -> Unit = {}
) {
    val outline = Color.DarkGray
    val corner = 14.dp

    val (amountColor, formattedAmount) = remember(amount, type) {
        when (type) {
            TransactionType.INCOME ->
                GreenIncomeAmount to "+ ₱${formatMoney(amount)}"

            TransactionType.EXPENSE ->
                RedExpenseAmount to "- ₱${formatMoney(amount)}"

            TransactionType.TRANSFER ->
                YellowTransferAmount to "₱${formatMoney(amount)}"
        }
    }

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

            // Accent strip
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(12.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = corner,
                            bottomStart = corner
                        )
                    )
                    .background(accent)
            )

            Spacer(Modifier.width(10.dp))

            // Labels
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 12.dp)
            ) {
                // Wallet Name
                Text(
                    text = labelTop,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PlusJakartaSans
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Transaction Name
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            // Amount
            Text(
                text = formattedAmount,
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SwipeToDeleteCard(
    onRequestDelete: () -> Unit,
    content: @Composable () -> Unit
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (
                value == SwipeToDismissBoxValue.EndToStart ||
                value == SwipeToDismissBoxValue.StartToEnd
            ) {
                onRequestDelete()
                false
            } else {
                false
            }
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            DeleteSwipeBackground(dismissState)
        }
    ) {
        content()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeleteSwipeBackground(
    dismissState: SwipeToDismissBoxState
) {
    val direction = dismissState.dismissDirection ?: return

    val alignment = if (direction == SwipeToDismissBoxValue.StartToEnd) {
        Alignment.CenterStart
    } else {
        Alignment.CenterEnd
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Red)
            .padding(horizontal = 24.dp),
        contentAlignment = alignment
    ) {
        Icon(
            imageVector = Icons.Default.Delete,
            contentDescription = "Delete transaction",
            tint = Color.White
        )
    }
}

@Composable
fun SimpleConfirmDeleteDialog(
    title: String = "Do you want to delete this transaction?",
    message: String = "This action will remove the transaction and cannot be undone.",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "Confirm",
    cancelText: String = "Cancel",
    cancelContainer: Color = MaterialTheme.colorScheme.surfaceVariant,
    cancelContent: Color = MaterialTheme.colorScheme.onSurface,
    confirmContainer: Color = MaterialTheme.colorScheme.onSurface,
    confirmContent: Color = MaterialTheme.colorScheme.surface
) {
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
                        onClick = onConfirm,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(24.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = confirmContainer,
                            contentColor = confirmContent
                        )
                    ) {
                        Text(
                            confirmText,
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