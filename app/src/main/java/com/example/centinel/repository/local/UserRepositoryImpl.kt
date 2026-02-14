package com.example.centinel.repository.local

import com.example.centinel.dao.SecuritySettingsDao
import com.example.centinel.dao.UserAccountDao
import com.example.centinel.dao.UserPreferenceDao
import com.example.centinel.model.entity.SecuritySettings
import com.example.centinel.model.entity.UserAccount
import com.example.centinel.model.entity.UserPreference
import com.example.centinel.repository.interfaces.UserRepository
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userAccountDao: UserAccountDao,
    private val userPreferenceDao: UserPreferenceDao,
    private val securitySettingsDao: SecuritySettingsDao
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
        userPreferenceDao.upsertPreferences(prefs)
    }

    override suspend fun getPreferences(userId: Long): UserPreference? {
        return userPreferenceDao.getPreferences(userId)
    }

    override suspend fun upsertSecurity(settings: SecuritySettings) {
        securitySettingsDao.upsertSecurity(settings)
    }

    override suspend fun getSecuritySettings(userId: Long): SecuritySettings? {
        return securitySettingsDao.getSecuritySettings(userId)
    }

}