package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.CategoryDao
import com.example.centinel.data.local.entity.Category
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.dto.CategoryRemoteDto
import com.example.centinel.data.remote.mapper.CategoryRemoteMapper.toDto
import com.example.centinel.data.remote.mapper.CategoryRemoteMapper.toEntity
import com.example.centinel.data.repository.interfaces.CategoryRepository
import com.example.centinel.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao,
    private val remoteDataSource: FirestoreRemoteDataSource,
    @param:ApplicationScope private val scope: CoroutineScope
) : CategoryRepository {

    override suspend fun upsertCategory(category: Category) {
        categoryDao.upsert(category)

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = category.userId,
                    collection = "categories",
                    documentId = category.categoryId.toString(),
                    data = category.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Category push failed", e)
            }
        }
    }

    override suspend fun deleteCategory(category: Category) {
        categoryDao.delete(category)

        scope.launch {
            try {
                remoteDataSource.delete(
                    userId = category.userId,
                    collection = "categories",
                    documentId = category.categoryId.toString()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Category delete failed", e)
            }
        }
    }

    override suspend fun restoreCategories(userId: String) {
        try {
            val remoteCategories = remoteDataSource.getCollection<CategoryRemoteDto>(
                userId,
                "categories"
            )
            val entities = remoteCategories.map { it.toEntity() }
            categoryDao.upsertAll(entities)

        } catch (e: Exception) {
            Log.w("SYNC", "Category restore failed", e)
        }
    }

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