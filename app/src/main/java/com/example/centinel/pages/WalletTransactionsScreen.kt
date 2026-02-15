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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.model.entity.Transaction
import com.example.centinel.ui.theme.GreenIncomeAmount
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedExpenseAmount
import com.example.centinel.ui.theme.YellowTransferAmount
import com.example.centinel.util.Formatter
import com.example.centinel.viewmodel.WalletViewModel
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletTransactionsScreen(
    walletId: Long,
    onBack: () -> Unit,
    onUpdateWallet: () -> Unit,
    onOpenTransaction: (Long) -> Unit,
    viewModel: WalletViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(walletId) {
        viewModel.loadWalletWithTransactions(walletId)
    }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    var transactionToDelete by remember { mutableStateOf<Transaction?>(null) }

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
                        SectionTitle("${state.selectedWallet?.name} History")
                    }

                    items(
                        items = state.transactions,
                        key = { it.transactionId }
                    ) { tx ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                transactionToDelete = tx
                            }
                        ) {
                            TransactionHistoryCard(
                                accent = Formatter.accent(tx.transactionType),
                                date = Formatter.fullDate(tx.dateTime),
                                title = tx.name,
                                amount = tx.amount,
                                type = tx.transactionType,
                                onClick = { onOpenTransaction(tx.transactionId) }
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
                            viewModel.deleteTransaction(tx)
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
    amount: BigDecimal?,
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