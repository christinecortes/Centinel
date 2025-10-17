package com.example.centinel.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalMall
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Restaurant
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.centinel.ui.theme.PlusJakartaSans

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    onCreateCategory: () -> Unit,
    onOpenCategory: (String) -> Unit = {}
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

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

                    var search by rememberSaveable { mutableStateOf("") }

                    SearchWithExternalFilter(
                        query = search,
                        onQueryChange = { search = it },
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
                Column(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Spacer(Modifier.height(16.dp))

                    SectionTitle("All Categories")

                    var isExpense by remember { mutableStateOf(true) }
                    CategoryType(
                        isExpense = isExpense,
                        onSelectExpense = { isExpense = true },
                        onSelectIncome = { isExpense = false },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (isExpense) {
                        CategoryCard(icon = Icons.Outlined.LocalMall, name = "Clothes") { onOpenCategory("Clothes") }
                        CategoryCard(icon = Icons.Outlined.Restaurant, name = "Food") { onOpenCategory("Food") }
                        CategoryCard(icon = Icons.Outlined.Category, name = "Groceries") { onOpenCategory("Groceries") }
                        CategoryCard(icon = Icons.Outlined.Home, name = "Rent") { onOpenCategory("Rent") }
                        CategoryCard(icon = Icons.Outlined.Flight, name = "Travel") { onOpenCategory("Travel") }
                        CategoryCard(icon = Icons.Outlined.LocalOffer, name = "Wants") { onOpenCategory("Wants") }
                    } else {
                        CategoryCard(icon = Icons.Outlined.Category, name = "Salary") { onOpenCategory("Salary") }
                        CategoryCard(icon = Icons.Outlined.DirectionsCar, name = "Side Hustle") { onOpenCategory("Side Hustle") }
                    }

                    CreateBoxCTA(
                        label = "Create Category",
                        onClick = onCreateCategory
                    )

                    Spacer(Modifier.height(32.dp))
                }
            }

        }
    }
}

@Composable
fun CategoryType(
    isExpense: Boolean,
    onSelectExpense: () -> Unit,
    onSelectIncome: () -> Unit,
    modifier: Modifier = Modifier
) {
    val track = MaterialTheme.colorScheme.surfaceVariant
    val bg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = .35f)
    val shape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier.height(34.dp),
        shape = shape,
        color = bg,
        shadowElevation = 0.dp,
        tonalElevation = 0.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = .25f))
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SegButton(
                text = "Expense",
                selected = isExpense,
                onClick = onSelectExpense,
                modifier = Modifier.weight(1f)
            )
            SegButton(
                text = "Income",
                selected = !isExpense,
                onClick = onSelectIncome,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun SegButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(24.dp)
    val sel = MaterialTheme.colorScheme.surface
    Surface(
        modifier = modifier
            .fillMaxHeight()
            .padding(1.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = if (selected) MaterialTheme.colorScheme.onSurface else Color.Transparent
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontFamily = PlusJakartaSans),
                color = if (selected) sel
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 6.dp)
            )
        }
    }
}

@Composable
fun CategoryCard(
    icon: ImageVector,
    name: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color.DarkGray),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium.copy(fontFamily = PlusJakartaSans),
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(Modifier.weight(1f))
        }
    }
}