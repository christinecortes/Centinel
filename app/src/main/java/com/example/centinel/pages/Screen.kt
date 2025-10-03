package com.example.centinel.pages

//sealed class Screen(val screen: String) {
//    object Home: Screen("home_screen")
//    object Transactions: Screen("transactions_screen")
//    object Budgets: Screen("budgets_screen")
//    object Settings: Screen("settings_screen")
//    object CreateTransaction: Screen("create_transaction_screen")
//}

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