package com.example.centinel.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import com.example.centinel.data.local.entity.Notification
import com.example.centinel.data.local.entity.NotificationType
import com.example.centinel.data.local.entity.Wallet
import com.example.centinel.data.local.view.NotificationDetailsView
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {

    // Notifications

    @Upsert
    suspend fun upsert(notification: Notification)

    @Upsert
    suspend fun upsertAll(notifications: List<Notification>)

    @Query("""
        SELECT * FROM notification_details_view
        WHERE userId = :userId
        ORDER BY triggeredAt DESC
    """)
    fun getNotifications(userId: String): Flow<List<NotificationDetailsView>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertType(type: NotificationType)

    @Query("SELECT * FROM notification_types")
    suspend fun getAllTypes(): List<NotificationType>
}