package com.example.homeinvetry.feature.about

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.HelpOutline
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homeinvetry.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportHelpScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Support & Help Center", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                .background(AppBackground)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = LightGreen,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Outlined.HelpOutline, contentDescription = null, tint = PrimaryGreen, modifier = Modifier.size(32.dp))
                    Column {
                        Text("How can we help you?", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = PrimaryGreenDark))
                        Text("Search answers, troubleshooting & contact support", style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))
                    }
                }
            }

            // Contact Support Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Contact Support & Feedback", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text("Support Email: support@homestock.app", style = MaterialTheme.typography.bodyMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))

                    Button(
                        onClick = {
                            val intent = Intent(Intent.ACTION_SENDTO).apply {
                                data = Uri.parse("mailto:support@homestock.app")
                                putExtra(Intent.EXTRA_SUBJECT, "HomeStock Android Support Request")
                            }
                            try {
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // No email app
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Outlined.Email, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Send Email / Report a Problem")
                    }
                }
            }

            // Frequently Asked Questions & Troubleshooting
            Text("Troubleshooting & FAQs", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))

            FaqExpandableCard("Notifications are not appearing?", "Ensure POST_NOTIFICATIONS permission is allowed in App System Settings. Also check Settings -> Notifications & Device Alerts in HomeStock to ensure System Notifications and Quiet Hours are properly configured.")
            FaqExpandableCard("Dashboard statistics are incorrect?", "Dashboard stats reflect live Room database totals. Total Items counts unique products. Discarding expired batches or updating minimum stock updates dashboard counters automatically in real time.")
            FaqExpandableCard("Shopping purchase not updating inventory?", "When marking a shopping item as purchased, tap 'Confirm & Add to Inventory' in the confirmation dialog. Ensure actual quantity is > 0 and a storage location is selected.")
            FaqExpandableCard("Expiry reminders not working?", "Check that products have valid expiry dates (YYYY-MM-DD). Expiry notifications trigger at 5 days, 2 days, and on the expiry date via background WorkManager.")
            FaqExpandableCard("How does offline mode work?", "HomeStock operates 100% locally on your Android device using Room database. No internet connection is required for day-to-day inventory management.")
        }
    }
}

@Composable
fun FaqExpandableCard(question: String, answer: String) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { expanded = !expanded },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(question, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), modifier = Modifier.weight(1f))
                Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, contentDescription = null, tint = SecondaryText)
            }
            AnimatedVisibility(visible = expanded) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(answer, style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText, lineHeight = 18.sp))
                }
            }
        }
    }
}
