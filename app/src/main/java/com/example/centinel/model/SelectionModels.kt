package com.example.centinel.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import java.math.BigDecimal

data class CategorySelectUi(
    val id: Long,
    val name: String,
    val transactionType: TransactionType,
    val icon: ImageVector
)

data class WalletSelectUi(
    val id: Long,
    val name: String
)

data class RecurrenceSelectUi(
    val value: Recurrence,
    val label: String
)

data class DropdownOption(
    val id: Long,
    val label: String
)

data class BudgetProgressUi(
    val spent: BigDecimal,
    val percent: Float,
    val isOverspent: Boolean
)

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