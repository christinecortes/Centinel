package com.example.centinel.pages

sealed class Screen(
    val screen: String,
    val showBottomBar: Boolean = true,
    val showFab: Boolean = false
) {
    data object Home : Screen("home", showFab = true)
    data object Transactions : Screen("transactions", showFab = true)
    data object Budgets : Screen("budgets", showFab = true)
    data object Settings : Screen("settings", showFab = true)
    data object CreateTransaction : Screen("createTransaction", showBottomBar = false)
}