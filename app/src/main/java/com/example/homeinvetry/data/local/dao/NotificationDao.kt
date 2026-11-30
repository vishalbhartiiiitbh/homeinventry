package com.example.homeinvetry.data.local.dao

import androidx.room.*
import com.example.homeinvetry.data.local.entity.NotificationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications ORDER BY timestamp DESC")
    fun getAllNotifications(): Flow<List<NotificationEntity>>

    @Query("SELECT COUNT(*) FROM notifications WHERE isRead = 0")
    fun getUnreadCount(): Flow<Int>

    @Query("SELECT EXISTS(SELECT 1 FROM notifications WHERE eventId = :eventId)")
    fun hasEventBeenProcessedSync(eventId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insertNotification(notification: NotificationEntity): Long

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    fun markAsRead(id: String)

    @Query("UPDATE notifications SET isRead = 1")
    fun markAllAsRead()

    @Query("DELETE FROM notifications WHERE id = :id")
    fun deleteNotification(id: String)

    @Query("DELETE FROM notifications")
    fun deleteAll()
}
