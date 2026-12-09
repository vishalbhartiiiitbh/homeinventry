package com.example.homeinvetry.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.homeinvetry.core.notifications.NotificationPreferences
import com.example.homeinvetry.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationSettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val prefs = remember(context) { NotificationPreferences(context) }

    var masterEnabled by remember { mutableStateOf(prefs.masterEnabled) }
    var systemEnabled by remember { mutableStateOf(prefs.systemNotificationsEnabled) }
    var inAppEnabled by remember { mutableStateOf(prefs.inAppNotificationsEnabled) }

    var expiryEnabled by remember { mutableStateOf(prefs.expiryNotificationsEnabled) }
    var lowStockEnabled by remember { mutableStateOf(prefs.lowStockNotificationsEnabled) }
    var shoppingEnabled by remember { mutableStateOf(prefs.shoppingNotificationsEnabled) }
    var tasksEnabled by remember { mutableStateOf(prefs.taskNotificationsEnabled) }
    var customEnabled by remember { mutableStateOf(prefs.customRemindersEnabled) }

    var exp7 by remember { mutableStateOf(prefs.expiry7Days) }
    var exp3 by remember { mutableStateOf(prefs.expiry3Days) }
    var exp1 by remember { mutableStateOf(prefs.expiry1Day) }
    var exp0 by remember { mutableStateOf(prefs.expiry0Days) }

    var quietHours by remember { mutableStateOf(prefs.quietHoursEnabled) }
    var soundEnabled by remember { mutableStateOf(prefs.soundEnabled) }

    val isDark = isSystemInDarkTheme() || ThemeManager.currentThemeMode == ThemeMode.DARK
    val masterCardBg = if (isDark) DarkCardTotalItems else LightGreen

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notification Settings", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Master Toggle Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = masterCardBg),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Enable All Notifications", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface))
                        Text("Master toggle for system and in-app alerts", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                    }
                    Switch(
                        checked = masterEnabled,
                        onCheckedChange = {
                            masterEnabled = it
                            prefs.masterEnabled = it
                        },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = MaterialTheme.colorScheme.primary)
                    )
                }
            }

            // Delivery Channel Settings
            Text("Delivery Preferences", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("In-App Notification Center", style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface))
                        Switch(
                            checked = inAppEnabled,
                            onCheckedChange = {
                                inAppEnabled = it
                                prefs.inAppNotificationsEnabled = it
                            }
                        )
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Android System Push Notifications", style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface))
                        Switch(
                            checked = systemEnabled,
                            onCheckedChange = {
                                systemEnabled = it
                                prefs.systemNotificationsEnabled = it
                            }
                        )
                    }
                }
            }

            // Category Controls
            Text("Notification Categories", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SettingToggleRow("Expiry Alerts", expiryEnabled) {
                        expiryEnabled = it
                        prefs.expiryNotificationsEnabled = it
                    }
                    SettingToggleRow("Low Stock Alerts", lowStockEnabled) {
                        lowStockEnabled = it
                        prefs.lowStockNotificationsEnabled = it
                    }
                    SettingToggleRow("Shopping Reminders", shoppingEnabled) {
                        shoppingEnabled = it
                        prefs.shoppingNotificationsEnabled = it
                    }
                    SettingToggleRow("Household Tasks", tasksEnabled) {
                        tasksEnabled = it
                        prefs.taskNotificationsEnabled = it
                    }
                    SettingToggleRow("Custom Reminders", customEnabled) {
                        customEnabled = it
                        prefs.customRemindersEnabled = it
                    }
                }
            }

            // Expiry Milestone Warning Settings
            Text("Expiry Warning Milestones", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Receive notifications at selected expiry milestones:", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))

                    MilestoneCheckbox("7 Days Before Expiry", exp7) {
                        exp7 = it
                        prefs.expiry7Days = it
                    }
                    MilestoneCheckbox("3 Days Before Expiry", exp3) {
                        exp3 = it
                        prefs.expiry3Days = it
                    }
                    MilestoneCheckbox("1 Day Before Expiry (Tomorrow)", exp1) {
                        exp1 = it
                        prefs.expiry1Day = it
                    }
                    MilestoneCheckbox("On Expiry Date (Today)", exp0) {
                        exp0 = it
                        prefs.expiry0Days = it
                    }
                }
            }

            // Quiet Hours & Sound
            Text("Quiet Hours & Sound", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Quiet Hours (10 PM - 7 AM)", style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface))
                            Text("Suppress system alerts during night", style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                        }
                        Switch(
                            checked = quietHours,
                            onCheckedChange = {
                                quietHours = it
                                prefs.quietHoursEnabled = it
                            }
                        )
                    }
                    HorizontalDivider()
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Notification Sound", style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface))
                        Switch(
                            checked = soundEnabled,
                            onCheckedChange = {
                                soundEnabled = it
                                prefs.soundEnabled = it
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun MilestoneCheckbox(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
        )
        Text(label, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface))
    }
}
