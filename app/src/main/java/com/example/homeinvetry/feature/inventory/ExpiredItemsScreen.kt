package com.example.homeinvetry.feature.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.homeinvetry.data.local.entity.InventoryItemEntity
import com.example.homeinvetry.ui.theme.*
import com.example.homeinvetry.ui.viewmodel.DashboardViewModel
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpiredItemsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToItemDetail: (itemId: String) -> Unit,
    modifier: Modifier = Modifier,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    val expiredItems by dashboardViewModel.expiredItemsList.collectAsState()
    var itemToDiscard by remember { mutableStateOf<InventoryItemEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFC0392B))
                        Text("Expired Items (${expiredItems.size})", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                    }
                },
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
                .background(MaterialTheme.colorScheme.background)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = LightRed,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFC0392B))
                    Text(
                        text = "These products have passed their expiration date. Discard expired stock safely to record transaction history.",
                        style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF900C3F), fontSize = 12.sp)
                    )
                }
            }

            if (expiredItems.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No expired products in inventory! All items are fresh. 🎉",
                        style = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(expiredItems, key = { it.id }) { item ->
                        ExpiredItemCard(
                            item = item,
                            onDiscard = { itemToDiscard = item }
                        )
                    }
                }
            }
        }
    }

    // Discard Confirmation Dialog
    itemToDiscard?.let { targetItem ->
        AlertDialog(
            onDismissRequest = { itemToDiscard = null },
            title = { Text("Discard Expired Stock?") },
            text = {
                Text(
                    "Are you sure you want to discard ${targetItem.quantity.toInt()} ${targetItem.unit} of '${targetItem.name}'? This will record the discarded quantity in stock transaction history and update Room database.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dashboardViewModel.discardExpiredItem(targetItem)
                        itemToDiscard = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B))
                ) {
                    Text("Discard Stock")
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToDiscard = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ExpiredItemCard(
    item: InventoryItemEntity,
    onDiscard: () -> Unit
) {
    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    val daysAgoText = remember(item.expiryDate) {
        if (item.expiryDate.isBlank()) "Expired"
        else {
            try {
                val exp = sdf.parse(item.expiryDate.trim())
                val todayStr = sdf.format(Date())
                val today = sdf.parse(todayStr)
                if (exp != null && today != null) {
                    val diff = today.time - exp.time
                    val days = TimeUnit.MILLISECONDS.toDays(diff)
                    if (days > 0) "Expired $days day${if (days > 1L) "s" else ""} ago"
                    else "Expired Today"
                } else "Expired"
            } catch (e: Exception) {
                "Expired"
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = LightRed),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.iconEmoji, fontSize = 24.sp)
                }
                Column {
                    Text(text = item.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color(0xFF721C24)))
                    Text(text = "Location: ${item.storageLocation} • Qty: ${item.quantity.toInt()} ${item.unit}", style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFF721C24)))
                    Text(text = "📅 $daysAgoText (${item.expiryDate})", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFC0392B)))
                }
            }

            Button(
                onClick = onDiscard,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC0392B)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Discard", fontSize = 12.sp)
            }
        }
    }
}
