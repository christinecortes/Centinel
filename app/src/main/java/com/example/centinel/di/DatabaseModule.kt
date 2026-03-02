package com.example.centinel.di

import android.content.Context
import com.example.centinel.data.local.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): AppDatabase =
        AppDatabase.getInstance(context)

    // DAOs

    @Provides fun provideUserAccountDao(db: AppDatabase) =
        db.userAccountDao()

    @Provides fun provideUserPreferenceDao(db: AppDatabase) =
        db.userPreferenceDao()

    @Provides fun provideSecuritySettingsDao(db: AppDatabase) =
        db.securitySettingsDao()

    @Provides fun provideWalletDao(db: AppDatabase) =
        db.walletDao()

    @Provides fun provideTransactionDao(db: AppDatabase) =
        db.transactionDao()

    @Provides fun provideCategoryDao(db: AppDatabase) =
        db.categoryDao()

    @Provides fun provideBudgetDao(db: AppDatabase) =
        db.budgetDao()

    @Provides fun provideTemplateDao(db: AppDatabase) =
        db.templateDao()

    @Provides fun provideReminderDao(db: AppDatabase) =
        db.reminderDao()

    @Provides fun provideNotificationDao(db: AppDatabase) =
        db.notificationDao()

    @Provides fun provideStreakDao(db: AppDatabase) =
        db.streakDao()
}