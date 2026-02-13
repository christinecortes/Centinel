package com.example.centinel.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.model.entity.UserAccount

@Dao
interface UserAccountDao {

    @Upsert
    suspend fun upsert(user: UserAccount)

    @Delete
    suspend fun delete(user: UserAccount)

    @Query("SELECT * FROM user_accounts WHERE userId = :userId")
    suspend fun getById(userId: Long): UserAccount?

    @Query("SELECT * FROM user_accounts WHERE email = :email")
    suspend fun getByEmail(email: String): UserAccount?
}