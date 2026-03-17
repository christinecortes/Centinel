package com.example.centinel.util

import com.example.centinel.data.*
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
import com.example.centinel.data.repository.interfaces.BudgetRepository
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.data.repository.interfaces.NotificationRepository
import com.example.centinel.data.repository.interfaces.ReminderRepository
import com.example.centinel.data.repository.interfaces.StreakRepository
import com.example.centinel.data.repository.interfaces.TemplateRepository
import com.example.centinel.data.repository.interfaces.TransactionRepository
import com.example.centinel.data.repository.interfaces.UserRepository
import com.example.centinel.data.repository.interfaces.WalletRepository
import kotlinx.coroutines.flow.first
import java.math.BigDecimal
import java.time.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DefaultDataSeeder @Inject constructor(
    private val userRepository: UserRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val templateRepository: TemplateRepository,
    private val reminderRepository: ReminderRepository,
    private val notificationRepository: NotificationRepository,
    private val streakRepository: StreakRepository
) {

    suspend fun seed(uid: String, email: String) {

        val now = LocalDateTime.now()

        // Core User

        userRepository.upsertUser(
            UserAccount(
                userId = uid,
                email = email,
                passwordHash = "firebase_managed",
                status = Status.ACTIVE,
                createdAt = LocalDateTime.now()
            )
        )

        userRepository.upsertPreferences(
            UserPreference(
                userId = uid,
                theme = Theme.SYSTEM,
                defaultWalletId = null,
                currency = "PHP",
                nickname = "Anon"
            )
        )

        userRepository.upsertSecurity(
            SecuritySettings(
                userId = uid,
                pinEnabled = false,
                pinCode = null,
                biometricEnabled = false
            )
        )

//        // Sample Wallets
//
//        val defaultWallets = listOf(
//            "Cash" to "1000.00",
//            "GCash" to "8500.50",
//            "Savings" to "35000.00",
//            "Payroll" to "0.00"
//        )
//
//        defaultWallets.forEach { (name, balance) ->
//            walletRepository.upsertWallet(
//                Wallet(
//                    walletId = IdGenerator.generateLongId(),
//                    userId = uid,
//                    name = name,
//                    initialBalance = BigDecimal(balance),
//                    currency = "PHP",
//                    createdAt = now,
//                    updatedAt = now
//                )
//            )
//        }

        // Default Categories

        data class CategorySeed(
            val name: String,
            val icon: String,
            val type: TransactionType
        )

        val defaultCategories = listOf(
            CategorySeed("Coffee", "coffee", TransactionType.EXPENSE),
            CategorySeed("Groceries", "groceries", TransactionType.EXPENSE),
            CategorySeed("Dining Out", "dining", TransactionType.EXPENSE),
            CategorySeed("Rent", "rent", TransactionType.EXPENSE),
            CategorySeed("Utilities", "utilities", TransactionType.EXPENSE),
            CategorySeed("Transport", "transport", TransactionType.EXPENSE),
            CategorySeed("Fitness", "fitness", TransactionType.EXPENSE),
            CategorySeed("Subscriptions", "subscriptions", TransactionType.EXPENSE),
            CategorySeed("Adjustment", "balanceadjustment", TransactionType.EXPENSE),

            CategorySeed("Salary", "salary", TransactionType.INCOME),
            CategorySeed("Business", "business", TransactionType.INCOME),
            CategorySeed("Adjustment", "balanceadjustment", TransactionType.INCOME),

            CategorySeed("Transfer", "transfer", TransactionType.TRANSFER),
            CategorySeed("Donations", "donation", TransactionType.EXPENSE),
            CategorySeed("Other", "other", TransactionType.EXPENSE)
        )

        defaultCategories.forEach { seed ->
            categoryRepository.upsertCategory(
                Category(
                    categoryId = IdGenerator.generateLongId(),
                    userId = uid,
                    name = seed.name,
                    transactionType = seed.type,
                    icon = seed.icon,
                    isDefault = true,
                    updatedAt = now
                )
            )
        }

//        // Fetch IDs
//
//        val wallets = walletRepository.getWalletsByUser(uid).first()
//        val categories = categoryRepository.getCategoriesByUser(uid).first()
//
//        val walletMap = wallets.associateBy { it.name }
//        val categoryMap = categories.associateBy { it.name }
//
//        // Sample Template
//
//        templateRepository.upsertTemplate(
//            Template(
//                templateId = IdGenerator.generateLongId(),
//                userId = uid,
//                templateName = "Daily Coffee",
//                transactionName = "Coffee",
//                amount = BigDecimal("120.00"),
//                walletId = walletMap["Cash"]!!.walletId,
//                targetWalletId = null,
//                transactionType = TransactionType.EXPENSE,
//                categoryId = categoryMap["Coffee"]!!.categoryId,
//                note = "Example template transaction",
//                transferFee = null,
//                updatedAt = now
//            )
//        )
//
//        // Sample Transactions
//
//        transactionRepository.upsertTransaction(
//            Transaction(
//                transactionId = IdGenerator.generateLongId(),
//                userId = uid,
//                walletId = walletMap["Cash"]!!.walletId,
//                targetWalletId = null,
//                dateTime = LocalDateTime.now().minusHours(3),
//                name = "Lunch at Stuff'd",
//                amount = BigDecimal("275.00"),
//                transactionType = TransactionType.EXPENSE,
//                note = "Example expense transaction",
//                categoryId = categoryMap["Dining Out"]!!.categoryId,
//                transferFee = null,
//                priceImage = null,
//                updatedAt = now
//            )
//        )
//
//        transactionRepository.upsertTransaction(
//            Transaction(
//                transactionId = IdGenerator.generateLongId(),
//                userId = uid,
//                walletId = walletMap["Savings"]!!.walletId,
//                targetWalletId = null,
//                dateTime = LocalDateTime.now().minusHours(1),
//                name = "Rent Payment",
//                amount = BigDecimal("11000.00"),
//                transactionType = TransactionType.EXPENSE,
//                note = "Example expense transaction",
//                categoryId = categoryMap["Rent"]!!.categoryId,
//                transferFee = null,
//                priceImage = null,
//                updatedAt = now
//            )
//        )
//
//        transactionRepository.upsertTransaction(
//            Transaction(
//                transactionId = IdGenerator.generateLongId(),
//                userId = uid,
//                walletId = walletMap["Payroll"]!!.walletId,
//                targetWalletId = null,
//                dateTime = LocalDateTime.now().minusDays(1),
//                name = "Salary",
//                amount = BigDecimal("25000.00"),
//                transactionType = TransactionType.INCOME,
//                note = "Example income transaction",
//                categoryId = categoryMap["Salary"]!!.categoryId,
//                transferFee = null,
//                priceImage = null,
//                updatedAt = now
//            )
//        )
//
//        transactionRepository.upsertTransaction(
//            Transaction(
//                transactionId = IdGenerator.generateLongId(),
//                userId = uid,
//                walletId = walletMap["GCash"]!!.walletId,
//                targetWalletId = walletMap["Savings"]!!.walletId,
//                dateTime = LocalDateTime.now().minusDays(2),
//                name = "Transfer to Savings",
//                amount = BigDecimal("3000.00"),
//                transactionType = TransactionType.TRANSFER,
//                note = "Example transfer transaction",
//                categoryId = null,
//                transferFee = BigDecimal("15"),
//                priceImage = null,
//                updatedAt = now
//            )
//        )
//
//        // Sample Budget
//
//        budgetRepository.upsertBudget(
//            Budget(
//                budgetId = IdGenerator.generateLongId(),
//                userId = uid,
//                categoryId = categoryMap["Dining Out"]!!.categoryId,
//                name = "Monthly Dine Out",
//                amountLimit = BigDecimal("2000.00"),
//                note = "Example budget entry",
//                startDate = LocalDate.now().withDayOfMonth(1),
//                endDate = null,
//                recurrence = Recurrence.MONTHLY,
//                updatedAt = now
//            )
//        )
//
        // Sample data for entities that are not implemented yet (pending features)

        reminderRepository.upsertReminder(
            Reminder(
                userId = uid,
                isActive = true,
                time = LocalTime.of(20, 0),
                daysOfWeek = listOf(
                    DayOfWeek.MONDAY,
                    DayOfWeek.WEDNESDAY,
                    DayOfWeek.FRIDAY
                ),
                updatedAt = now
            )
        )

        notificationRepository.insertNotificationType(
            NotificationType(
                notificationTypeId = 1,
                name = "Budget Alert",
                description = "Triggered when budget exceeds limit"
            )
        )

        notificationRepository.upsertNotification(
            Notification(
                notificationId = IdGenerator.generateLongId(),
                userId = uid,
                notificationTypeId = 1,
                title = "Welcome to Centinel",
                message = "Your financial journey starts now.",
                triggeredAt = LocalDateTime.now(),
                status = NotificationStatus.UNREAD,
                createdAt = now,
                updatedAt = now
            )
        )

        streakRepository.upsertStreak(
            Streak(
                userId = uid,
                currentStreak = 0,
                longestStreak = 0,
                lastLoggedDate = LocalDate.now()
            )
        )
    }
}