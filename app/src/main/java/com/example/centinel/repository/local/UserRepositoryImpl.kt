package com.example.centinel.repository.local

import com.example.centinel.dao.UserAccountDao
import com.example.centinel.dao.UserSettingsDao
import com.example.centinel.model.entity.SecuritySettings
import com.example.centinel.model.entity.UserAccount
import com.example.centinel.model.entity.UserPreference
import com.example.centinel.repository.interfaces.UserRepository
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userAccountDao: UserAccountDao,
    private val userSettingsDao: UserSettingsDao
) : UserRepository {
    override suspend fun upsertUser(user: UserAccount) {
        userAccountDao.upsert(user)
    }

    override suspend fun getUserById(userId: Long): UserAccount? {
        return userAccountDao.getById(userId)
    }

    override suspend fun getUserByEmail(email: String): UserAccount? {
        return userAccountDao.getByEmail(email)
    }

    override suspend fun deleteUser(user: UserAccount) {
        userAccountDao.delete(user)
    }

    override suspend fun upsertPreferences(prefs: UserPreference) {
        userSettingsDao.upsertPreferences(prefs)
    }

    override suspend fun getPreferences(userId: Long): UserPreference? {
        return userSettingsDao.getPreferences(userId)
    }

    override suspend fun upsertSecurity(settings: SecuritySettings) {
        userSettingsDao.upsertSecurity(settings)
    }

    override suspend fun getSecuritySettings(userId: Long): SecuritySettings? {
        return userSettingsDao.getSecuritySettings(userId)
    }

}