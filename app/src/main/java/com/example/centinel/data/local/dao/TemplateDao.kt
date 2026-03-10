package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.Template
import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.TemplateDetailsView
import kotlinx.coroutines.flow.Flow

@Dao
interface TemplateDao {

    @Upsert
    suspend fun upsert(template: Template)

    @Delete
    suspend fun delete(template: Template)

    @Upsert
    suspend fun upsertAll(templates: List<Template>)

    @Query("""
        SELECT * FROM template_details_view
        WHERE userId = :userId
    """)
    fun getTemplates(userId: String): Flow<List<TemplateDetailsView>>

    @Query("""
        SELECT * FROM templates
        WHERE templateId = :templateId
        AND userId = :userId
    """)
    suspend fun getTemplateById(
        templateId: Long,
        userId: String
    ): Template?

    @Query("""
        SELECT * FROM template_details_view
        WHERE userId = :userId
        AND templateName LIKE '%' || :query || '%'
        ORDER BY templateName ASC
    """)
    fun searchByTemplateName(
        userId: String,
        query: String
    ): Flow<List<TemplateDetailsView>>

}