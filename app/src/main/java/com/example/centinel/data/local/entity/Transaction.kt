package com.example.centinel.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.centinel.data.TransactionType
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(
    tableName = "transactions",
    foreignKeys = [
        // User
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),

        // Source wallet
        ForeignKey(
            entity = Wallet::class,
            parentColumns = ["walletId"],
            childColumns = ["walletId"],
            onDelete = ForeignKey.CASCADE
        ),

        // Target wallet (TRANSFER)
        ForeignKey(
            entity = Wallet::class,
            parentColumns = ["walletId"],
            childColumns = ["targetWalletId"],
            onDelete = ForeignKey.CASCADE
        ),

        // Category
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
data class Transaction(
    @PrimaryKey
    val transactionId: Long,

    val userId: String,
    val walletId: Long,
    val targetWalletId: Long?,              // TRANSFER only
    val dateTime: LocalDateTime,
    val name: String,
    val amount: BigDecimal,
    val transactionType: TransactionType,
    val note: String?,                      // optional
    val categoryId: Long?,                  // null for TRANSFER
    val transferFee: BigDecimal?,           // TRANSFER only
    val priceImage: String?,                // EXPENSE only
    val updatedAt: LocalDateTime
)