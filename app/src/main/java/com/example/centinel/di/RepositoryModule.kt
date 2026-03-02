package com.example.centinel.di

import com.example.centinel.repository.interfaces.BudgetRepository
import com.example.centinel.repository.interfaces.CategoryRepository
import com.example.centinel.repository.interfaces.NotificationRepository
import com.example.centinel.repository.interfaces.ReminderRepository
import com.example.centinel.repository.interfaces.StreakRepository
import com.example.centinel.repository.interfaces.TemplateRepository
import com.example.centinel.repository.interfaces.TransactionRepository
import com.example.centinel.repository.interfaces.UserRepository
import com.example.centinel.repository.interfaces.WalletRepository
import com.example.centinel.repository.implementation.BudgetRepositoryImpl
import com.example.centinel.repository.implementation.CategoryRepositoryImpl
import com.example.centinel.repository.implementation.NotificationRepositoryImpl
import com.example.centinel.repository.implementation.ReminderRepositoryImpl
import com.example.centinel.repository.implementation.StreakRepositoryImpl
import com.example.centinel.repository.implementation.TemplateRepositoryImpl
import com.example.centinel.repository.implementation.TransactionRepositoryImpl
import com.example.centinel.repository.implementation.UserRepositoryImpl
import com.example.centinel.repository.implementation.WalletRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        impl: UserRepositoryImpl
    ): UserRepository

    @Binds
    @Singleton
    abstract fun bindWalletRepository(
        impl: WalletRepositoryImpl
    ): WalletRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        impl: BudgetRepositoryImpl
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindTemplateRepository(
        impl: TemplateRepositoryImpl
    ): TemplateRepository

    @Binds
    @Singleton
    abstract fun bindReminderRepository(
        impl: ReminderRepositoryImpl
    ): ReminderRepository

    @Binds
    @Singleton
    abstract fun bindNotificationRepository(
        impl: NotificationRepositoryImpl
    ): NotificationRepository

    @Binds
    @Singleton
    abstract fun bindStreakRepository(
        impl: StreakRepositoryImpl
    ): StreakRepository
}