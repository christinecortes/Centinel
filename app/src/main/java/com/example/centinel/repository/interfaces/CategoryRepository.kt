package com.example.centinel.repository.interfaces

import com.example.centinel.model.local.entity.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {

    suspend fun upsertCategory(category: Category)

    suspend fun deleteCategory(category: Category)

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