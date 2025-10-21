package com.example.centinel.pages

sealed class Screen(
    val screen: String
) {
    // Authentication
    data object SignUp : Screen("signup")
    data object SignIn : Screen("signin")
    data object ForgotPassword : Screen("forgotPassword")
    data object Lock : Screen("lock")

    // Tabs
    data object Home : Screen("home")
    data object Transactions : Screen("transactions")
    data object Budgets : Screen("budgets")
    data object Settings : Screen("settings")

    // Details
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
    data object Categories : Screen("categories")
    data object CreateCategory : Screen("createCategory")
    data object UpdateCategory : Screen("updateCategory")
}