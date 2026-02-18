package com.example.centinel.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import com.example.centinel.model.TransactionType
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.centinel.model.view.TemplateDetailsView
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.GreenIncomeAmount
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.ui.theme.RedExpenseAmount
import com.example.centinel.ui.theme.YellowTransferAmount
import com.example.centinel.util.Formatter
import com.example.centinel.viewmodel.TemplateViewModel
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TemplatesScreen(
    onBack: () -> Unit,
    onCreateTemplate: () -> Unit,
    onOpenTemplate: (Long) -> Unit,
    viewModel: TemplateViewModel = hiltViewModel()
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val state by viewModel.state.collectAsState()

    var templateToDelete by remember { mutableStateOf<TemplateDetailsView?>(null) }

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

                   // var search by rememberSaveable { mutableStateOf("") }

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
                        SectionTitle("All Templates")
                    }

                    items(
                        items = state.templates,
                        key = { it.templateId }
                    ) { template ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                templateToDelete = template
                            }
                        ) {
                            TemplateCard(
                                accent = Formatter.accent(template.transactionType),
                                name = template.templateName,
                                wallet = template.walletName,
                                category = when (template.transactionType) {
                                    TransactionType.TRANSFER -> "Transfer"
                                    else -> template.categoryName ?: "Uncategorized"
                                },

                                amount = template.amount,
                                type = template.transactionType,
                                onClick = {
                                    onOpenTemplate(template.templateId)
                                }
                            )
                        }
                    }

                    item {
                        CreateBoxCTA(
                            label = "Create Template",
                            onClick = onCreateTemplate
                        )
                        Spacer(Modifier.height(72.dp))
                    }
                }

                templateToDelete?.let { template ->
                    SimpleConfirmDeleteDialog(
                        title = "Do you want to delete this template?",
                        message = "This action cannot be undone. Deleting this template will not affect past transactions.",
                        onConfirm = {
                            viewModel.deleteTemplate(template.templateId)
                            templateToDelete = null
                        },
                        onDismiss = {
                            templateToDelete = null
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TemplateCard(
    accent: Color,
    name: String,
    wallet: String,
    category: String,
    amount: BigDecimal,
    type: TransactionType,
    onClick: () -> Unit = {},
    corner: Dp = 14.dp
) {
    val outline = Color.DarkGray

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

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(corner),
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
                            bottomStart = corner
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
                    text = name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = wallet,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = Blue
                )

                Text(
                    text = category,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = PlusJakartaSans
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = amountText,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.Bold
                ),
                color = amountColor,
                modifier = Modifier.padding(end = 12.dp)
            )
        }
    }
}