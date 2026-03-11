package com.example.centinel.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.centinel.data.local.converter.Converters
import com.example.centinel.data.local.dao.BudgetDao
import com.example.centinel.data.local.dao.CategoryDao
import com.example.centinel.data.local.dao.NotificationDao
import com.example.centinel.data.local.dao.ReminderDao
import com.example.centinel.data.local.dao.SecuritySettingsDao
import com.example.centinel.data.local.dao.StreakDao
import com.example.centinel.data.local.dao.TemplateDao
import com.example.centinel.data.local.dao.TransactionDao
import com.example.centinel.data.local.dao.UserAccountDao
import com.example.centinel.data.local.dao.UserPreferenceDao
import com.example.centinel.data.local.dao.WalletDao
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
import com.example.centinel.data.local.view.BudgetDetailsView
import com.example.centinel.data.local.view.NotificationDetailsView
import com.example.centinel.data.local.view.TemplateDetailsView
import com.example.centinel.data.local.view.TransactionDetailsView
import com.example.centinel.data.local.view.WalletDetailsView

@Database(
    entities = [
        UserAccount::class,
        UserPreference::class,
        SecuritySettings::class,
        Wallet::class,
        Transaction::class,
        Category::class,
        Budget::class,
        Template::class,
        Reminder::class,
        Notification::class,
        NotificationType::class,
        Streak::class
    ],
    views = [
        TransactionDetailsView::class,
        WalletDetailsView::class,
        BudgetDetailsView::class,
        TemplateDetailsView::class,
        NotificationDetailsView::class
    ],
    version = 10,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // DAOs
    abstract fun userAccountDao(): UserAccountDao
    abstract fun userPreferenceDao(): UserPreferenceDao
    abstract fun securitySettingsDao(): SecuritySettingsDao
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
    abstract fun categoryDao(): CategoryDao
    abstract fun budgetDao(): BudgetDao
    abstract fun templateDao(): TemplateDao
    abstract fun reminderDao(): ReminderDao
    abstract fun notificationDao(): NotificationDao
    abstract fun streakDao(): StreakDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): AppDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "centinel_db"
            )
                // Enable during development
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}