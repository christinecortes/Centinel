package com.example.centinel.repository.interfaces

import com.example.centinel.model.entity.Template
import com.example.centinel.model.view.TemplateDetailsView
import kotlinx.coroutines.flow.Flow

interface TemplateRepository {

    suspend fun upsertTemplate(template: Template)

    suspend fun deleteTemplate(template: Template)

    fun getTemplates(userId: Long): Flow<List<TemplateDetailsView>>

    suspend fun getTemplateById(
        templateId: Long,
        userId: Long
    ): Template?

    fun searchByTemplateName(
        userId: Long,
        query: String
    ): Flow<List<TemplateDetailsView>>
}