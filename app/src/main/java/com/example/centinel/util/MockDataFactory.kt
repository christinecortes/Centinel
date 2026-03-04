package com.example.centinel.util

import com.example.centinel.data.NotificationStatus
import com.example.centinel.data.Recurrence
import com.example.centinel.data.Status
import com.example.centinel.data.Theme
import com.example.centinel.data.TransactionType
import java.math.BigDecimal
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import com.example.centinel.data.local.entity.Budget
import com.example.centinel.data.local.entity.Category
import com.example.centinel.data.local.entity.Notification
import com.example.centinel.data.local.entity.NotificationType
import com.example.centinel.data.local.entity.Reminder
import com.example.centinel.data.local.entity.SecuritySettings
import com.example.centinel.data.local.entity.Streak
import com.example.centinel.data.local.entity.Template
import com.example.centinel.data.local.entity.Transaction
import com.example.centinel.data.local.entity.UserAccount
import com.example.centinel.data.local.entity.UserPreference
import com.example.centinel.data.local.entity.Wallet

object MockDataFactory {

    val now: LocalDateTime = LocalDateTime.now()
    private const val USER_ID = "CentinelUser"

    fun mockUserAccount() = UserAccount(
        userId = USER_ID,
        email = "test@centinel.app",
        passwordHash = "hashed_password",
        status = Status.ACTIVE,
        createdAt = LocalDateTime.now()
    )

    fun mockUserPreference() = UserPreference(
        userId = USER_ID,
        theme = Theme.SYSTEM,
        defaultWalletId = null,
        currency = "PHP",
        nickname = "Anon"
    )

    fun mockSecuritySettings() = SecuritySettings(
        userId = USER_ID,
        pinEnabled = false,
        pinCode = null,
        biometricEnabled = false
    )

    fun mockWallet(
        name: String = "Cash",
        balance: BigDecimal = BigDecimal("10000.00"),
        currency: String = "PHP"
    ) = Wallet(
        walletId = IdGenerator.generateLongId(),
        userId = USER_ID,
        name = name,
        initialBalance = balance,
        currency = currency,
        createdAt = now,
        updatedAt = now
    )

    fun mockWallets() = listOf(
        mockWallet("Cash", BigDecimal("1000.00")),
        mockWallet("GCash", BigDecimal("8500.50")),
        mockWallet("Savings", BigDecimal("35000.00")),
        mockWallet("Payroll", BigDecimal("0.00"))
    )

    fun mockCategory(
        name: String,
        iconKey: String,
        type: TransactionType,
        isDefault: Boolean = true
    ) = Category(
        categoryId = IdGenerator.generateLongId(),
        userId = USER_ID,
        name = name,
        transactionType = type,
        icon = iconKey,
        isDefault = isDefault,
        updatedAt = now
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
        DefaultCategorySeed("Coffee", "coffee", TransactionType.EXPENSE),
        DefaultCategorySeed("Groceries", "groceries", TransactionType.EXPENSE),
        DefaultCategorySeed("Dining Out", "dining", TransactionType.EXPENSE),
        DefaultCategorySeed("Rent", "rent", TransactionType.EXPENSE),
        DefaultCategorySeed("Utilities", "utilities", TransactionType.EXPENSE),
        DefaultCategorySeed("Transport", "transport", TransactionType.EXPENSE),
        DefaultCategorySeed("Fitness", "fitness", TransactionType.EXPENSE),
        DefaultCategorySeed("Subscriptions", "subscriptions", TransactionType.EXPENSE),
        DefaultCategorySeed("Adjustment", "balanceadjustment", TransactionType.EXPENSE),

        // Income
        DefaultCategorySeed("Salary", "salary", TransactionType.INCOME),
        DefaultCategorySeed("Business", "business", TransactionType.INCOME),
        DefaultCategorySeed("Adjustment", "balanceadjustment", TransactionType.INCOME),

        // Misc
        DefaultCategorySeed("Transfer", "transfer", TransactionType.TRANSFER),
        DefaultCategorySeed("Donations", "donation", TransactionType.EXPENSE),
        DefaultCategorySeed("Other", "other", TransactionType.EXPENSE)
    )

    fun mockTransactions(): List<Transaction> = listOf(

        // EXPENSE
        Transaction(
            transactionId = IdGenerator.generateLongId(),
            userId = USER_ID,
            walletId = 1L,
            targetWalletId = null,
            dateTime = LocalDateTime.now().minusHours(3),
            name = "Lunch at Stuff'd",
            amount = BigDecimal("275.00"),
            transactionType = TransactionType.EXPENSE,
            note = "This is an example expense transaction",
            categoryId = 3L,
            transferFee = null,
            priceImage = null,
            updatedAt = now
        ),

        // EXPENSE
        Transaction(
            transactionId = IdGenerator.generateLongId(),
            userId = USER_ID,
            walletId = 3L,
            targetWalletId = null,
            dateTime = LocalDateTime.now().minusHours(1),
            name = "Rent Payment",
            amount = BigDecimal("11000.00"),
            transactionType = TransactionType.EXPENSE,
            note = "This is an example expense transaction",
            categoryId = 4L,
            transferFee = null,
            priceImage = null,
            updatedAt = now
        ),

        // INCOME
        Transaction(
            transactionId = IdGenerator.generateLongId(),
            userId = USER_ID,
            walletId = 4L,
            targetWalletId = null,
            dateTime = LocalDateTime.now().minusDays(1),
            name = "Salary",
            amount = BigDecimal("25000.00"),
            transactionType = TransactionType.INCOME,
            note = "This is an example income transaction",
            categoryId = 9L,
            transferFee = null,
            priceImage = null,
            updatedAt = now
        ),

        // TRANSFER
        Transaction(
            transactionId = IdGenerator.generateLongId(),
            userId = USER_ID,
            walletId = 2L,
            targetWalletId = 3L,
            dateTime = LocalDateTime.now().minusDays(2),
            name = "Transfer to Savings",
            amount = BigDecimal("3000.00"),
            transactionType = TransactionType.TRANSFER,
            note = "This is an example transfer transaction",
            categoryId = null,
            transferFee = BigDecimal("15"),
            priceImage = null,
            updatedAt = now
        )
    )

    fun mockBudget() = Budget(
        budgetId = IdGenerator.generateLongId(),
        userId = USER_ID,
        categoryId = 3L,
        name = "Monthly Dine Out",
        amountLimit = BigDecimal("2000.00"),
        note = "This is an example budget entry",
        startDate = LocalDate.now().withDayOfMonth(1),
        endDate = null,
        recurrence = Recurrence.MONTHLY,
        updatedAt = now
    )

    fun mockTemplate() = Template(
        templateId = IdGenerator.generateLongId(),
        userId = USER_ID,
        templateName = "Daily Coffee",
        transactionName = "Coffee",
        amount = BigDecimal("120.00"),
        walletId = 1L,
        targetWalletId = null,
        transactionType = TransactionType.EXPENSE,
        categoryId = 1L,
        note = "This is an example template for transaction",
        transferFee = null,
        updatedAt = now
    )

    fun mockReminder() = Reminder(
        userId = USER_ID,
        isActive = true,
        time = LocalTime.of(20, 0),
        daysOfWeek = listOf(
            DayOfWeek.MONDAY,
            DayOfWeek.WEDNESDAY,
            DayOfWeek.FRIDAY
        ),
        updatedAt = now
    )

    fun mockNotificationType() = NotificationType(
        notificationTypeId = 1,
        name = "Budget Alert",
        description = "Triggered when budget exceeds limit"
    )

    fun mockNotification() = Notification(
        notificationId = IdGenerator.generateLongId(),
        userId = USER_ID,
        notificationTypeId = 1,
        title = "Budget Warning",
        message = "You are nearing your food budget",
        triggeredAt = LocalDateTime.now(),
        status = NotificationStatus.UNREAD,
        createdAt = now,
        updatedAt = now
    )

    fun mockStreak() = Streak(
        userId = USER_ID,
        currentStreak = 0,
        longestStreak = 12,
        lastLoggedDate = LocalDate.now().minusDays(1)
    )
}