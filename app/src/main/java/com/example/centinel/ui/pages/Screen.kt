package com.example.centinel.ui.pages

import com.example.centinel.data.TransactionType
import com.example.centinel.data.WalletEditOrigin
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen {

    // Authentication
    @Serializable
    data object SignUp : Screen

    @Serializable
    data object SignIn : Screen

    @Serializable
    data object ForgotPassword : Screen

    @Serializable
    data object Lock : Screen

    // Bottom Navigation Tabs
    @Serializable
    data object Home : Screen

    @Serializable
    data object Transactions : Screen

    @Serializable
    data object Budgets : Screen

    @Serializable
    data object Settings : Screen

    // Detail Pages
    // Wallets
    @Serializable
    data object Wallets : Screen

    @Serializable
    data object CreateWallet : Screen

    @Serializable
    data class WalletTransactions(
        val walletId: Long
    ) : Screen

    @Serializable
    data class UpdateWallet(
        val walletId: Long,
        val origin: WalletEditOrigin
    ) : Screen

    // Transactions
    @Serializable
    data object CreateTransaction : Screen

    @Serializable
    data class UpdateTransaction(
        val transactionId: Long
    ) : Screen

    // Budgets
    @Serializable
    data object CreateBudget : Screen

    @Serializable
    data class UpdateBudget(
        val budgetId: Long,
    ) : Screen

    @Serializable
    data class BudgetTransactions(
        val budgetId: Long
    ) : Screen

    // Templates
    @Serializable
    data object Templates : Screen

    @Serializable
    data object CreateTemplate : Screen

    @Serializable
    data class UpdateTemplate(
        val templateId: Long
    ) : Screen

    // Categories
    @Serializable
    data object Categories : Screen

    @Serializable
    data class CreateCategory(
        val type: TransactionType
    ) : Screen

    @Serializable
    data class UpdateCategory(
        val categoryId: Long
    ) : Screen
}