package com.example.centinel.repository.local

import com.example.centinel.dao.SecuritySettingsDao
import com.example.centinel.dao.UserAccountDao
import com.example.centinel.dao.UserPreferenceDao
import com.example.centinel.model.local.entity.SecuritySettings
import com.example.centinel.model.local.entity.UserAccount
import com.example.centinel.model.local.entity.UserPreference
import com.example.centinel.repository.interfaces.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userAccountDao: UserAccountDao,
    private val userPreferenceDao: UserPreferenceDao,
    private val securitySettingsDao: SecuritySettingsDao
) : UserRepository {

    // User Account

    override suspend fun upsertUser(user: UserAccount) {
        userAccountDao.upsert(user)
    }

    override suspend fun deleteUser(user: UserAccount) {
        userAccountDao.delete(user)
    }

    override suspend fun deleteUserById(userId: String) {
        userAccountDao.deleteByUserId(userId)
    }

    override fun getUserById(userId: String): Flow<UserAccount?> {
        return userAccountDao.getUserById(userId)
    }

    override suspend fun getUserByEmail(email: String): UserAccount? {
        return userAccountDao.getUserByEmail(email)
    }

    // User Preferences

    override suspend fun upsertPreferences(prefs: UserPreference) {
        userPreferenceDao.upsert(prefs)
    }

    override fun getPreferences(userId: String): Flow<UserPreference?> {
        return userPreferenceDao.getPreferences(userId)
    }

    override fun getNickname(userId: String): Flow<String?> {
        return userPreferenceDao.getNickname(userId)
    }

    // Security Settings

    override suspend fun upsertSecurity(settings: SecuritySettings) {
        securitySettingsDao.upsert(settings)
    }

    override fun getSecuritySettings(userId: String): Flow<SecuritySettings?> {
        return securitySettingsDao.getSecuritySettings(userId)

    }
}