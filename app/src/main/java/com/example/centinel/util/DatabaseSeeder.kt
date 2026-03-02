package com.example.centinel.util

import com.example.centinel.data.repository.interfaces.BudgetRepository
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.data.repository.interfaces.NotificationRepository
import com.example.centinel.data.repository.interfaces.ReminderRepository
import com.example.centinel.data.repository.interfaces.StreakRepository
import com.example.centinel.data.repository.interfaces.TemplateRepository
import com.example.centinel.data.repository.interfaces.TransactionRepository
import com.example.centinel.data.repository.interfaces.UserRepository
import com.example.centinel.data.repository.interfaces.WalletRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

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

            MockDataFactory.mockTransactions().forEach {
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