package com.example.homeinvetry.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.homeinvetry.core.ui.HomeStockHeader
import com.example.homeinvetry.core.ui.MetricCard
import com.example.homeinvetry.core.ui.QuickActionButton
import com.example.homeinvetry.ui.theme.*
import com.example.homeinvetry.ui.viewmodel.DashboardViewModel

@Composable
fun HomeScreen(
    onNavigateToInventory: (storageLocation: String?) -> Unit,
    onNavigateToShopping: () -> Unit,
    onNavigateToReminders: () -> Unit,
    onNavigateToAddItem: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onNavigateToItemDetail: (itemId: String) -> Unit,
    onNavigateToExpiredItems: () -> Unit = {},
    modifier: Modifier = Modifier,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    val totalItems by dashboardViewModel.totalItemsCount.collectAsState()
    val lowStockCount by dashboardViewModel.lowStockCount.collectAsState()
    val expiringCount by dashboardViewModel.expiringCount.collectAsState()
    val expiredCount by dashboardViewModel.expiredItemsCount.collectAsState()
    val pendingShoppingCount by dashboardViewModel.pendingShoppingCount.collectAsState()

    val storageLocations by dashboardViewModel.storageLocations.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(AppBackground)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Logo Header
        HomeStockHeader(
            onNotificationClick = onNavigateToReminders,
            onSearchClick = onNavigateToSearch
        )

        // Greeting Header
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Good Morning!",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp
                )
            )
            Text(
                text = "Your household at a glance 👋",
                style = MaterialTheme.typography.bodyMedium.copy(color = SecondaryText)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // 2x2 Metric Summary Grid from Room DB
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    value = "$totalItems",
                    title = "Total Items",
                    icon = Icons.Default.Category,
                    containerColor = LightGreen,
                    iconBgColor = Color.White,
                    iconTint = PrimaryGreen,
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToInventory(null) }
                )
                MetricCard(
                    value = "$lowStockCount",
                    title = "Low Stock",
                    icon = Icons.Default.WarningAmber,
                    containerColor = LightYellow,
                    iconBgColor = Color.White,
                    iconTint = Color(0xFFE67E22),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToInventory("LOW_STOCK") }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MetricCard(
                    value = "$expiringCount",
                    title = "Expiring Soon",
                    icon = Icons.Default.MedicalServices,
                    containerColor = LightYellow,
                    iconBgColor = Color.White,
                    iconTint = Color(0xFFE74C3C),
                    modifier = Modifier.weight(1f),
                    onClick = { onNavigateToInventory("EXPIRING") }
                )
                MetricCard(
                    value = "$expiredCount",
                    title = "Expired Items",
                    icon = Icons.Default.ReportProblem,
                    containerColor = LightRed,
                    iconBgColor = Color.White,
                    iconTint = Color(0xFFC0392B),
                    modifier = Modifier.weight(1f),
                    onClick = onNavigateToExpiredItems
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Storage Locations Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Storage Locations",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )
            TextButton(onClick = { onNavigateToInventory(null) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "View All",
                        style = MaterialTheme.typography.labelLarge.copy(
                            color = PrimaryGreen,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.ArrowForward,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Storage Locations 2x2 Grid from Room DB
        val defaultLocations = listOf("Freezer", "Fridge", "Kitchen", "Store Room", "Bathroom", "Pantry")
        val activeLocationsList = remember(storageLocations) {
            if (storageLocations.isNotEmpty()) storageLocations.map { it.name }.take(4)
            else defaultLocations.take(4)
        }

        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val chunked = activeLocationsList.chunked(2)
            chunked.forEach { rowLocations ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowLocations.forEach { locationName ->
                        val (bgColor, icon) = when (locationName.lowercase()) {
                            "freezer" -> Pair(LightYellow, Icons.Default.AcUnit)
                            "fridge" -> Pair(LightGreen, Icons.Default.AcUnit)
                            "kitchen" -> Pair(LightBlue, Icons.Default.Countertops)
                            "store room" -> Pair(Color(0xFFE0F7FA), Icons.Default.Inventory2)
                            "bathroom" -> Pair(LightYellow, Icons.Default.Bathtub)
                            else -> Pair(LightGreen, Icons.Default.Kitchen)
                        }

                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onNavigateToInventory(locationName) },
                            colors = CardDefaults.cardColors(containerColor = bgColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = locationName,
                                            tint = PrimaryGreen,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = locationName,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "Location",
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                color = SecondaryText,
                                                fontSize = 12.sp
                                            )
                                        )
                                    }
                                }
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = SecondaryText,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (rowLocations.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Actions Section
        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            Text(
                text = "Quick Actions",
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            )
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                QuickActionButton(
                    title = "Add Item",
                    icon = Icons.Default.Add,
                    containerColor = LightGreen,
                    iconTint = PrimaryGreenDark,
                    onClick = onNavigateToAddItem,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = "Search",
                    icon = Icons.Outlined.Search,
                    containerColor = LightGreen,
                    iconTint = PrimaryGreenDark,
                    onClick = onNavigateToSearch,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = "Shopping",
                    icon = Icons.Default.ShoppingCart,
                    containerColor = LightGreen,
                    iconTint = PrimaryGreenDark,
                    onClick = onNavigateToShopping,
                    modifier = Modifier.weight(1f)
                )
                QuickActionButton(
                    title = "Add Task",
                    icon = Icons.Default.CalendarToday,
                    containerColor = LightGreen,
                    iconTint = PrimaryGreenDark,
                    onClick = onNavigateToReminders,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}
