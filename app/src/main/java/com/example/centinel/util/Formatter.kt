package com.example.centinel.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.centinel.model.TransactionType
import com.example.centinel.ui.theme.GreenIncome
import com.example.centinel.ui.theme.RedExpense
import com.example.centinel.ui.theme.YellowTransfer
import java.math.BigDecimal
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

object Formatter {

    private val dayFormatter =
        DateTimeFormatter.ofPattern("EEEE")

    private val fullDateFormatter =
        DateTimeFormatter.ofPattern("MMMM d, yyyy")

    fun dayName(date: LocalDate): String {
        val today = LocalDate.now()
        val yesterday = today.minusDays(1)

        return when (date) {
            today -> "Today"
            yesterday -> "Yesterday"
            else -> date.format(dayFormatter)
        }
    }

    fun fullDate(date: LocalDate): String =
        date.format(fullDateFormatter)

    fun fullDate(date: LocalDateTime): String =
        date.format(fullDateFormatter)

    fun money(amount: BigDecimal): String =
        NumberFormat
            .getCurrencyInstance(Locale("en", "PH"))
            .format(amount)

    fun formatCurrency(value: BigDecimal, currencySymbol: String = "₱"): String {
        val formatter = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return "$currencySymbol ${formatter.format(value)}"
    }
    @Composable
    fun accent(type: TransactionType): Color {
        return when (type) {
            TransactionType.EXPENSE -> RedExpense
            TransactionType.INCOME -> GreenIncome
            TransactionType.TRANSFER -> YellowTransfer
        }
    }
}