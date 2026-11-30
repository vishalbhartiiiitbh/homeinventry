package com.example.homeinvetry.core.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.homeinvetry.MainActivity
import com.example.homeinvetry.data.local.HomeStockDatabase
import com.example.homeinvetry.data.local.entity.NotificationEntity
import java.util.Calendar

object NotificationHelper {

    const val CHANNEL_EXPIRY = "channel_expiry"
    const val CHANNEL_LOW_STOCK = "channel_low_stock"
    const val CHANNEL_SHOPPING = "channel_shopping"
    const val CHANNEL_TASKS = "channel_tasks"
    const val CHANNEL_CUSTOM = "channel_custom"

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val channels = listOf(
                NotificationChannel(CHANNEL_EXPIRY, "Expiry Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Alerts for upcoming product expiration dates"
                },
                NotificationChannel(CHANNEL_LOW_STOCK, "Low Stock Alerts", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Alerts for items reaching low stock levels"
                },
                NotificationChannel(CHANNEL_SHOPPING, "Shopping Reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Reminders for pending shopping list items"
                },
                NotificationChannel(CHANNEL_TASKS, "Household Tasks", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "Notifications for household maintenance and tasks"
                },
                NotificationChannel(CHANNEL_CUSTOM, "Custom Reminders", NotificationManager.IMPORTANCE_DEFAULT).apply {
                    description = "User-created custom reminders"
                }
            )

            channels.forEach { notificationManager.createNotificationChannel(it) }
        }
    }

    @SuppressLint("MissingPermission")
    suspend fun postEventNotification(
        context: Context,
        eventId: String,
        title: String,
        message: String,
        category: String,
        relatedEntityId: String? = null,
        channelId: String = CHANNEL_EXPIRY
    ) {
        createNotificationChannels(context)

        val db = HomeStockDatabase.getDatabase(context)
        val notificationDao = db.notificationDao()
        val prefs = NotificationPreferences(context)

        // 1. Duplicate Prevention Check
        if (notificationDao.hasEventBeenProcessedSync(eventId)) {
            return
        }

        // 2. Save In-App Notification in Room
        if (prefs.masterEnabled && prefs.inAppNotificationsEnabled) {
            notificationDao.insertNotification(
                NotificationEntity(
                    eventId = eventId,
                    title = title,
                    message = message,
                    category = category,
                    relatedEntityId = relatedEntityId,
                    timestamp = System.currentTimeMillis(),
                    isRead = false,
                    isSystemDelivered = prefs.systemNotificationsEnabled
                )
            )
        }

        // 3. System Push Notification Controls & Quiet Hours
        if (!prefs.masterEnabled || !prefs.systemNotificationsEnabled) return

        // Check Category Toggles
        val isCategoryEnabled = when (category.uppercase()) {
            "EXPIRY" -> prefs.expiryNotificationsEnabled
            "LOW_STOCK" -> prefs.lowStockNotificationsEnabled
            "SHOPPING" -> prefs.shoppingNotificationsEnabled
            "TASK" -> prefs.taskNotificationsEnabled
            "CUSTOM" -> prefs.customRemindersEnabled
            else -> true
        }
        if (!isCategoryEnabled) return

        // Quiet Hours Check
        if (prefs.quietHoursEnabled) {
            val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            val start = prefs.quietHoursStartHour
            val end = prefs.quietHoursEndHour
            val inQuietHours = if (start > end) {
                currentHour >= start || currentHour < end
            } else {
                currentHour in start until end
            }
            if (inQuietHours && category.uppercase() != "EXPIRY") {
                return // Suppress system notification during quiet hours unless urgent expiry
            }
        }

        // Check Android 13+ Notification Permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        // Create Deep-Link Pending Intent
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("notification_category", category)
            putExtra("related_id", relatedEntityId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context, eventId.hashCode(), intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(if (channelId == CHANNEL_EXPIRY || channelId == CHANNEL_LOW_STOCK) NotificationCompat.PRIORITY_HIGH else NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (!prefs.soundEnabled) {
            builder.setSilent(true)
        }

        try {
            NotificationManagerCompat.from(context).notify(eventId.hashCode(), builder.build())
        } catch (e: SecurityException) {
            // Permission missing
        }
    }

    @SuppressLint("MissingPermission")
    fun showNotification(
        context: Context,
        notificationId: Int,
        title: String,
        message: String
    ) {
        createNotificationChannels(context)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent: PendingIntent = PendingIntent.getActivity(
            context, notificationId, intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_EXPIRY)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                return
            }
        }

        try {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
        } catch (e: SecurityException) {
            // Permission missing
        }
    }
}
