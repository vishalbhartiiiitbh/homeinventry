package com.example.homeinvetry.feature.shopping

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.homeinvetry.data.local.entity.ShoppingItemEntity
import com.example.homeinvetry.ui.theme.*
import com.example.homeinvetry.ui.viewmodel.ShoppingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen(
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier,
    shoppingViewModel: ShoppingViewModel = viewModel()
) {
    val shoppingList by shoppingViewModel.shoppingItems.collectAsState()
    val storageLocationsEntities by shoppingViewModel.storageLocations.collectAsState()
    val locationNames = remember(storageLocationsEntities) {
        if (storageLocationsEntities.isNotEmpty()) storageLocationsEntities.map { it.name }
        else listOf("Pantry", "Kitchen", "Fridge", "Freezer", "Bathroom", "Store Room")
    }

    var selectedFilter by remember { mutableStateOf("All") }
    var newItemText by remember { mutableStateOf("") }

    val pendingItems = shoppingList.filter { !it.isPurchased || it.confirmationStatus == "PENDING" }
    val purchasedItems = shoppingList.filter { it.isPurchased }

    var itemToConfirm by remember { mutableStateOf<ShoppingItemEntity?>(null) }
    var confirmationQueue by remember { mutableStateOf<List<ShoppingItemEntity>>(emptyList()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shopping List", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* Search */ }) {
                        Icon(Icons.Outlined.Search, contentDescription = "Search")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            if (pendingItems.isNotEmpty()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Button(
                        onClick = {
                            if (pendingItems.isNotEmpty()) {
                                confirmationQueue = pendingItems
                                itemToConfirm = pendingItems.first()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(26.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShoppingCart,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mark ${pendingItems.size} Item${if (pendingItems.size > 1) "s" else ""} as Purchased",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Filter Chips Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = selectedFilter == "All",
                        onClick = { selectedFilter = "All" },
                        label = { Text("All (${shoppingList.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    FilterChip(
                        selected = selectedFilter == "Pending",
                        onClick = { selectedFilter = "Pending" },
                        label = { Text("Pending (${pendingItems.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                    FilterChip(
                        selected = selectedFilter == "Purchased",
                        onClick = { selectedFilter = "Purchased" },
                        label = { Text("Purchased (${purchasedItems.size})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primary,
                            selectedLabelColor = Color.White
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            // Quick Add Item Bar
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextField(
                        value = newItemText,
                        onValueChange = { newItemText = it },
                        placeholder = { Text("Add Item to Shopping List...", color = MaterialTheme.colorScheme.onPrimaryContainer) },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                            unfocusedIndicatorColor = Color.Transparent
                        ),
                        modifier = Modifier.weight(1f)
                    )

                    IconButton(
                        onClick = {
                            if (newItemText.isNotBlank()) {
                                shoppingViewModel.addShoppingItem(newItemText.trim())
                                newItemText = ""
                            }
                        },
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // Pending Items List from Room
            if (selectedFilter != "Purchased") {
                items(pendingItems, key = { it.id }) { item ->
                    ShoppingRowCardEntity(
                        item = item,
                        onToggle = {
                            itemToConfirm = item
                        },
                        onDelete = { shoppingViewModel.deleteShoppingItem(item.id) },
                        onConfirmClick = {
                            itemToConfirm = item
                        }
                    )
                }
            }

            // Purchased / Awaiting Confirmation Items
            if (selectedFilter != "Pending" && purchasedItems.isNotEmpty()) {
                item {
                    Text(
                        text = "Purchased History & Confirmations",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        ),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                items(purchasedItems, key = { it.id }) { item ->
                    ShoppingRowCardEntity(
                        item = item,
                        onToggle = { shoppingViewModel.togglePurchased(item) },
                        onDelete = { shoppingViewModel.deleteShoppingItem(item.id) },
                        onConfirmClick = {
                            itemToConfirm = item
                        }
                    )
                }
            }
        }
    }

    // Purchase Quantity Confirmation Dialog
    itemToConfirm?.let { item ->
        ConfirmPurchaseDialog(
            item = item,
            availableLocations = locationNames,
            onConfirm = { actualQty, price, location, expiryDate ->
                shoppingViewModel.confirmPurchaseAndAddToInventory(item, actualQty, price, location, expiryDate)
                
                // Process next in queue if multiple selected
                val remainingQueue = confirmationQueue.drop(1)
                confirmationQueue = remainingQueue
                itemToConfirm = remainingQueue.firstOrNull()
            },
            onCancel = {
                shoppingViewModel.markItemAwaitingConfirmation(item)
                
                val remainingQueue = confirmationQueue.drop(1)
                confirmationQueue = remainingQueue
                itemToConfirm = remainingQueue.firstOrNull()
            }
        )
    }
}

@Composable
fun ShoppingRowCardEntity(
    item: ShoppingItemEntity,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onConfirmClick: () -> Unit
) {
    val isAwaiting = item.isPurchased && item.confirmationStatus == "AWAITING_CONFIRMATION"
    val isCompleted = item.isPurchased && item.confirmationStatus == "COMPLETED"
    val isDark = isSystemInDarkTheme() || ThemeManager.currentThemeMode == ThemeMode.DARK

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(
            containerColor = when {
                isAwaiting -> if (isDark) DarkCardLowStock else LightYellow
                isCompleted -> if (isDark) DarkCardTotalItems else LightGreen
                else -> MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                // Checkbox / Checked Icon
                IconButton(onClick = onToggle, modifier = Modifier.size(28.dp)) {
                    if (item.isPurchased) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Purchased",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.RadioButtonUnchecked,
                            contentDescription = "Pending",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                // Item Emoji Box
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surface),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = item.iconEmoji, fontSize = 22.sp)
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "${item.name} (${item.actualPurchasedQuantity?.let { "${it.toInt()} ${item.unit}" } ?: "${item.requiredQuantity.toInt()} ${item.unit}"})",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textDecoration = if (isCompleted) TextDecoration.LineThrough else TextDecoration.None
                            )
                        )
                    }

                    if (isAwaiting) {
                        Text(
                            text = "Purchased • Awaiting Inventory Confirmation",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color(0xFFE67E22), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        )
                    } else if (isCompleted) {
                        Text(
                            text = "Completed • Added to Inventory",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.primary, fontSize = 11.sp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isAwaiting) {
                    Button(
                        onClick = onConfirmClick,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text("Add to Inventory", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}
