package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {

    suspend fun upsertCategory(category: Category)

    suspend fun deleteCategory(category: Category)

    suspend fun restoreCategories(userId: String)

    fun getCategoriesByUser(userId: String): Flow<List<Category>>

    suspend fun getCategoryById(
        categoryId: Long,
        userId: String
    ): Category?

    fun searchByCategoryName(
        userId: String,
        query: String
    ): Flow<List<Category>>
}