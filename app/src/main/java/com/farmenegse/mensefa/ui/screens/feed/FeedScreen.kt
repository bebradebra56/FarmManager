package com.farmenegse.mensefa.ui.screens.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
fun FeedScreen(navController: NavController, viewModel: FeedViewModel) {
    val state by viewModel.state.collectAsState()
    var selectedTab by remember { mutableStateOf(0) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Feed Manager", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "Back") } },
                actions = {
                    when (selectedTab) {
                        0 -> IconButton(onClick = { viewModel.showAddTypeDialog() }) { Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.onPrimary) }
                        1 -> IconButton(onClick = { viewModel.showAddRecordDialog() }) { Icon(Icons.Filled.Add, null, tint = MaterialTheme.colorScheme.onPrimary) }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Stock") })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Records") })
            }
            when (selectedTab) {
                0 -> FeedStockTab(state, viewModel)
                1 -> FeedRecordsTab(state, viewModel)
            }
        }
    }

    if (state.showAddTypeDialog) {
        AddFeedTypeDialog(onDismiss = { viewModel.hideAddTypeDialog() }, onConfirm = { n, t, u -> viewModel.addFeedType(n, t, u) })
    }
    if (state.showAddRecordDialog) {
        AddFeedRecordDialog(feedTypes = state.feedTypes, flocks = state.flocks, onDismiss = { viewModel.hideAddRecordDialog() }, onConfirm = { tid, fid, amt, notes -> viewModel.addFeedRecord(tid, fid, amt, notes) })
    }
    if (state.showStockDialog) {
        UpdateStockDialog(feedTypes = state.feedTypes, feedStock = state.feedStock, onDismiss = { viewModel.hideStockDialog() }, onConfirm = { tid, qty -> viewModel.updateStock(tid, qty) })
    }
}

@Composable
fun FeedStockTab(state: FeedUiState, viewModel: FeedViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (state.feedTypes.isEmpty()) {
            item { EmptyState(icon = Icons.Filled.LocalDining, title = "No feed types", subtitle = "Tap + to add a feed type") }
        } else {
            items(state.feedTypes, key = { it.id }) { feedType ->
                val stock = viewModel.getStockForType(feedType.id)
                FeedStockCard(
                    feedType = feedType,
                    stock = stock,
                    onUpdateStock = { viewModel.showStockDialog() }
                )
            }
        }
        item { Spacer(Modifier.height(80.dp)) }
    }
}

@Composable
fun FeedStockCard(feedType: FeedTypeEntity, stock: FeedStockEntity?, onUpdateStock: () -> Unit) {
    val qty = stock?.quantityKg ?: 0f
    val isLow = qty in 0.01f..5f
    val isEmpty = qty <= 0f
    val stockColor = when {
        isEmpty -> MaterialTheme.colorScheme.error
        isLow -> Color(0xFFE65100)
        else -> Color(0xFF1B5E20)
    }
    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.elevatedCardElevation(2.dp)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(48.dp).clip(CircleShape).background(stockColor.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Grass, null, tint = stockColor, modifier = Modifier.size(24.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(feedType.name, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold))
                    StatusChip(feedType.type)
                }
                Text(
                    if (isEmpty) "Out of stock" else "${qty}kg remaining",
                    style = MaterialTheme.typography.bodyMedium,
                    color = stockColor
                )
                if (isLow) Text("Low stock — reorder soon", style = MaterialTheme.typography.labelSmall, color = stockColor)
            }
            OutlinedButton(onClick = onUpdateStock, modifier = Modifier.padding(start = 4.dp)) {
                Icon(Icons.Filled.Edit, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Update")
            }
        }
    }
}

@Composable
fun FeedRecordsTab(state: FeedUiState, viewModel: FeedViewModel) {
    if (state.feedRecords.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            EmptyState(icon = Icons.Filled.LocalDining, title = "No feeding records", subtitle = "Tap + to record a feeding")
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.feedRecords, key = { it.id }) { record ->
                ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp), elevation = CardDefaults.elevatedCardElevation(2.dp)) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.LocalDining, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                        }
                        Column(Modifier.weight(1f)) {
                            Text(viewModel.getTypeName(record.feedTypeId), style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                            Text("${record.amountKg}kg  •  ${record.date.toDateString()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFeedTypeDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(FeedCategory.COMPOUND) }
    var unit by remember { mutableStateOf("kg") }
    var typeExpanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Feed Type") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(value = type, onValueChange = {}, readOnly = true, label = { Text("Category") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = typeExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        FeedCategory.all.forEach { t -> DropdownMenuItem(text = { Text(t) }, onClick = { type = t; typeExpanded = false }) }
                    }
                }
                OutlinedTextField(value = unit, onValueChange = { unit = it }, label = { Text("Unit") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank()) onConfirm(name.trim(), type, unit) }, enabled = name.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFeedRecordDialog(feedTypes: List<FeedTypeEntity>, flocks: List<FlockEntity>, onDismiss: () -> Unit, onConfirm: (Long, Long?, Float, String) -> Unit) {
    var selectedType by remember { mutableStateOf(feedTypes.firstOrNull()) }
    var selectedFlock by remember { mutableStateOf<FlockEntity?>(null) }
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var typeExpanded by remember { mutableStateOf(false) }
    var flockExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Feeding") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(value = selectedType?.name ?: "Select Feed", onValueChange = {}, readOnly = true, label = { Text("Feed Type *") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        feedTypes.forEach { t -> DropdownMenuItem(text = { Text(t.name) }, onClick = { selectedType = t; typeExpanded = false }) }
                    }
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount (kg) *") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (flocks.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = flockExpanded, onExpandedChange = { flockExpanded = it }) {
                        OutlinedTextField(value = selectedFlock?.name ?: "All Flocks", onValueChange = {}, readOnly = true, label = { Text("For Flock") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(flockExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                        ExposedDropdownMenu(expanded = flockExpanded, onDismissRequest = { flockExpanded = false }) {
                            DropdownMenuItem(text = { Text("All Flocks") }, onClick = { selectedFlock = null; flockExpanded = false })
                            flocks.forEach { f -> DropdownMenuItem(text = { Text(f.name) }, onClick = { selectedFlock = f; flockExpanded = false }) }
                        }
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = { Button(onClick = { selectedType?.let { t -> amount.toFloatOrNull()?.let { amt -> onConfirm(t.id, selectedFlock?.id, amt, notes) } } }, enabled = selectedType != null && amount.isNotBlank()) { Text("Record") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateStockDialog(feedTypes: List<FeedTypeEntity>, feedStock: List<FeedStockEntity>, onDismiss: () -> Unit, onConfirm: (Long, Float) -> Unit) {
    var selectedType by remember { mutableStateOf(feedTypes.firstOrNull()) }
    var qty by remember { mutableStateOf("") }
    var typeExpanded by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update Stock") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(value = selectedType?.name ?: "", onValueChange = {}, readOnly = true, label = { Text("Feed Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        feedTypes.forEach { t -> DropdownMenuItem(text = { Text(t.name) }, onClick = { selectedType = t; typeExpanded = false }) }
                    }
                }
                OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("New Quantity (kg)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        },
        confirmButton = { Button(onClick = { selectedType?.let { t -> qty.toFloatOrNull()?.let { q -> onConfirm(t.id, q) } } }, enabled = selectedType != null && qty.isNotBlank()) { Text("Update") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
