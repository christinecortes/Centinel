package com.example.centinel.data.remote.dto

data class CategoryRemoteDto(
    val categoryId: String,
    val userId: String,
    val name: String,
    val transactionType: String,
    val icon: String?,
    val isDefault: Boolean,
    val updatedAt: Long
)