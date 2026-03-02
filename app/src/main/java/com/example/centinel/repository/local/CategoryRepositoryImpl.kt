package com.example.centinel.repository.local

import com.example.centinel.dao.CategoryDao
import com.example.centinel.model.local.entity.Category
import com.example.centinel.repository.interfaces.CategoryRepository
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {

    override suspend fun upsertCategory(category: Category) =
        categoryDao.upsert(category)

    override suspend fun deleteCategory(category: Category) =
        categoryDao.delete(category)

    override fun getCategoriesByUser(userId: String) =
        categoryDao.getByUser(userId)

    override suspend fun getCategoryById(
        categoryId: Long,
        userId: String
    ) = categoryDao.getById(categoryId, userId)

    override fun searchByCategoryName(
        userId: String,
        query: String
    ) = categoryDao.searchByCategoryName(userId, query)

}