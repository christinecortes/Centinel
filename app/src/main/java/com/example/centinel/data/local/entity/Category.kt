package com.example.centinel.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.centinel.data.TransactionType
import java.time.LocalDateTime

@Entity(
    tableName = "categories",
    foreignKeys = [
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class Category(
    @PrimaryKey
    val categoryId: Long,

    val userId: String,
    val name: String,
    val transactionType: TransactionType,
    val icon: String?,
    val isDefault: Boolean,
    val updatedAt: LocalDateTime
)