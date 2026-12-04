package com.example.homeinvetry.feature.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.homeinvetry.data.local.entity.InventoryItemEntity
import com.example.homeinvetry.ui.theme.*
import com.example.homeinvetry.ui.viewmodel.AddItemViewModel
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    initialLocationName: String? = null,
    editItemId: String? = null,
    onNavigateBack: () -> Unit,
    onItemSaved: (InventoryItemEntity) -> Unit,
    modifier: Modifier = Modifier,
    addItemViewModel: AddItemViewModel = viewModel()
) {
    val context = LocalContext.current

    val existingItemState by remember(editItemId) {
        if (!editItemId.isNullOrBlank()) addItemViewModel.getItem(editItemId)
        else mutableStateOf(null)
    }.let {
        if (!editItemId.isNullOrBlank()) addItemViewModel.getItem(editItemId).collectAsState(initial = null)
        else remember { mutableStateOf(null) }
    }

    var productType by remember { mutableStateOf("PERISHABLE") } // PERISHABLE, NON_PERISHABLE
    var name by remember { mutableStateOf("") }
    var brand by remember { mutableStateOf("") }

    val perishableCategories = listOf("Rice", "Wheat Flour", "Sugar", "Salt", "Pulses", "Cooking Oil", "Milk", "Vegetables", "Fruits", "Bakery Products", "Dairy Products", "Snacks", "Beverages", "Other Food Items")
    val nonPerishableCategories = listOf("Clothes", "Shoes", "Bags", "Furniture", "Electronics", "Mobile Accessories", "Kitchen Appliances", "Utensils", "Tools", "Books", "Cleaning Equipment", "Household Accessories", "Other Household Items")

    var categoryInput by remember { mutableStateOf(perishableCategories.first()) }

    val storageLocationsEntities by addItemViewModel.storageLocations.collectAsState()
    val locationsList = remember(storageLocationsEntities) {
        val filtered = if (storageLocationsEntities.isNotEmpty()) {
            storageLocationsEntities.map { it.name }.filter { !it.equals("All", ignoreCase = true) && !it.equals("All Inventories", ignoreCase = true) }
        } else {
            listOf("Pantry", "Kitchen", "Fridge", "Freezer", "Bathroom", "Store Room", "Wardrobe", "Bedroom", "Living Room", "Office", "Garage")
        }
        filtered.toMutableStateList()
    }

    var selectedLocationName by remember(initialLocationName, locationsList) {
        mutableStateOf(
            if (initialLocationName.isNullOrBlank() || initialLocationName.equals("All", ignoreCase = true) || initialLocationName.equals("All Inventories", ignoreCase = true)) {
                locationsList.firstOrNull() ?: "Pantry"
            } else {
                initialLocationName
            }
        )
    }
    var showCreateLocationDialog by remember { mutableStateOf(false) }
    var newLocationInput by remember { mutableStateOf("") }

    var subLocation by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1.0") }
    var unit by remember { mutableStateOf("kg") }

    // Optional Stock Alerts & Price for Non-Perishables
    var minStock by remember { mutableStateOf("") }
    var bufferStock by remember { mutableStateOf("") }
    var purchasePrice by remember { mutableStateOf("") }
    var shelfLifeDays by remember { mutableStateOf("") }

    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    var expiryDate by remember { mutableStateOf(sdf.format(Date(System.currentTimeMillis() + 30L * 24 * 3600 * 1000))) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var notes by remember { mutableStateOf("") }
    var barcode by remember { mutableStateOf("") }

    var expandedCategory by remember { mutableStateOf(false) }
    var expandedLocation by remember { mutableStateOf(false) }
    var expandedUnit by remember { mutableStateOf(false) }

    // Pre-fill existing item fields if editing
    LaunchedEffect(existingItemState) {
        existingItemState?.let { item ->
            productType = item.productType
            name = item.name
            brand = item.brand
            categoryInput = item.category
            selectedLocationName = item.storageLocation
            subLocation = item.subLocation
            quantity = item.quantity.toString()
            unit = item.unit
            minStock = if (item.minStock > 0.0) item.minStock.toString() else ""
            bufferStock = if (item.bufferStock > 0.0) item.bufferStock.toString() else ""
            purchasePrice = if (item.purchasePrice > 0.0) item.purchasePrice.toString() else ""
            expiryDate = if (item.expiryDate.isNotBlank()) item.expiryDate else expiryDate
            shelfLifeDays = if (item.shelfLifeDays > 0) item.shelfLifeDays.toString() else ""
            notes = item.notes
            barcode = item.barcode
        }
    }

    val activeCategories = if (productType == "PERISHABLE") perishableCategories else nonPerishableCategories
    val unitsList = if (productType == "PERISHABLE") listOf("kg", "g", "litre", "ml", "packets", "boxes", "bottles", "cans") else listOf("pieces", "items", "sets", "pairs", "boxes", "packets", "units")

    val barcodeScanner = remember(context) {
        val options = GmsBarcodeScannerOptions.Builder()
            .allowManualInput()
            .build()
        GmsBarcodeScanning.getClient(context, options)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (editItemId != null) "Edit Inventory Item" else "Add Inventory Item", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        },
        bottomBar = {
            Surface(shadowElevation = 8.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            if (name.isNotBlank()) {
                                val qtyVal = quantity.toDoubleOrNull() ?: 1.0
                                val minVal = if (minStock.isBlank()) 0.0 else (minStock.toDoubleOrNull() ?: 0.0)
                                val bufVal = if (bufferStock.isBlank()) 0.0 else (bufferStock.toDoubleOrNull() ?: 0.0)
                                val statusVal = if (minVal > 0.0 && qtyVal <= minVal) "LOW_STOCK" else "FRESH"

                                val itemToSave = InventoryItemEntity(
                                    id = editItemId ?: java.util.UUID.randomUUID().toString(),
                                    name = name.trim(),
                                    brand = brand.trim(),
                                    productType = productType,
                                    category = categoryInput.trim(),
                                    storageLocation = selectedLocationName,
                                    subLocation = subLocation.trim(),
                                    quantity = qtyVal,
                                    minStock = minVal,
                                    bufferStock = bufVal,
                                    unit = unit,
                                    expiryDate = if (productType == "PERISHABLE") expiryDate else "",
                                    shelfLifeDays = if (productType == "PERISHABLE") shelfLifeDays.toIntOrNull() ?: 0 else 0,
                                    purchasePrice = purchasePrice.toDoubleOrNull() ?: 0.0,
                                    status = statusVal,
                                    notes = notes.trim(),
                                    barcode = barcode.trim()
                                )

                                if (editItemId != null) {
                                    addItemViewModel.updateItem(itemToSave)
                                } else {
                                    addItemViewModel.saveItem(itemToSave)
                                }
                                onItemSaved(itemToSave)
                                onNavigateBack()
                            }
                        },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                    ) {
                        Text("Save Product", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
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
            // Product Type Selector (Perishable vs Non-Perishable)
            Text("Product Classification", style = MaterialTheme.typography.titleMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                FilterChip(
                    selected = productType == "PERISHABLE",
                    onClick = {
                        productType = "PERISHABLE"
                        categoryInput = perishableCategories.first()
                        unit = "kg"
                        minStock = "1.0"
                    },
                    label = { Text("🥦 Perishable (Food / Expiry)") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryGreen,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
                FilterChip(
                    selected = productType == "NON_PERISHABLE",
                    onClick = {
                        productType = "NON_PERISHABLE"
                        categoryInput = nonPerishableCategories.first()
                        unit = "pieces"
                        minStock = ""
                        bufferStock = ""
                    },
                    label = { Text("📦 Non-Perishable") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PrimaryGreen,
                        selectedLabelColor = Color.White
                    ),
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                )
            }

            // Basic Details Section
            Text("Product Details", style = MaterialTheme.typography.titleMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Product Name *") },
                placeholder = { Text(if (productType == "PERISHABLE") "e.g. Basmati Rice" else "e.g. Cotton T-Shirt") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            OutlinedTextField(
                value = brand,
                onValueChange = { brand = it },
                label = { Text("Brand / Manufacturer") },
                placeholder = { Text(if (productType == "PERISHABLE") "e.g. India Gate" else "e.g. Nike / Philips") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Category Selector Dropdown & Custom Category Typing
            ExposedDropdownMenuBox(
                expanded = expandedCategory,
                onExpandedChange = { expandedCategory = !expandedCategory }
            ) {
                OutlinedTextField(
                    value = categoryInput,
                    onValueChange = { categoryInput = it },
                    label = { Text("Category (Select or Type Custom)") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedCategory) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedCategory,
                    onDismissRequest = { expandedCategory = false }
                ) {
                    activeCategories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                categoryInput = cat
                                expandedCategory = false
                            }
                        )
                    }
                }
            }

            // Location Selector & Create Location
            Text("Storage Location", style = MaterialTheme.typography.titleMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExposedDropdownMenuBox(
                    expanded = expandedLocation,
                    onExpandedChange = { expandedLocation = !expandedLocation },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = selectedLocationName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Storage Location *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLocation) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedLocation,
                        onDismissRequest = { expandedLocation = false }
                    ) {
                        locationsList.forEach { locName ->
                            DropdownMenuItem(
                                text = { Text(locName) },
                                onClick = {
                                    selectedLocationName = locName
                                    expandedLocation = false
                                }
                            )
                        }
                    }
                }

                IconButton(
                    onClick = { showCreateLocationDialog = true },
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .size(48.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Location", tint = PrimaryGreen)
                }
            }

            OutlinedTextField(
                value = subLocation,
                onValueChange = { subLocation = it },
                label = { Text("Exact Sub-Location / Shelf / Box") },
                placeholder = { Text("e.g. Shelf 2, Box B") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            // Quantities & Alert Settings
            Text("Stock & Quantity Management", style = MaterialTheme.typography.titleMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Current Qty *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                ExposedDropdownMenuBox(
                    expanded = expandedUnit,
                    onExpandedChange = { expandedUnit = !expandedUnit },
                    modifier = Modifier.weight(1f)
                ) {
                    OutlinedTextField(
                        value = unit,
                        onValueChange = { unit = it },
                        label = { Text("Unit") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedUnit) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedUnit,
                        onDismissRequest = { expandedUnit = false }
                    ) {
                        unitsList.forEach { u ->
                            DropdownMenuItem(
                                text = { Text(u) },
                                onClick = {
                                    unit = u
                                    expandedUnit = false
                                }
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = minStock,
                    onValueChange = { minStock = it },
                    label = { Text(if (productType == "NON_PERISHABLE") "Minimum Stock Alert (Optional)" else "Minimum Stock Alert") },
                    placeholder = { Text("Optional") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = bufferStock,
                    onValueChange = { bufferStock = it },
                    label = { Text(if (productType == "NON_PERISHABLE") "Target Stock (Optional)" else "Target Buffer Stock") },
                    placeholder = { Text("Optional") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Conditional Expiry Section for Perishable Products
            if (productType == "PERISHABLE") {
                Text("Expiry & Shelf Life (Perishable)", style = MaterialTheme.typography.titleMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        OutlinedTextField(
                            value = expiryDate,
                            onValueChange = { expiryDate = it },
                            label = { Text("Expiry Date *") },
                            readOnly = true,
                            trailingIcon = {
                                IconButton(onClick = { showDatePickerDialog = true }) {
                                    Icon(Icons.Default.CalendarToday, contentDescription = "Pick Expiry Date from Calendar", tint = PrimaryGreen)
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { showDatePickerDialog = true },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = shelfLifeDays,
                        onValueChange = { shelfLifeDays = it },
                        label = { Text("Shelf Life (Days)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }

            // Price & Barcode
            Text("Price & Barcode", style = MaterialTheme.typography.titleMedium.copy(color = PrimaryGreen, fontWeight = FontWeight.Bold))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = purchasePrice,
                    onValueChange = { purchasePrice = it },
                    label = { Text("Purchase Price ($) (Optional)") },
                    placeholder = { Text("0.00") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = barcode,
                    onValueChange = { barcode = it },
                    label = { Text("Barcode (Optional)") },
                    placeholder = { Text("8901234567890") },
                    trailingIcon = {
                        IconButton(onClick = {
                            try {
                                barcodeScanner.startScan()
                                    .addOnSuccessListener { barcodeObj ->
                                        val raw = barcodeObj.rawValue
                                        if (!raw.isNullOrBlank()) {
                                            barcode = raw
                                        }
                                    }
                            } catch (e: Exception) {
                                // Scanner fallback
                            }
                        }) {
                            Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Barcode", tint = PrimaryGreen)
                        }
                    },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Notes / Usage Instructions (Optional)") },
                placeholder = { Text("e.g. Dry clean only, store in dark place...") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )
        }
    }

    // Material 3 Calendar Date Picker Dialog
    if (showDatePickerDialog) {
        DatePickerDialog(
            onDismissRequest = { showDatePickerDialog = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        expiryDate = sdf.format(Date(millis))
                    }
                    showDatePickerDialog = false
                }) {
                    Text("Select Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePickerDialog = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Create New Location Dialog
    if (showCreateLocationDialog) {
        AlertDialog(
            onDismissRequest = { showCreateLocationDialog = false },
            title = { Text("Create New Storage Location") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Enter a name for your new household location.", style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = newLocationInput,
                        onValueChange = { newLocationInput = it },
                        label = { Text("Location Name *") },
                        placeholder = { Text("e.g. Wardrobe, Garage") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newLocationInput.isNotBlank()) {
                            val created = newLocationInput.trim()
                            addItemViewModel.createLocation(created)
                            locationsList.add(created)
                            selectedLocationName = created
                            newLocationInput = ""
                            showCreateLocationDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text("Create Location")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateLocationDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
