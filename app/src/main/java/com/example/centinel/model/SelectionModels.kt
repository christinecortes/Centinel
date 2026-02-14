package com.example.centinel.model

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