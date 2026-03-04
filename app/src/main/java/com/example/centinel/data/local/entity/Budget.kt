package com.example.centinel.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.centinel.data.Recurrence
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime

@Entity(
    tableName = "budgets",
    foreignKeys = [
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Category::class,
            parentColumns = ["categoryId"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("userId"),
        Index("categoryId")
    ]
)
data class Budget(
    @PrimaryKey
    val budgetId: Long,

    val userId: String,
    val categoryId: Long?,          // nullable if category is deleted
    val name: String,
    val amountLimit: BigDecimal,
    val note: String?,              // optional
    val startDate: LocalDate,
    val endDate: LocalDate?,        // optional (open-ended)
    val recurrence: Recurrence,
    val updatedAt: LocalDateTime
)