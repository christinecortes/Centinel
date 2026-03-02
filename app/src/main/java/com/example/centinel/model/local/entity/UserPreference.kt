package com.example.centinel.model.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.centinel.model.Theme

@Entity(
    tableName = "user_preferences",
    foreignKeys = [
        ForeignKey(
            entity = UserAccount::class,
            parentColumns = ["userId"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["userId"], unique = true)]
)
data class UserPreference(
    @PrimaryKey(autoGenerate = true)
    val preferenceId: Long = 0,

    val userId: String,
    val theme: Theme,
    val defaultWalletId: Long?,
    val currency: String,
    val nickname: String?
)