package com.example.centinel.data.remote.dto

data class CategoryRemoteDto(
    var categoryId: String = "",
    var userId: String = "",
    var name: String = "",
    var transactionType: String = "",
    var icon: String? = null,
    var isDefault: Boolean = false,
    var updatedAt: Long = 0L
)