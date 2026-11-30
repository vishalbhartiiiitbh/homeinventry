package com.example.homeinvetry.core.notifications

import android.content.Context
import android.content.SharedPreferences

class NotificationPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("homestock_notification_prefs", Context.MODE_PRIVATE)

    var masterEnabled: Boolean
        get() = prefs.getBoolean("master_enabled", true)
        set(value) = prefs.edit().putBoolean("master_enabled", value).apply()

    var systemNotificationsEnabled: Boolean
        get() = prefs.getBoolean("system_notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("system_notifications_enabled", value).apply()

    var inAppNotificationsEnabled: Boolean
        get() = prefs.getBoolean("inapp_notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("inapp_notifications_enabled", value).apply()

    var expiryNotificationsEnabled: Boolean
        get() = prefs.getBoolean("expiry_notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("expiry_notifications_enabled", value).apply()

    var lowStockNotificationsEnabled: Boolean
        get() = prefs.getBoolean("low_stock_notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("low_stock_notifications_enabled", value).apply()

    var shoppingNotificationsEnabled: Boolean
        get() = prefs.getBoolean("shopping_notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("shopping_notifications_enabled", value).apply()

    var taskNotificationsEnabled: Boolean
        get() = prefs.getBoolean("task_notifications_enabled", true)
        set(value) = prefs.edit().putBoolean("task_notifications_enabled", value).apply()

    var customRemindersEnabled: Boolean
        get() = prefs.getBoolean("custom_reminders_enabled", true)
        set(value) = prefs.edit().putBoolean("custom_reminders_enabled", value).apply()

    // Expiry milestone warning toggles
    var expiry7Days: Boolean
        get() = prefs.getBoolean("expiry_7_days", true)
        set(value) = prefs.edit().putBoolean("expiry_7_days", value).apply()

    var expiry3Days: Boolean
        get() = prefs.getBoolean("expiry_3_days", true)
        set(value) = prefs.edit().putBoolean("expiry_3_days", value).apply()

    var expiry1Day: Boolean
        get() = prefs.getBoolean("expiry_1_day", true)
        set(value) = prefs.edit().putBoolean("expiry_1_day", value).apply()

    var expiry0Days: Boolean
        get() = prefs.getBoolean("expiry_0_days", true)
        set(value) = prefs.edit().putBoolean("expiry_0_days", value).apply()

    // Quiet Hours
    var quietHoursEnabled: Boolean
        get() = prefs.getBoolean("quiet_hours_enabled", false)
        set(value) = prefs.edit().putBoolean("quiet_hours_enabled", value).apply()

    var quietHoursStartHour: Int
        get() = prefs.getInt("quiet_hours_start", 22) // 10 PM
        set(value) = prefs.edit().putInt("quiet_hours_start", value).apply()

    var quietHoursEndHour: Int
        get() = prefs.getInt("quiet_hours_end", 7) // 7 AM
        set(value) = prefs.edit().putInt("quiet_hours_end", value).apply()

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()
}
