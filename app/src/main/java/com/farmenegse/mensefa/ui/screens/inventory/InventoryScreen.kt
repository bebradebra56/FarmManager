package com.farmenegse.mensefa.ui.screens.inventory

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InventoryScreen(navController: NavController, viewModel: InventoryViewModel) {
    val state by viewModel.state.collectAsState()
    val filtered = viewModel.filteredItems()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Inventory", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = { viewModel.showAddDialog() }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Item") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (state.lowStockItems.isNotEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("${state.lowStockItems.size} items low on stock: ${state.lowStockItems.joinToString(", ") { it.name }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = state.selectedCategory == "ALL", onClick = { viewModel.setCategory("ALL") }, label = { Text("All") }) }
                items(InventoryCategory.all) { cat ->
                    FilterChip(selected = state.selectedCategory == cat, onClick = { viewModel.setCategory(cat) }, label = { Text(cat) })
                }
            }

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(icon = Icons.Filled.Inventory, title = "No inventory items", subtitle = "Tap + to add items")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(start = 16.dp,end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { item ->
                        InventoryItemCard(item = item, onEdit = { viewModel.startEdit(item) }, onDelete = { viewModel.deleteItem(item) })
                    }
                }
            }
        }
    }
    if (state.showAddDialog) {
        AddInventoryDialog(onDismiss = { viewModel.hideAddDialog() }, onConfirm = { n, cat, qty, unit, min, notes -> viewModel.addItem(n, cat, qty, unit, min, notes) })
    }
    state.editItem?.let { item ->
        EditInventoryDialog(item = item, onDismiss = { viewModel.stopEdit() }, onConfirm = { viewModel.updateItem(it) })
    }
}

@Composable
fun InventoryItemCard(item: InventoryItemEntity, onEdit: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val isLow = item.quantity <= item.minQuantity
    val catColor = when (item.category) {
        InventoryCategory.FEED -> Color(0xFF4E342E)
        InventoryCategory.MEDICINE -> Color(0xFFB71C1C)
        InventoryCategory.EQUIPMENT -> Color(0xFF0D47A1)
        InventoryCategory.BEDDING -> Color(0xFF1B5E20)
        else -> Color(0xFF4A148C)
    }

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(2.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isLow) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(catColor.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Inventory, null, tint = catColor, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(item.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                    if (isLow) StatusChip("LOW", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusChip(item.category, catColor.copy(alpha = 0.12f), catColor)
                    Text("${item.quantity} ${item.unit}", style = MaterialTheme.typography.bodySmall, color = if (isLow) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (item.notes.isNotEmpty()) Text(item.notes, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.MoreVert, null, modifier = Modifier.size(16.dp)) }
        }
        if (expanded) {
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = { onEdit(); expanded = false }) { Text("Edit") }
                TextButton(onClick = { onDelete(); expanded = false }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddInventoryDialog(onDismiss: () -> Unit, onConfirm: (String, String, Float, String, Float, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf(InventoryCategory.OTHER) }
    var qty by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("kg") }
    var minQty by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var catExpanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Inventory Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                    OutlinedTextField(value = cat, onValueChange = {}, readOnly = true, label = { Text("Category") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        InventoryCategory.all.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { cat = c; catExpanded = false }) }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity *") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, modifier = Modifier.weight(1f), singleLine = true)
                }
                OutlinedTextField(value = minQty, onValueChange = { minQty = it }, label = { Text("Min Quantity") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank() && qty.isNotBlank()) onConfirm(name.trim(), cat, qty.toFloatOrNull() ?: 0f, unit, minQty.toFloatOrNull() ?: 0f, notes.trim()) }, enabled = name.isNotBlank() && qty.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditInventoryDialog(item: InventoryItemEntity, onDismiss: () -> Unit, onConfirm: (InventoryItemEntity) -> Unit) {
    var qty by remember { mutableStateOf(item.quantity.toString()) }
    var minQty by remember { mutableStateOf(item.minQuantity.toString()) }
    var notes by remember { mutableStateOf(item.notes) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${item.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Quantity (${item.unit})") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = minQty, onValueChange = { minQty = it }, label = { Text("Min Quantity") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = { Button(onClick = { onConfirm(item.copy(quantity = qty.toFloatOrNull() ?: item.quantity, minQuantity = minQty.toFloatOrNull() ?: item.minQuantity, notes = notes)) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
