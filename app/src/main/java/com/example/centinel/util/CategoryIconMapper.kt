package com.example.centinel.util

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

object CategoryIconMapper {

    fun fromKey(key: String?): ImageVector {
        return when (key) {
            "cart" -> Icons.Outlined.ShoppingCart
            "food" -> Icons.Outlined.Restaurant
            "coffee" -> Icons.Outlined.Coffee
            "groceries" -> Icons.Outlined.LocalGroceryStore
            "dining" -> Icons.Outlined.DinnerDining
            "home" -> Icons.Outlined.Home
            "rent" -> Icons.Outlined.Apartment
            "utilities" -> Icons.Outlined.Lightbulb
            "internet" -> Icons.Outlined.Wifi
            "water" -> Icons.Outlined.WaterDrop
            "insurance" -> Icons.Outlined.Policy
            "transport" -> Icons.Outlined.DirectionsCar
            "fuel" -> Icons.Outlined.LocalGasStation
            "commute" -> Icons.Outlined.Train
            "travel" -> Icons.Outlined.Flight
            "health" -> Icons.Outlined.MedicalServices
            "fitness" -> Icons.Outlined.FitnessCenter
            "beauty" -> Icons.Outlined.ContentCut
            "family" -> Icons.Outlined.ChildCare
            "entertainment" -> Icons.Outlined.Movie
            "music" -> Icons.Outlined.MusicNote
            "games" -> Icons.Outlined.SportsEsports
            "subscriptions" -> Icons.Outlined.Subscriptions
            "salary" -> Icons.Outlined.Payments
            "business" -> Icons.Outlined.Store
            "savings" -> Icons.Outlined.Savings
            "investment" -> Icons.Outlined.TrendingUp
            "bank" -> Icons.Outlined.AccountBalance
            "creditcard" -> Icons.Outlined.CreditCard
            "loan" -> Icons.Outlined.RequestQuote
            "transfer" -> Icons.Outlined.SyncAlt
            "gift" -> Icons.Outlined.CardGiftcard
            "education" -> Icons.Outlined.School
            "donation" -> Icons.Outlined.VolunteerActivism
            "balanceadjustment" -> Icons.Outlined.AccountBalanceWallet
            "other" -> Icons.Outlined.LocalOffer
            else -> Icons.Outlined.Category
        }
    }
}