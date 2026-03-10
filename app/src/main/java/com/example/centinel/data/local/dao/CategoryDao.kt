package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.Category
import com.example.centinel.data.local.entity.Wallet
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {

    @Upsert
    suspend fun upsert(category: Category)

    @Delete
    suspend fun delete(category: Category)

    @Upsert
    suspend fun upsertAll(categories: List<Category>)

    @Query("SELECT * FROM categories WHERE userId = :userId")
    fun getByUser(userId: String): Flow<List<Category>>

    @Query("""
        SELECT * FROM categories
        WHERE categoryId = :categoryId
        AND userId = :userId
        LIMIT 1
    """)
    suspend fun getById(
        categoryId: Long,
        userId: String
    ): Category?

    @Query("""
        SELECT * FROM categories
        WHERE userId = :userId
        AND name LIKE '%' || :query || '%'
        ORDER BY name ASC
    """)
    fun searchByCategoryName(
        userId: String,
        query: String
    ): Flow<List<Category>>

}