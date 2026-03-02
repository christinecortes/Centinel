package com.example.centinel.ui.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.ChildCare
import androidx.compose.material.icons.outlined.Coffee
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.DinnerDining
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.LocalGasStation
import androidx.compose.material.icons.outlined.LocalGroceryStore
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.MedicalServices
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Policy
import androidx.compose.material.icons.outlined.RequestQuote
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material.icons.outlined.Store
import androidx.compose.material.icons.outlined.Subscriptions
import androidx.compose.material.icons.outlined.SyncAlt
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.VolunteerActivism
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material.icons.outlined.Work
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.centinel.data.Recurrence
import com.example.centinel.data.TransactionType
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