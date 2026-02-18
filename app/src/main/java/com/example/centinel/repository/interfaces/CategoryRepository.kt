package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.Category
import kotlinx.coroutines.flow.Flow

interface CategoryRepository {

    suspend fun upsertCategory(category: Category)

    suspend fun deleteCategory(category: Category)

    fun getCategoriesByUser(userId: Long): Flow<List<Category>>

    suspend fun getCategoryById(
        categoryId: Long,
        userId: Long
    ): Category?

    fun searchByCategoryName(
        userId: Long,
        query: String
    ): Flow<List<Category>>
}