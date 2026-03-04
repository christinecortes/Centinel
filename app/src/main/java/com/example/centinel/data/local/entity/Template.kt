package com.example.centinel.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.centinel.data.TransactionType
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(
    tableName = "templates",
    foreignKeys = [
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Wallet::class,
            parentColumns = ["walletId"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Wallet::class,
            parentColumns = ["walletId"],
            childColumns = ["targetWalletId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Category::class,
            parentColumns = ["categoryId"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("userId"),
        Index("walletId"),
        Index("targetWalletId"),
        Index("categoryId")
    ]
)
data class Template(
    @PrimaryKey
    val templateId: Long,

    val userId: String,
    val templateName: String,
    val transactionName: String,
    val amount: BigDecimal,
    val walletId: Long,
    val targetWalletId: Long?,              // TRANSFER only
    val transactionType: TransactionType,
    val categoryId: Long?,                  // null for TRANSFER or if category is deleted
    val note: String?,                      // optional
    val transferFee: BigDecimal?,           // TRANSFER only
    val updatedAt: LocalDateTime
)