package com.example.centinel.pages

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.example.centinel.ui.theme.Blue
import com.example.centinel.ui.theme.PlusJakartaSans
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.max
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.centinel.model.view.BudgetDetailsView
import com.example.centinel.ui.theme.GrayBarBg
import com.example.centinel.ui.theme.PastelPurpleBar
import com.example.centinel.util.CategoryIconMapper
import com.example.centinel.viewmodel.BudgetViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetsScreen(
    onCreateBudget: () -> Unit,
    onOpenBudget: (Long) -> Unit,
    viewModel: BudgetViewModel = hiltViewModel()
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val state by viewModel.state.collectAsState()

    var budgetToDelete by remember { mutableStateOf<BudgetDetailsView?>(null) }
    var search by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) {
        viewModel.observeCategories()
    }

    LaunchedEffect(state.budgets) {
        viewModel.refreshAllBudgetProgress()
    }

//    // Drafts search filter
//    val budgets = state.budgets.filter {
//        it.budgetName.contains(search, ignoreCase = true)
//    }

    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("", style = MaterialTheme.typography.headlineLarge) },
                navigationIcon = {

                  //  var search by rememberSaveable { mutableStateOf("") }

                    SearchWithExternalFilter(
                        query = state.searchQuery,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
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
                    .padding(top = 8.dp),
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
                        SectionTitle("All Budgets")
                    }

                    items(
                        items = state.budgets,
                        key = { it.budgetId }
                    ) { budget ->

                        val progress = state.budgetProgress[budget.budgetId]

                        SwipeToDeleteCard(
                            onRequestDelete = { budgetToDelete = budget }
                        ) {
                            BudgetItemCard(
                                icon = CategoryIconMapper.fromKey(budget.categoryIcon),
                                name = budget.budgetName,
                                recurrence = budget.recurrence.name,
                                spent = progress?.spent?.toFloat() ?: 0f,
                                limit = budget.amountLimit.toFloat(),
                                onClick = {
                                    onOpenBudget(budget.budgetId)
                                }
                            )
                        }
                    }

                    item {
                        CreateBoxCTA(
                            label = "Create Budget",
                            onClick = onCreateBudget
                        )
                    }

                    item {
                        Spacer(Modifier.height(72.dp))
                    }

                }

                budgetToDelete?.let { budget ->
                    SimpleConfirmDeleteDialog(
                        title = "Do you want to delete this budget?",
                        message = "This action cannot be undone. Transactions associated with this budget will not be affected.",
                        onConfirm = {
                            viewModel.deleteBudget(budget.budgetId)
                            budgetToDelete = null
                        },
                        onDismiss = {
                            budgetToDelete = null
                        }
                    )
                }
            }
        }
    }
}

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
    val outline = Color.DarkGray
    val percent = if (limit > 0f) spent / limit else 0f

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
    val barBg = GrayBarBg

    val displayPercent = (percent * 100).toInt()
    val clamped = percent.coerceIn(0f, 1f)   // for width only

    val isOverspent = percent > 1f
    val barFill = if (isOverspent) Color.Red else PastelPurpleBar

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(barBg)
    ) {
        val minFill = 36.dp
        val fillWidth = max(minFill, maxWidth * clamped)

        // Filled part
        Box(
            modifier = Modifier
                .width(fillWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(999.dp))
                .background(barFill)
        ) {

            Text(
                text = "$displayPercent%",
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
fun CreateBoxCTA(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dashColor: Color = Blue,
    textColor: Color = Blue,
    corner: Dp = 14.dp,
    height: Dp = 64.dp
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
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
            Icon(
                imageVector = Icons.Outlined.Add,
                contentDescription = "Create",
                tint = textColor
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans),
                color = textColor
            )
        }
    }
}

@Composable
fun SearchWithExternalFilter(
    query: String,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier,
    startPadding: Dp = 16.dp
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = startPadding, end = 16.dp, top = 0.dp, bottom = 0.dp),
        verticalAlignment = Alignment.CenterVertically
    )  {
        SearchPill(
            query = query,
            onQueryChange = onQueryChange,
            modifier = Modifier.weight(1f)
        )
        Spacer(Modifier.width(10.dp))
        // Filter function (pending feature)
//        IconButton(onClick = onFilterClick) {
//            Icon(Icons.Outlined.Tune, contentDescription = "Filter")
//        }
    }
}

@Composable
fun SearchPill(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String = "Search",
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(28.dp)
    val borderColor = Color.Gray
    val textColor = MaterialTheme.colorScheme.onSurface
    val hintColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 0.dp, vertical = 0.dp)
            .height(46.dp),
        shape = shape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Outlined.Search, contentDescription = null, tint = textColor)
            Spacer(Modifier.width(10.dp))
            BasicTextField(
                value = query,
                onValueChange = onQueryChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(
                    fontFamily = PlusJakartaSans,
                    color = textColor
                ),
                cursorBrush = SolidColor(textColor),
                modifier = Modifier.fillMaxWidth(),
                decorationBox = { inner ->
                    if (query.isEmpty()) {
                        Text(
                            placeholder,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = PlusJakartaSans,
                                color = hintColor
                            )
                        )
                    }
                    inner()
                }
            )
        }
    }
}