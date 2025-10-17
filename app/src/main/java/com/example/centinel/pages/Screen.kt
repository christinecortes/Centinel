package com.example.centinel.pages

//sealed class Screen(
//    val screen: String,
//    val showBottomBar: Boolean = true,
//    val showFab: Boolean = false
//) {
//    data object Home : Screen("home", showFab = true)
//    data object Transactions : Screen("transactions", showFab = true)
//    data object Budgets : Screen("budgets", showFab = true)
//    data object Settings : Screen("settings", showFab = true)
//    data object CreateTransaction : Screen("createTransaction", showBottomBar = false)
//    data object Wallets : Screen("wallets", showBottomBar = false)
//}

sealed class Screen(
    val screen: String
) {
    data object Home : Screen("home")
    data object Transactions : Screen("transactions")
    data object Budgets : Screen("budgets")
    data object Settings : Screen("settings")
    data object CreateTransaction : Screen("createTransaction")
    data object Wallets : Screen("wallets")
    data object CreateWallet : Screen("createWallet")
    data object WalletTransactions : Screen("walletTransactions")
    data object UpdateWallet : Screen("updateWallet")
    data object UpdateTransaction : Screen("updateTransaction")
    data object CreateBudget : Screen("createBudget")
    data object UpdateBudget : Screen("updateBudget")
    data object BudgetTransactions : Screen("budgetTransactions")
    data object Templates : Screen("templates")
    data object CreateTemplate : Screen("createTemplate")
    data object UpdateTemplate : Screen("updateTemplate")
}