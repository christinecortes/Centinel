package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.SecuritySettingsDao
import com.example.centinel.data.local.dao.UserAccountDao
import com.example.centinel.data.local.dao.UserPreferenceDao
import com.example.centinel.data.local.entity.SecuritySettings
import com.example.centinel.data.local.entity.UserAccount
import com.example.centinel.data.local.entity.UserPreference
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.dto.UserPreferenceRemoteDto
import com.example.centinel.data.remote.dto.SecuritySettingsRemoteDto
import com.example.centinel.data.remote.mapper.SecuritySettingsRemoteMapper.toDto
import com.example.centinel.data.remote.mapper.SecuritySettingsRemoteMapper.toEntity
import com.example.centinel.data.remote.mapper.UserPreferenceRemoteMapper.toDto
import com.example.centinel.data.remote.mapper.UserPreferenceRemoteMapper.toEntity
import com.example.centinel.data.repository.interfaces.UserRepository
import com.example.centinel.data.sync.SyncState
import com.example.centinel.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val userAccountDao: UserAccountDao,
    private val userPreferenceDao: UserPreferenceDao,
    private val securitySettingsDao: SecuritySettingsDao,
    private val remoteDataSource: FirestoreRemoteDataSource,
    @param:ApplicationScope private val scope: CoroutineScope
) : UserRepository {

    // User Account

    override suspend fun upsertUser(user: UserAccount) {
        userAccountDao.upsert(user)
    }

    override suspend fun deleteUser(user: UserAccount) {
        userAccountDao.delete(user)
    }

    override suspend fun userExists(userId: String): Boolean {
        return userAccountDao.userExists(userId)
    }

    override suspend fun deleteUserById(userId: String) {
        userAccountDao.deleteByUserId(userId)

        if (!SyncState.isRestoring) {
            scope.launch {
                try {
                    remoteDataSource.deleteUserData(userId)
                } catch (e: Exception) {
                    Log.w("SYNC", "User deletion failed", e)
                }
            }
        }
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

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = prefs.userId,
                    collection = "userpreferences",
                    documentId = prefs.userId,
                    data = prefs.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "UserPreference push failed", e)
            }
        }
    }

    override fun getPreferences(userId: String): Flow<UserPreference?> {
        return userPreferenceDao.getPreferences(userId)
    }

    override fun getNickname(userId: String): Flow<String?> {
        return userPreferenceDao.getNickname(userId)
    }

    override suspend fun restoreUserPreferences(userId: String) {
        try {
            val remoteUserPreferences = remoteDataSource.getDocument<UserPreferenceRemoteDto>(
                userId,
                "userpreferences",
                userId
            )
            remoteUserPreferences?.let {
                userPreferenceDao.upsert(it.toEntity())
            }

        } catch (e: Exception) {
            Log.w("SYNC", "UserPreference restore failed", e)
        }
    }

    // Security Settings

    override suspend fun upsertSecurity(settings: SecuritySettings) {
        securitySettingsDao.upsert(settings)

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = settings.userId,
                    collection = "securitysettings",
                    documentId = settings.userId,
                    data = settings.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "SecuritySettings push failed", e)
            }
        }
    }

    override fun getSecuritySettings(userId: String): Flow<SecuritySettings?> {
        return securitySettingsDao.getSecuritySettings(userId)

    }

    override suspend fun restoreSecuritySettings(userId: String) {
        try {
            val remoteSecuritySettings = remoteDataSource.getDocument<SecuritySettingsRemoteDto>(
                userId,
                "securitysettings",
                userId
            )
            remoteSecuritySettings?.let {
                securitySettingsDao.upsert(it.toEntity())
            }

        } catch (e: Exception) {
            Log.w("SYNC", "SecuritySettings restore failed", e)
        }
    }
}