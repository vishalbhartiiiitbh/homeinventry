package com.example.homeinvetry.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.homeinvetry.data.local.HomeStockDatabase
import com.example.homeinvetry.data.local.entity.*
import com.example.homeinvetry.data.repository.*
import com.example.homeinvetry.domain.usecase.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HomeStockDatabase.getDatabase(application)
    private val inventoryRepo = InventoryRepository(db.inventoryDao(), db.stockBatchDao(), db.stockTransactionDao(), db.storageLocationDao())
    private val shoppingRepo = ShoppingRepository(db.shoppingDao())
    private val reminderRepo = ReminderRepository(db.reminderDao())

    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    // 1. Total Items: Count of unique products across all storage locations
    val totalItemsCount = inventoryRepo.getAllItems().map { items ->
        items.size
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // 2. Low Stock: Count of unique products where current stock <= minimum stock and stock > 0
    val lowStockCount = inventoryRepo.getAllItems().map { items ->
        items.count { it.quantity <= it.minStock && it.quantity > 0 }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // 3. Expiring Soon: Count of unique products expiring within 7 days (0 <= days <= 7) and stock > 0
    val expiringCount = inventoryRepo.getAllItems().map { items ->
        val todayStr = sdf.format(Date())
        val todayDate = try { sdf.parse(todayStr) } catch (e: Exception) { Date() }

        items.count { item ->
            if (item.expiryDate.isNotBlank() && item.quantity > 0 && item.productType == "PERISHABLE") {
                try {
                    val expDate = sdf.parse(item.expiryDate.trim())
                    if (expDate != null && todayDate != null) {
                        val diffMillis = expDate.time - todayDate.time
                        val days = TimeUnit.MILLISECONDS.toDays(diffMillis)
                        days in 0..7
                    } else false
                } catch (e: Exception) { false }
            } else false
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // 4. Expired Items: Count of unique perishable products where expiry date < today and stock > 0
    val expiredItemsCount = inventoryRepo.getAllItems().map { items ->
        val todayStr = sdf.format(Date())
        val todayDate = try { sdf.parse(todayStr) } catch (e: Exception) { Date() }

        items.count { item ->
            if (item.expiryDate.isNotBlank() && item.quantity > 0 && item.productType == "PERISHABLE") {
                try {
                    val expDate = sdf.parse(item.expiryDate.trim())
                    if (expDate != null && todayDate != null) {
                        val diffMillis = expDate.time - todayDate.time
                        val days = TimeUnit.MILLISECONDS.toDays(diffMillis)
                        days < 0 || item.status == "EXPIRED"
                    } else false
                } catch (e: Exception) { false }
            } else false
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val pendingShoppingCount = shoppingRepo.getAllShoppingItems().map { items -> items.count { !it.isPurchased || it.confirmationStatus == "AWAITING_CONFIRMATION" } }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val storageLocations = inventoryRepo.getAllLocations().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val lowStockItems = inventoryRepo.getLowStockItems().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expiringItems = inventoryRepo.getExpiringItems().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val upcomingReminders = reminderRepo.getAllReminders().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expiredItemsList: StateFlow<List<InventoryItemEntity>> = inventoryRepo.getAllItems().map { items ->
        val todayStr = sdf.format(Date())
        val todayDate = try { sdf.parse(todayStr) } catch (e: Exception) { Date() }

        items.filter { item ->
            if (item.expiryDate.isNotBlank() && item.quantity > 0 && item.productType == "PERISHABLE") {
                try {
                    val expDate = sdf.parse(item.expiryDate.trim())
                    if (expDate != null && todayDate != null) {
                        val diffMillis = expDate.time - todayDate.time
                        val days = TimeUnit.MILLISECONDS.toDays(diffMillis)
                        days < 0 || item.status == "EXPIRED"
                    } else false
                } catch (e: Exception) { false }
            } else false
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun discardExpiredItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            inventoryRepo.insertTransaction(
                StockTransactionEntity(
                    itemId = item.id,
                    transactionType = "DISCARD",
                    quantityChange = -item.quantity,
                    unit = item.unit,
                    notes = "Discarded expired stock of ${item.name} (${item.quantity} ${item.unit})."
                )
            )
            inventoryRepo.updateItem(item.copy(quantity = 0.0, status = "EXPIRED"))
        }
    }

    fun saveVoiceItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            inventoryRepo.insertItem(item)
            inventoryRepo.insertBatch(
                StockBatchEntity(
                    itemId = item.id,
                    batchNumber = "BATCH-01",
                    quantity = item.quantity,
                    unit = item.unit,
                    purchaseDate = "Today",
                    expiryDate = "2026-12-31"
                )
            )
        }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class InventoryViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HomeStockDatabase.getDatabase(application)
    val inventoryRepo = InventoryRepository(db.inventoryDao(), db.stockBatchDao(), db.stockTransactionDao(), db.storageLocationDao())

    val selectedLocation = MutableStateFlow("All")

    val inventoryItems: StateFlow<List<InventoryItemEntity>> = selectedLocation.flatMapLatest { loc ->
        when (loc.uppercase()) {
            "ALL", "", "ALL INVENTORIES" -> inventoryRepo.getAllItems()
            "LOW_STOCK" -> inventoryRepo.getAllItems().map { items ->
                items.filter { it.quantity <= it.minStock && it.quantity > 0 }
            }
            "EXPIRING" -> inventoryRepo.getAllItems().map { items ->
                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val todayStr = sdf.format(Date())
                val todayDate = try { sdf.parse(todayStr) } catch (e: Exception) { Date() }

                items.filter { item ->
                    if (item.expiryDate.isNotBlank() && item.quantity > 0 && item.productType == "PERISHABLE") {
                        try {
                            val expDate = sdf.parse(item.expiryDate.trim())
                            if (expDate != null && todayDate != null) {
                                val diffMillis = expDate.time - todayDate.time
                                val days = TimeUnit.MILLISECONDS.toDays(diffMillis)
                                days in 0..7
                            } else false
                        } catch (e: Exception) { false }
                    } else false
                }
            }
            else -> inventoryRepo.getItemsByLocation(loc)
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storageLocations: StateFlow<List<StorageLocationEntity>> = inventoryRepo.getAllLocations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectLocation(location: String) {
        selectedLocation.value = location
    }

    fun deleteItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            inventoryRepo.deleteItem(item)
        }
    }

    fun createLocation(name: String) {
        viewModelScope.launch {
            inventoryRepo.insertLocation(name)
        }
    }

    fun deleteLocation(name: String) {
        viewModelScope.launch {
            inventoryRepo.deleteLocationByName(name)
        }
    }
}

class ShoppingViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HomeStockDatabase.getDatabase(application)
    private val shoppingRepo = ShoppingRepository(db.shoppingDao())
    private val inventoryRepo = InventoryRepository(db.inventoryDao(), db.stockBatchDao(), db.stockTransactionDao(), db.storageLocationDao())

    val shoppingItems: StateFlow<List<ShoppingItemEntity>> = shoppingRepo.getAllShoppingItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val storageLocations: StateFlow<List<StorageLocationEntity>> = inventoryRepo.getAllLocations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun togglePurchased(item: ShoppingItemEntity) {
        viewModelScope.launch {
            val newIsPurchased = !item.isPurchased
            val newStatus = if (newIsPurchased) "AWAITING_CONFIRMATION" else "PENDING"
            shoppingRepo.updateShoppingItem(item.copy(isPurchased = newIsPurchased, confirmationStatus = newStatus))
        }
    }

    fun markItemAwaitingConfirmation(item: ShoppingItemEntity) {
        viewModelScope.launch {
            shoppingRepo.updateShoppingItem(
                item.copy(
                    isPurchased = true,
                    confirmationStatus = "AWAITING_CONFIRMATION",
                    purchasedAt = System.currentTimeMillis()
                )
            )
        }
    }

    fun confirmPurchaseAndAddToInventory(
        item: ShoppingItemEntity,
        actualQty: Double,
        price: Double,
        location: String,
        expiryDate: String
    ) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                db.runInTransaction {
                    val currentShoppingItem = db.shoppingDao().getShoppingItemByIdSync(item.id)
                    if (currentShoppingItem != null && currentShoppingItem.confirmationStatus == "COMPLETED") {
                        return@runInTransaction // Idempotency check: Already confirmed
                    }

                    val targetItemId = item.id.removePrefix("auto_")
                    val existingItem = db.inventoryDao().getItemByIdSync(targetItemId)

                    val targetItem = if (existingItem != null) {
                        existingItem
                    } else {
                        val allItems = db.inventoryDao().getAllItemsSync()
                        allItems.find { it.name.equals(item.name, ignoreCase = true) }
                    }

                    if (targetItem != null) {
                        // Update existing inventory item
                        val newQty = targetItem.quantity + actualQty
                        val newStatus = if (newQty > targetItem.minStock) "FRESH" else targetItem.status
                        val updated = targetItem.copy(
                            quantity = newQty,
                            batchCount = targetItem.batchCount + 1,
                            status = newStatus,
                            storageLocation = location,
                            purchasePrice = if (price > 0.0) price else targetItem.purchasePrice,
                            expiryDate = if (expiryDate.isNotBlank()) expiryDate else targetItem.expiryDate,
                            updatedAt = System.currentTimeMillis()
                        )
                        db.inventoryDao().updateItem(updated)

                        // Insert new stock batch
                        db.stockBatchDao().insertBatch(
                            StockBatchEntity(
                                itemId = targetItem.id,
                                batchNumber = "BATCH-${System.currentTimeMillis() % 10000}",
                                quantity = actualQty,
                                unit = item.unit,
                                purchaseDate = "Today",
                                expiryDate = if (expiryDate.isNotBlank()) expiryDate else targetItem.expiryDate
                            )
                        )

                        // Insert transaction log
                        db.stockTransactionDao().insertTransaction(
                            StockTransactionEntity(
                                itemId = targetItem.id,
                                transactionType = "PURCHASE",
                                quantityChange = actualQty,
                                unit = item.unit,
                                notes = "Purchased $actualQty ${item.unit} for $location (Price: $$price)."
                            )
                        )
                    } else {
                        // Create new inventory item
                        val newItem = InventoryItemEntity(
                            name = item.name,
                            category = item.category,
                            storageLocation = location,
                            quantity = actualQty,
                            unit = item.unit,
                            purchasePrice = price,
                            expiryDate = expiryDate,
                            status = "FRESH"
                        )
                        db.inventoryDao().insertItem(newItem)

                        db.stockBatchDao().insertBatch(
                            StockBatchEntity(
                                itemId = newItem.id,
                                batchNumber = "BATCH-01",
                                quantity = actualQty,
                                unit = item.unit,
                                purchaseDate = "Today",
                                expiryDate = expiryDate
                            )
                        )

                        db.stockTransactionDao().insertTransaction(
                            StockTransactionEntity(
                                itemId = newItem.id,
                                transactionType = "PURCHASE",
                                quantityChange = actualQty,
                                unit = item.unit,
                                notes = "Purchased $actualQty ${item.unit} for $location."
                            )
                        )
                    }

                    // Complete shopping item
                    db.shoppingDao().updateShoppingItem(
                        item.copy(
                            isPurchased = true,
                            confirmationStatus = "COMPLETED",
                            actualPurchasedQuantity = actualQty,
                            actualPrice = price,
                            purchasedAt = System.currentTimeMillis()
                        )
                    )
                }
            }
        }
    }

    fun addShoppingItem(name: String, qty: Double = 1.0, unit: String = "kg") {
        viewModelScope.launch {
            shoppingRepo.insertShoppingItem(
                ShoppingItemEntity(
                    name = name,
                    requiredQuantity = qty,
                    unit = unit
                )
            )
        }
    }

    fun deleteShoppingItem(id: String) {
        viewModelScope.launch {
            shoppingRepo.deleteShoppingItemById(id)
        }
    }
}

class RemindersViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HomeStockDatabase.getDatabase(application)
    private val reminderRepo = ReminderRepository(db.reminderDao())

    val reminders: StateFlow<List<ReminderEntity>> = reminderRepo.getAllReminders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleReminderCompleted(reminder: ReminderEntity) {
        viewModelScope.launch {
            reminderRepo.updateReminder(reminder.copy(isCompleted = !reminder.isCompleted))
        }
    }

    fun toggleComplete(reminder: ReminderEntity) = toggleReminderCompleted(reminder)

    fun addReminder(title: String, description: String = "", type: String = "TASK", dueDate: String = "Tomorrow") {
        viewModelScope.launch {
            reminderRepo.insertReminder(
                ReminderEntity(
                    title = title,
                    description = description.ifEmpty { "Due $dueDate" },
                    type = type,
                    dueDate = dueDate,
                    iconEmoji = when (type.uppercase()) {
                        "EXPIRY" -> "🥛"
                        "REFILL" -> "🧴"
                        "MAINTENANCE" -> "🚰"
                        else -> "🔔"
                    }
                )
            )
        }
    }

    fun deleteReminder(id: String) {
        viewModelScope.launch {
            reminderRepo.deleteReminderById(id)
        }
    }
}

class AddItemViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HomeStockDatabase.getDatabase(application)
    private val inventoryRepo = InventoryRepository(db.inventoryDao(), db.stockBatchDao(), db.stockTransactionDao(), db.storageLocationDao())

    val storageLocations: StateFlow<List<StorageLocationEntity>> = inventoryRepo.getAllLocations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun getItem(id: String): Flow<InventoryItemEntity?> = inventoryRepo.getItemById(id)

    fun saveItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            inventoryRepo.insertItem(item)
            // Insert initial batch
            inventoryRepo.insertBatch(
                StockBatchEntity(
                    itemId = item.id,
                    batchNumber = "BATCH-01",
                    quantity = item.quantity,
                    unit = item.unit,
                    purchaseDate = "Today",
                    expiryDate = item.expiryDate
                )
            )
        }
    }

    fun updateItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            inventoryRepo.updateItem(item)
        }
    }

    fun createLocation(name: String) {
        viewModelScope.launch {
            inventoryRepo.insertLocation(name)
        }
    }
}

class ItemDetailViewModel(application: Application) : AndroidViewModel(application) {
    private val db = HomeStockDatabase.getDatabase(application)
    private val inventoryRepo = InventoryRepository(db.inventoryDao(), db.stockBatchDao(), db.stockTransactionDao(), db.storageLocationDao())
    private val shoppingRepo = ShoppingRepository(db.shoppingDao())
    private val reminderRepo = ReminderRepository(db.reminderDao())

    private val consumeFefoUseCase = ConsumeStockFefoUseCase(inventoryRepo, shoppingRepo, reminderRepo)
    private val addStockUseCase = AddStockUseCase(inventoryRepo)

    fun getItem(itemId: String): Flow<InventoryItemEntity?> = inventoryRepo.getItemById(itemId)
    fun getBatches(itemId: String): Flow<List<StockBatchEntity>> = inventoryRepo.getBatchesForItem(itemId)
    fun getTransactions(itemId: String): Flow<List<StockTransactionEntity>> = inventoryRepo.getTransactionsForItem(itemId)

    fun consumeStockFefo(itemId: String, qty: Double) {
        viewModelScope.launch {
            consumeFefoUseCase(itemId, qty)
        }
    }

    fun addStock(itemId: String, qty: Double, price: Double = 0.0, expiry: String = "") {
        viewModelScope.launch {
            addStockUseCase(itemId, qty, price, expiry)
        }
    }

    fun deleteItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            inventoryRepo.deleteItem(item)
        }
    }
}
