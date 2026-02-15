package com.example.centinel.util

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.centinel.repository.interfaces.*

object DatabaseSeeder {

    fun seedAll(
        userRepository: UserRepository,
        walletRepository: WalletRepository,
        categoryRepository: CategoryRepository,
        transactionRepository: TransactionRepository,
        budgetRepository: BudgetRepository,
        templateRepository: TemplateRepository,
        reminderRepository: ReminderRepository,
        notificationRepository: NotificationRepository,
        streakRepository: StreakRepository
    ) {
        CoroutineScope(Dispatchers.IO).launch {

            userRepository.upsertUser(
                MockDataFactory.mockUserAccount()
            )

            userRepository.upsertPreferences(
                MockDataFactory.mockUserPreference()
            )

            userRepository.upsertSecurity(
                MockDataFactory.mockSecuritySettings()
            )

            MockDataFactory.mockWallets().forEach {
                walletRepository.upsertWallet(it)
            }

            MockDataFactory.mockCategories().forEach {
                categoryRepository.upsertCategory(it)
            }

            MockDataFactory.mockTransactions(
                walletId = 1L,
                targetWalletId = 2L,
                categoryId = 1L
            ).forEach {
                transactionRepository.upsertTransaction(it)
            }

            budgetRepository.upsertBudget(
                MockDataFactory.mockBudget()
            )

            templateRepository.upsertTemplate(
                MockDataFactory.mockTemplate()
            )

            reminderRepository.upsertReminder(
                MockDataFactory.mockReminder()
            )

            notificationRepository.insertNotificationType(
                MockDataFactory.mockNotificationType()
            )
            notificationRepository.upsertNotification(
                MockDataFactory.mockNotification()
            )

            streakRepository.upsertStreak(
                MockDataFactory.mockStreak()
            )
        }
    }
}