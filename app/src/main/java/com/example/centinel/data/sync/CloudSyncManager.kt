package com.example.centinel.data.sync

import android.util.Log
import com.example.centinel.data.Status
import com.example.centinel.data.local.database.AppDatabase
import com.example.centinel.data.local.entity.UserAccount
import com.example.centinel.data.repository.interfaces.*
import androidx.room.withTransaction
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import javax.inject.Inject
import javax.inject.Singleton

object SyncState {
    @Volatile
    var isRestoring: Boolean = false
}

@Singleton
class CloudSyncManager @Inject constructor(
    private val database: AppDatabase,
    private val userRepository: UserRepository,
    private val walletRepository: WalletRepository,
    private val categoryRepository: CategoryRepository,
    private val templateRepository: TemplateRepository,
    private val transactionRepository: TransactionRepository,
    private val budgetRepository: BudgetRepository,
    private val reminderRepository: ReminderRepository,
    private val notificationRepository: NotificationRepository,
    private val streakRepository: StreakRepository
) {

    /*
    Used for:
     1. Restore from Cloud function upon logging in to a new device
     2. Manual Sync button to sync data from Firestore to Room DB (useful when the user
        is logged-in on multiple devices and want the data to be consistent)
    */
    suspend fun restoreAll(userId: String, email: String) {

        val existingUser = userRepository.getUserByEmail(email)
        val createdAt = existingUser?.createdAt ?: LocalDateTime.now()

        try {

            SyncState.isRestoring = true

            database.withTransaction {

                // Wipe local user (cascade deletes all child tables)
                userRepository.deleteUserById(userId)

                userRepository.upsertUser(
                    UserAccount(
                        userId = userId,
                        email = email,
                        passwordHash = "firebase_managed",
                        status = Status.ACTIVE,
                        createdAt = createdAt
                    )
                )

                coroutineScope {
                    launch { walletRepository.restoreWallets(userId) }
                    launch { categoryRepository.restoreCategories(userId) }
                    launch { templateRepository.restoreTemplates(userId) }
                    launch { transactionRepository.restoreTransactions(userId) }
                    launch { budgetRepository.restoreBudgets(userId) }
                    launch { reminderRepository.restoreReminder(userId) }
                    launch { notificationRepository.restoreNotifications(userId) }
                    launch { userRepository.restoreUserPreferences(userId) }
                    launch { userRepository.restoreSecuritySettings(userId) }
                    launch { streakRepository.restoreStreak(userId) }
                }
            }
        } catch (e: Exception) {
            Log.w("SYNC", "Restore failed", e)
        } finally {
            SyncState.isRestoring = false
        }
    }
}