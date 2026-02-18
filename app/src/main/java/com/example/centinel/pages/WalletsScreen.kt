package com.example.centinel.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.model.entity.Wallet
import com.example.centinel.model.view.WalletDetailsView
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.BlueWallet
import com.example.centinel.ui.theme.DarkBlue
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.WalletState
import com.example.centinel.viewmodel.WalletViewModel
import java.math.BigDecimal
import java.text.DecimalFormat

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletsScreen(
    onBack: () -> Unit,
    onCreateWallet: () -> Unit,
    onOpenWallet: (Long) -> Unit,
    viewModel: WalletViewModel = hiltViewModel()
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val state by viewModel.state.collectAsState()

    val wallets = state.wallets

    var walletToDelete by remember { mutableStateOf<WalletDetailsView?>(null) }

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("", style = MaterialTheme.typography.headlineLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }

                    //var search by rememberSaveable { mutableStateOf("") }

                    SearchWithExternalFilter(
                        query = state.searchQuery,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onFilterClick = { /* TODO: open filter bottom sheet / dialog */ },
                        modifier = Modifier,
                        startPadding = 58.dp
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
                    .padding(top = 8.dp),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 8.dp
            ) {
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Spacer(Modifier.height(24.dp))
                        SectionTitle("All Wallets")
                    }

                    items(
                        items = wallets,
                        key = { it.walletId }
                    ) { wallet ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                walletToDelete = wallet
                            }
                        ) {
                            WalletCard(
                                name = wallet.name,
                                balance = formatMoney(wallet.balance),
                                onClick = {
                                    onOpenWallet(wallet.walletId)
                                }
                            )
                        }
                    }

                    item {
                        CreateBoxCTA(
                            label = "Create Wallet",
                            onClick = onCreateWallet
                        )
                        Spacer(Modifier.height(72.dp))
                    }
                }

                walletToDelete?.let { wallet ->
                    SimpleConfirmDeleteDialog(
                        title = "Do you want to delete this wallet?",
                        message = "Transactions and templates associated with this wallet will also be removed. This action cannot be undone.",
                        onConfirm = {
                            viewModel.deleteWallet(wallet.walletId)
                            walletToDelete = null
                        },
                        onDismiss = {
                            walletToDelete = null
                        }
                    )
                }
            }
        }
    }
}

fun formatMoney(amount: BigDecimal?): String {
    val safeAmount = amount ?: BigDecimal.ZERO
    val formatter = DecimalFormat("#,##0.00")
    return formatter.format(safeAmount)
}

@Composable
fun WalletCard(
    name: String,
    balance: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    cardHeight: Dp = 64.dp
) {
    val outline = Color.DarkGray
    val accentBlue = BlueWallet
    val corner = 14.dp

    Surface(
        modifier = modifier.fillMaxWidth(),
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
                .height(cardHeight),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(12.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = corner, bottomStart = corner,
                            topEnd = 0.dp, bottomEnd = 0.dp
                        )
                    )
                    .background(accentBlue)
            )

            Spacer(Modifier.width(10.dp))

            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 16.dp)
                    .padding(end = 12.dp)
            )

            Text(
                text = "₱$balance",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold
                ),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(end = 12.dp, top = 12.dp, bottom = 12.dp)
            )
        }
    }
}