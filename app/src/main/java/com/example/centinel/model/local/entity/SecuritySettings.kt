package com.example.centinel.model.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "security_settings",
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
data class SecuritySettings(
    @PrimaryKey(autoGenerate = true)
    val settingsId: Long = 0,

    val userId: String,
    val pinEnabled: Boolean,
    val pinCode: String?,       // nullable if pinEnabled = false
    val biometricEnabled: Boolean
)