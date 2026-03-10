package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.UserAccount
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {

    @Upsert
    suspend fun upsert(user: UserAccount)

    @Delete
    suspend fun delete(user: UserAccount)

    @Query("DELETE FROM user_accounts WHERE userId = :userId")
    suspend fun deleteByUserId(userId: String)

    @Query("SELECT * FROM user_accounts WHERE userId = :userId")
    fun getUserById(userId: String): Flow<UserAccount?>

    @Query("SELECT * FROM user_accounts WHERE email = :email")
    suspend fun getUserByEmail(email: String): UserAccount?

    @Query("SELECT EXISTS(SELECT 1 FROM user_accounts WHERE userId = :userId)")
    suspend fun userExists(userId: String): Boolean
}