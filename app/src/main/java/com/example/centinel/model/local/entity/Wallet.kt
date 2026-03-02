package com.example.centinel.model.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.math.BigDecimal
import java.time.LocalDateTime

@Entity(
    tableName = "wallets",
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
data class Wallet(
    @PrimaryKey(autoGenerate = true)
    val walletId: Long = 0,

    val userId: String,
    val name: String,
    val initialBalance: BigDecimal,
    val currency: String,
    val createdAt: LocalDateTime
)