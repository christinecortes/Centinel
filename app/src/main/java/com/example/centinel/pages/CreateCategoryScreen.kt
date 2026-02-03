package com.example.centinel.pages

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.centinel.model.Category
import com.example.centinel.ui.theme.PlusJakartaSans
import com.example.centinel.viewmodel.CreateCategoryViewModel

data class CategoryIcon(
    val id: String,
    val icon: ImageVector,
    val label: String
)

val categoryIcons = listOf(

    // Shopping and Food
    CategoryIcon("cart", Icons.Outlined.ShoppingCart, "Shopping"),
    CategoryIcon("food", Icons.Outlined.Restaurant, "Food"),
    CategoryIcon("coffee", Icons.Outlined.Coffee, "Coffee"),
    CategoryIcon("groceries", Icons.Outlined.LocalGroceryStore, "Groceries"),
    CategoryIcon("dining", Icons.Outlined.DinnerDining, "Dining Out"),

    // Home and Utilities
    CategoryIcon("home", Icons.Outlined.Home, "Home"),
    CategoryIcon("rent", Icons.Outlined.Apartment, "Rent"),
    CategoryIcon("utilities", Icons.Outlined.Lightbulb, "Utilities"),
    CategoryIcon("internet", Icons.Outlined.Wifi, "Internet"),
    CategoryIcon("water", Icons.Outlined.WaterDrop, "Water"),
    CategoryIcon("insurance", Icons.Outlined.Policy, "Insurance"),

    // Transport
    CategoryIcon("transport", Icons.Outlined.DirectionsCar, "Transport"),
    CategoryIcon("fuel", Icons.Outlined.LocalGasStation, "Fuel"),
    CategoryIcon("commute", Icons.Outlined.Train, "Commute"),
    CategoryIcon("travel", Icons.Outlined.Flight, "Travel"),

    // Health and Lifestyle
    CategoryIcon("health", Icons.Outlined.MedicalServices, "Health"),
    CategoryIcon("fitness", Icons.Outlined.FitnessCenter, "Fitness"),
    CategoryIcon("beauty", Icons.Outlined.ContentCut, "Personal Care"),
    CategoryIcon("family", Icons.Outlined.ChildCare, "Family"),

    // Entertainment and Leisure
    CategoryIcon("entertainment", Icons.Outlined.Movie, "Entertainment"),
    CategoryIcon("music", Icons.Outlined.MusicNote, "Music"),
    CategoryIcon("games", Icons.Outlined.SportsEsports, "Games"),
    CategoryIcon("subscriptions", Icons.Outlined.Subscriptions, "Subscriptions"),

    // Work and Income
    CategoryIcon("salary", Icons.Outlined.Payments, "Salary"),
    CategoryIcon("freelance", Icons.Outlined.Work, "Freelance"),
    CategoryIcon("business", Icons.Outlined.Store, "Business"),

    // Finance and Savings
    CategoryIcon("savings", Icons.Outlined.Savings, "Savings"),
    CategoryIcon("investment", Icons.Outlined.TrendingUp, "Investment"),
    CategoryIcon("bank", Icons.Outlined.AccountBalance, "Bank"),
    CategoryIcon("creditcard", Icons.Outlined.CreditCard, "Credit Card"),
    CategoryIcon("loan", Icons.Outlined.RequestQuote, "Loan"),

    // Transfers and Misc
    CategoryIcon("transfer", Icons.Outlined.SyncAlt, "Transfer"),
    CategoryIcon("gift", Icons.Outlined.CardGiftcard, "Gift"),
    CategoryIcon("education", Icons.Outlined.School, "Education"),
    CategoryIcon("donation", Icons.Outlined.VolunteerActivism, "Donations"),
    CategoryIcon("other", Icons.Outlined.LocalOffer, "Other")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateCategoryScreen(
    viewModel: CreateCategoryViewModel,
    onBack: () -> Unit,
    onSave: (Category) -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var typeIsExpense by rememberSaveable { mutableStateOf(false) }
    var iconChoice by rememberSaveable { mutableStateOf<String?>(null) }

    var isExpense by rememberSaveable { mutableStateOf(true) }
    var selectedIconId by rememberSaveable { mutableStateOf<String?>(null) }
    var showIconPicker by remember { mutableStateOf(false) }

    val chromeColor = MaterialTheme.colorScheme.surfaceContainer

    val errors = viewModel.validationResult
    val showErrors = viewModel.hasSubmitted

    Scaffold(
        contentWindowInsets = WindowInsets(0,0,0,0),
        containerColor = chromeColor,
        topBar = {
            TopAppBar(
                title = { Text("Create Category", style = MaterialTheme.typography.headlineLarge) },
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

                    TopBoxLabel(label = "Details")

                    var isExpense by remember { mutableStateOf(true) }

                    CategoryType(
                        isExpense = viewModel.isExpense,
                        onSelectExpense = { viewModel.isExpense = true },
                        onSelectIncome  = { viewModel.isExpense = false },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {

                        Box(Modifier.weight(1f)) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                InputCard(
                                    label = "Name",
                                    value = viewModel.name,
                                    onValueChange = { viewModel.name = it },
                                    placeholder = "My Category",
                                )

                                if (showErrors && errors.nameError != null) {
                                    Text(
                                        text = errors.nameError,
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(start = 8.dp, top = 4.dp)
                                    )
                                }
                            }
                        }

                        InputIconCard(
                            label = "Icon",
                            selectedIcon = categoryIcons
                                .find { it.id == viewModel.selectedIconId }
                                ?.icon,
                            onClick = { showIconPicker = true },
                            isEmpty = showErrors && errors.iconError != null,
                            modifier = Modifier.size(70.dp)
                        )

                        if (showIconPicker) {
                            IconPickerDialog(
                                selectedIconId = selectedIconId,
                                onDismiss = { showIconPicker = false },
                                onIconSelected = {
                                    viewModel.selectedIconId = it.id
                                    showIconPicker = false
                                }
                            )
                        }
                    }

                    SaveButton(
                        onClick = {
                            viewModel.onSaveClicked(onSave)
                        }
                    )
                    Spacer(Modifier.height(32.dp))
                }
            }
        }
    }
}

@Composable
fun InputIconCard(
    label: String,
    selectedIcon: ImageVector?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, Color.DarkGray),
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp, 12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = PlusJakartaSans,
                    fontWeight = FontWeight.SemiBold
                )
            )

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = selectedIcon ?: Icons.Outlined.Category,
                    contentDescription = null,
                    tint = if (selectedIcon == null)
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
fun IconPickerDialog(
    selectedIconId: String?,
    onDismiss: () -> Unit,
    onIconSelected: (CategoryIcon) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 4.dp
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Choose an icon",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = PlusJakartaSans,
                        fontWeight = FontWeight.SemiBold
                    )
                )

                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(categoryIcons) { item ->
                        val selected = item.id == selectedIconId

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else
                                MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .size(64.dp)
                                .clickable { onIconSelected(item) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = item.icon,
                                    contentDescription = item.label,
                                    tint = if (selected)
                                        MaterialTheme.colorScheme.primary
                                    else
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InputIconCard(
    label: String,
    selectedIcon: ImageVector?,
    onClick: () -> Unit,
    isEmpty: Boolean = false,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isEmpty)
        MaterialTheme.colorScheme.error
    else
        Color.DarkGray

    OutlinedCard(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .height(70.dp)
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier
                .padding(18.dp, 12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = selectedIcon ?: Icons.Outlined.Category,
                    contentDescription = null,
                    tint = if (selectedIcon == null)
                        MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                    else
                        MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}


