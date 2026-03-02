package com.example.centinel.data.repository.implementation

import com.example.centinel.data.local.dao.TemplateDao
import com.example.centinel.data.local.entity.Template
import com.example.centinel.data.repository.interfaces.TemplateRepository
import javax.inject.Inject

class TemplateRepositoryImpl @Inject constructor(
    private val templateDao: TemplateDao
) : TemplateRepository {

    override suspend fun upsertTemplate(template: Template) =
        templateDao.upsert(template)

    override suspend fun deleteTemplate(template: Template) =
        templateDao.delete(template)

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