package com.example.centinel.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.centinel.ui.theme.PlusJakartaSans

data class CategoryUi(
    val id: Int,
    val icon: ImageVector,
    val name: String,
    val isExpense: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    onCreateCategory: () -> Unit,
    onOpenCategory: (String) -> Unit = {}
) {
    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    //mock data for now
    val categories = remember {
        mutableStateListOf(
            CategoryUi(1, Icons.Outlined.LocalMall, "Clothes", true),
            CategoryUi(2, Icons.Outlined.Restaurant, "Food", true),
            CategoryUi(3, Icons.Outlined.Category, "Groceries", true),
            CategoryUi(4, Icons.Outlined.Home, "Rent", true),
            CategoryUi(5, Icons.Outlined.Flight, "Travel", true),
            CategoryUi(6, Icons.Outlined.LocalOffer, "Wants", true),
            CategoryUi(7, Icons.Outlined.Category, "Salary", false),
            CategoryUi(8, Icons.Outlined.DirectionsCar, "Side Hustle", false)
        )
    }

    var isExpense by remember { mutableStateOf(true) }

    var categoryToDelete by remember { mutableStateOf<CategoryUi?>(null) }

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
                LazyColumn(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {

                    item {
                        Spacer(Modifier.height(24.dp))
                        SectionTitle("All Categories")
                    }

                    item {
                        CategoryType(
                            isExpense = isExpense,
                            onSelectExpense = { isExpense = true },
                            onSelectIncome = { isExpense = false },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    items(
                        items = categories.filter { it.isExpense == isExpense },
                        key = { it.id }
                    ) { category ->

                        SwipeToDeleteCard(
                            onRequestDelete = {
                                categoryToDelete = category
                            }
                        ) {
                            CategoryCard(
                                icon = category.icon,
                                name = category.name
                            ) {
                                onOpenCategory(category.name)
                            }
                        }
                    }

                    item {
                        CreateBoxCTA(
                            label = "Create Category",
                            onClick = onCreateCategory
                        )
                        Spacer(Modifier.height(72.dp))
                    }
                }

                categoryToDelete?.let { category ->
                    SimpleConfirmDeleteDialog(
                        title = "Do you want to delete this category?",
                        message = "This action cannot be undone. Transactions using this category will be moved to 'Other'.",
                        onConfirm = {
                            categories.remove(category)
                            categoryToDelete = null
                        },
                        onDismiss = {
                            categoryToDelete = null
                        }
                    )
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