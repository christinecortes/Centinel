package com.example.centinel.data.repository.interfaces

import com.example.centinel.data.local.entity.Template
import com.example.centinel.data.local.view.TemplateDetailsView
import kotlinx.coroutines.flow.Flow

interface TemplateRepository {

    suspend fun upsertTemplate(template: Template)

    suspend fun deleteTemplate(template: Template)

    suspend fun restoreTemplates(userId: String)

    fun getTemplates(userId: String): Flow<List<TemplateDetailsView>>

    suspend fun getTemplateById(
        templateId: Long,
        userId: String
    ): Template?

    fun searchByTemplateName(
        userId: String,
        query: String
    ): Flow<List<TemplateDetailsView>>
}