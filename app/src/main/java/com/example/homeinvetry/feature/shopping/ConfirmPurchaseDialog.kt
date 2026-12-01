package com.example.homeinvetry.feature.shopping

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.homeinvetry.data.local.entity.ShoppingItemEntity
import com.example.homeinvetry.ui.theme.PrimaryGreen
import com.example.homeinvetry.ui.theme.SecondaryText
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmPurchaseDialog(
    item: ShoppingItemEntity,
    availableLocations: List<String>,
    onConfirm: (actualQty: Double, price: Double, location: String, expiryDate: String) -> Unit,
    onCancel: () -> Unit
) {
    var actualQty by remember { mutableStateOf(item.requiredQuantity.toString()) }
    var actualPrice by remember { mutableStateOf(if (item.estimatedPrice > 0.0) item.estimatedPrice.toString() else "0.00") }

    val locations = remember(availableLocations) {
        val filtered = availableLocations.filter { !it.equals("All", ignoreCase = true) && !it.equals("All Inventories", ignoreCase = true) }
        if (filtered.isNotEmpty()) filtered else listOf("Pantry", "Kitchen", "Fridge", "Freezer", "Bathroom", "Store Room")
    }
    var selectedLocation by remember { mutableStateOf(if (locations.contains(item.storageLocation)) item.storageLocation else locations.first()) }
    var expandedLocationDropdown by remember { mutableStateOf(false) }

    val sdf = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()) }
    var expiryDate by remember { mutableStateOf(sdf.format(Date(System.currentTimeMillis() + 60L * 24 * 3600 * 1000))) }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onCancel,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.ShoppingCartCheckout, contentDescription = null, tint = PrimaryGreen)
                Text("Confirm Purchase", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        )
                        Text(
                            text = "Planned Qty: ${item.requiredQuantity} ${item.unit}",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f))
                        )
                    }
                }

                Text("How much quantity did you actually purchase?", style = MaterialTheme.typography.bodySmall.copy(color = SecondaryText))

                OutlinedTextField(
                    value = actualQty,
                    onValueChange = {
                        actualQty = it
                        errorMessage = null
                    },
                    label = { Text("Actual Purchased Quantity (${item.unit}) *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errorMessage != null,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(errorMessage!!, style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFFC0392B)))
                }

                // Storage Location Dropdown
                ExposedDropdownMenuBox(
                    expanded = expandedLocationDropdown,
                    onExpandedChange = { expandedLocationDropdown = !expandedLocationDropdown }
                ) {
                    OutlinedTextField(
                        value = selectedLocation,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Destination Storage Location *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedLocationDropdown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedLocationDropdown,
                        onDismissRequest = { expandedLocationDropdown = false }
                    ) {
                        locations.forEach { locName ->
                            DropdownMenuItem(
                                text = { Text(locName) },
                                onClick = {
                                    selectedLocation = locName
                                    expandedLocationDropdown = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = actualPrice,
                    onValueChange = { actualPrice = it },
                    label = { Text("Actual Purchase Price ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = expiryDate,
                        onValueChange = { expiryDate = it },
                        label = { Text("Batch Expiry Date") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { showDatePickerDialog = true }) {
                                Icon(Icons.Default.CalendarToday, contentDescription = "Pick Expiry Date", tint = PrimaryGreen)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showDatePickerDialog = true },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val qty = actualQty.toDoubleOrNull() ?: 0.0
                    val price = actualPrice.toDoubleOrNull() ?: 0.0
                    if (qty <= 0.0) {
                        errorMessage = "Please enter a valid quantity greater than 0"
                    } else {
                        onConfirm(qty, price, selectedLocation, expiryDate)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
            ) {
                Text("Confirm & Add to Inventory")
            }
        },
        dismissButton = {
            TextButton(onClick = onCancel) {
                Text("Later (Awaiting)")
            }
        }
    )

    // Calendar Date Picker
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
}
