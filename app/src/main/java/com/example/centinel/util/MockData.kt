package com.example.centinel.util

import com.example.centinel.model.NotificationStatus
import com.example.centinel.model.Recurrence
import com.example.centinel.model.Status
import com.example.centinel.model.Theme
import com.example.centinel.model.TransactionType
import java.math.BigDecimal
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import com.example.centinel.model.entity.*

object MockDataFactory {
    private const val USER_ID = "CentinelUser"

    fun mockUserAccount() = UserAccount(
        userId = USER_ID,
        email = "test@centinel.app",
        passwordHash = "hashed_password",
        status = Status.ACTIVE,
        createdAt = LocalDateTime.now()
    )

    fun mockUserPreference() = UserPreference(
        preferenceId = 0,
        userId = USER_ID,
        theme = Theme.SYSTEM,
        defaultWalletId = null,
        currency = "PHP",
        nickname = "CJ"
    )

    fun mockSecuritySettings() = SecuritySettings(
        settingsId = 0,
        userId = USER_ID,
        pinEnabled = true,
        pinCode = "1234",
        biometricEnabled = false
    )

    fun mockWallet(
        name: String = "Cash",
        balance: BigDecimal = BigDecimal("2500.00"),
        currency: String = "PHP"
    ) = Wallet(
        walletId = 0,
        userId = USER_ID,
        name = name,
        initialBalance = balance,
        currency = currency,
        createdAt = LocalDateTime.now()
    )

    fun mockWallets() = listOf(
        mockWallet("Cash", BigDecimal("1500.00")),
        mockWallet("GCash", BigDecimal("3200.50")),
        mockWallet("Savings", BigDecimal("10000.00"))
    )

    fun mockCategory(
        name: String,
        iconKey: String,
        type: TransactionType,
        isDefault: Boolean = true
    ) = Category(
        categoryId = 0,
        userId = USER_ID,
        name = name,
        transactionType = type,
        icon = iconKey,
        isDefault = isDefault
    )

    data class DefaultCategorySeed(
        val name: String,
        val iconKey: String,
        val transactionType: TransactionType
    )
    fun mockCategories(): List<Category> =
        DEFAULT_CATEGORIES.map { seed ->
            mockCategory(
                name = seed.name,
                iconKey = seed.iconKey,
                type = seed.transactionType,
                isDefault = false
            )
        }

    val DEFAULT_CATEGORIES = listOf(

        // Shopping and Food
        DefaultCategorySeed("Shopping", "cart", TransactionType.EXPENSE),
        DefaultCategorySeed("Coffee", "coffee", TransactionType.EXPENSE),
        DefaultCategorySeed("Groceries", "groceries", TransactionType.EXPENSE),
        DefaultCategorySeed("Rent", "rent", TransactionType.EXPENSE),
        DefaultCategorySeed("Utilities", "utilities", TransactionType.EXPENSE),
        DefaultCategorySeed("Transport", "transport", TransactionType.EXPENSE),
        DefaultCategorySeed("Travel", "travel", TransactionType.EXPENSE),
        DefaultCategorySeed("Fitness", "fitness", TransactionType.EXPENSE),
        DefaultCategorySeed("Subscriptions", "subscriptions", TransactionType.EXPENSE),

        // Income
        DefaultCategorySeed("Salary", "salary", TransactionType.INCOME),
        DefaultCategorySeed("Business", "business", TransactionType.INCOME),

        // Misc
        DefaultCategorySeed("Transfer", "transfer", TransactionType.TRANSFER),
        DefaultCategorySeed("Donations", "donation", TransactionType.EXPENSE),
        DefaultCategorySeed("Other", "other", TransactionType.EXPENSE)
    )

    fun mockTransactions(
        walletId: Long = 1L,
        targetWalletId: Long = 2L,
        categoryId: Long = 1L
    ): List<Transaction> = listOf(

        // EXPENSE
        Transaction(
            transactionId = 0,
            userId = USER_ID,
            walletId = walletId,
            targetWalletId = null,
            dateTime = LocalDateTime.now().minusHours(3),
            name = "Lunch",
            amount = BigDecimal("150.00"),
            transactionType = TransactionType.EXPENSE,
            note = "Fast food",
            categoryId = categoryId,
            transferFee = null,
            priceImage = null
        ),

        // INCOME
        Transaction(
            transactionId = 0,
            userId = USER_ID,
            walletId = walletId,
            targetWalletId = null,
            dateTime = LocalDateTime.now().minusDays(1),
            name = "Salary",
            amount = BigDecimal("25000.00"),
            transactionType = TransactionType.INCOME,
            note = "Monthly salary",
            categoryId = categoryId,
            transferFee = null,
            priceImage = null
        ),

        // TRANSFER
        Transaction(
            transactionId = 0,
            userId = USER_ID,
            walletId = walletId,
            targetWalletId = targetWalletId,
            dateTime = LocalDateTime.now().minusDays(2),
            name = "Transfer to Savings",
            amount = BigDecimal("5000.00"),
            transactionType = TransactionType.TRANSFER,
            note = "Monthly savings",
            categoryId = null,
            transferFee = BigDecimal("15"),
            priceImage = null
        )
    )

    fun mockBudget(categoryId: Long = 1L) = Budget(
        budgetId = 0,
        userId = USER_ID,
        categoryId = categoryId,
        name = "Monthly Food Budget",
        amountLimit = BigDecimal("5000.00"),
        note = null,
        startDate = LocalDate.now().withDayOfMonth(1),
        endDate = null,
        recurrence = Recurrence.MONTHLY
    )

    fun mockTemplate(walletId: Long = 1L) = Template(
        templateId = 0,
        userId = USER_ID,
        templateName = "Daily Coffee",
        transactionName = "Coffee",
        amount = BigDecimal("120.00"),
        walletId = walletId,
        targetWalletId = null,
        transactionType = TransactionType.EXPENSE,
        categoryId = 1L,
        note = "Morning coffee",
        transferFee = null
    )

    fun mockReminder() = Reminder(
        reminderId = 0,
        userId = USER_ID,
        isActive = true,
        time = LocalTime.of(20, 0),
        daysOfWeek = listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.FRIDAY
        )
    )

    fun mockNotificationType() = NotificationType(
        notificationTypeId = 1,
        name = "Budget Alert",
        description = "Triggered when budget exceeds limit"
    )

    fun mockNotification() = Notification(
        notificationId = 0,
        userId = USER_ID,
        notificationTypeId = 1,
        title = "Budget Warning",
        message = "You are nearing your food budget",
        triggeredAt = LocalDateTime.now(),
        status = NotificationStatus.UNREAD
    )

    fun mockStreak() = Streak(
        streakId = 0,
        userId = USER_ID,
        currentStreak = 5,
        longestStreak = 12,
        lastLoggedDate = LocalDate.now().minusDays(1)
    )
}