package com.example.homeinvetry.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "notifications",
    indices = [Index(value = ["eventId"], unique = true)]
)
data class NotificationEntity(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val eventId: String, // Unique key for duplicate prevention (e.g., "expiry_item123_3days")
    val title: String,
    val message: String,
    val category: String, // EXPIRY, LOW_STOCK, SHOPPING, TASK, CUSTOM
    val relatedEntityId: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val isSystemDelivered: Boolean = false
)
