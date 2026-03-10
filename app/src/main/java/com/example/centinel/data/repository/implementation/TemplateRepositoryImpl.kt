package com.example.centinel.data.repository.implementation

import android.util.Log
import com.example.centinel.data.local.dao.TemplateDao
import com.example.centinel.data.local.entity.Template
import com.example.centinel.data.remote.datasource.FirestoreRemoteDataSource
import com.example.centinel.data.remote.dto.TemplateRemoteDto
import com.example.centinel.data.remote.mapper.TemplateRemoteMapper.toDto
import com.example.centinel.data.remote.mapper.TemplateRemoteMapper.toEntity
import com.example.centinel.data.repository.interfaces.TemplateRepository
import com.example.centinel.di.ApplicationScope
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

class TemplateRepositoryImpl @Inject constructor(
    private val templateDao: TemplateDao,
    private val remoteDataSource: FirestoreRemoteDataSource,
    @param:ApplicationScope private val scope: CoroutineScope
) : TemplateRepository {

    override suspend fun upsertTemplate(template: Template) {
        templateDao.upsert(template)

        scope.launch {
            try {
                remoteDataSource.push(
                    userId = template.userId,
                    collection = "templates",
                    documentId = template.templateId.toString(),
                    data = template.toDto()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Template push failed", e)
            }
        }
    }

    override suspend fun deleteTemplate(template: Template) {
        templateDao.delete(template)

        scope.launch {
            try {
                remoteDataSource.delete(
                    userId = template.userId,
                    collection = "templates",
                    documentId = template.templateId.toString()
                )
            } catch (e: Exception) {
                Log.w("SYNC", "Template delete failed", e)
            }
        }
    }

    override suspend fun restoreTemplates(userId: String) {
        try {
            val remoteTemplates = remoteDataSource.getCollection<TemplateRemoteDto>(
                userId,
                "templates"
            )
            val entities = remoteTemplates.map { it.toEntity() }
            templateDao.upsertAll(entities)

        } catch (e: Exception) {
            Log.w("SYNC", "Template restore failed", e)
        }
    }

    override fun getTemplates(userId: String) =
        templateDao.getTemplates(userId)

    override suspend fun getTemplateById(
        templateId: Long,
        userId: String
    ) = templateDao.getTemplateById(templateId, userId)

    override fun searchByTemplateName(
        userId: String,
        query: String
    ) = templateDao.searchByTemplateName(userId, query)

}