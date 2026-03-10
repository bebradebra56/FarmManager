package com.farmenegse.mensefa.ui.screens.eggs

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.farmenegse.mensefa.data.entity.EggRecordEntity
import com.farmenegse.mensefa.data.entity.EggSize
import com.farmenegse.mensefa.data.entity.FlockEntity
import com.farmenegse.mensefa.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EggProductionScreen(navController: NavController, viewModel: EggViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Egg Production", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { viewModel.showAddDialog() },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Record Eggs") }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 80.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Today",
                        value = "${state.todayCount}",
                        icon = Icons.Filled.Egg,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "This Week",
                        value = "${state.weekCount}",
                        icon = Icons.Filled.CalendarToday,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Last 7 Days", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.height(8.dp))
                        LineChart(
                            data = state.chartData,
                            modifier = Modifier.fillMaxWidth().height(140.dp),
                            lineColor = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            state.chartData.takeLast(7).forEach { (label, _) ->
                                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "Collection History") }

            if (state.records.isEmpty()) {
                item {
                    EmptyState(
                        icon = Icons.Filled.Egg,
                        title = "No egg records yet",
                        subtitle = "Tap + to record today's collection"
                    )
                }
            } else {
                items(state.records, key = { it.id }) { record ->
                    EggRecordCard(
                        record = record,
                        flocks = state.flocks,
                        onDelete = { viewModel.deleteRecord(record) }
                    )
                }
            }
        }
    }

    if (state.showAddDialog) {
        AddEggDialog(
            flocks = state.flocks,
            onDismiss = { viewModel.hideAddDialog() },
            onConfirm = { flockId, count, size, defects, notes ->
                viewModel.addEggRecord(flockId, count, size, defects, notes)
            }
        )
    }
}

@Composable
fun EggRecordCard(record: EggRecordEntity, flocks: List<FlockEntity>, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val flockName = flocks.find { it.id == record.flockId }?.name

    ElevatedCard(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.elevatedCardElevation(2.dp)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Egg, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${record.count} eggs", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.primary)
                    StatusChip(record.size)
                    if (record.defectsCount > 0) StatusChip("${record.defectsCount} defects", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                }
                Text(record.collectedAt.toDateTimeString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (flockName != null) Text("From: $flockName", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                if (record.notes.isNotEmpty()) Text(record.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Filled.MoreVert, null, modifier = Modifier.size(16.dp))
            }
        }
        if (expanded) {
            HorizontalDivider()
            TextButton(
                onClick = { onDelete(); expanded = false },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Delete Record") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEggDialog(flocks: List<FlockEntity>, onDismiss: () -> Unit, onConfirm: (Long?, Int, String, Int, String) -> Unit) {
    var count by remember { mutableStateOf("") }
    var size by remember { mutableStateOf(EggSize.MEDIUM) }
    var defects by remember { mutableStateOf("0") }
    var notes by remember { mutableStateOf("") }
    var selectedFlock by remember { mutableStateOf<FlockEntity?>(null) }
    var flockExpanded by remember { mutableStateOf(false) }
    var sizeExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Record Egg Collection") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = count, onValueChange = { count = it.filter { c -> c.isDigit() } }, label = { Text("Number of Eggs *") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                ExposedDropdownMenuBox(expanded = sizeExpanded, onExpandedChange = { sizeExpanded = it }) {
                    OutlinedTextField(value = size, onValueChange = {}, readOnly = true, label = { Text("Egg Size") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = sizeExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = sizeExpanded, onDismissRequest = { sizeExpanded = false }) {
                        EggSize.all.forEach { s -> DropdownMenuItem(text = { Text(s) }, onClick = { size = s; sizeExpanded = false }) }
                    }
                }
                OutlinedTextField(value = defects, onValueChange = { defects = it.filter { c -> c.isDigit() } }, label = { Text("Defective Eggs") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                if (flocks.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = flockExpanded, onExpandedChange = { flockExpanded = it }) {
                        OutlinedTextField(value = selectedFlock?.name ?: "All Flocks", onValueChange = {}, readOnly = true, label = { Text("From Flock") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = flockExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                        ExposedDropdownMenu(expanded = flockExpanded, onDismissRequest = { flockExpanded = false }) {
                            DropdownMenuItem(text = { Text("All Flocks") }, onClick = { selectedFlock = null; flockExpanded = false })
                            flocks.forEach { f -> DropdownMenuItem(text = { Text(f.name) }, onClick = { selectedFlock = f; flockExpanded = false }) }
                        }
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (count.isNotBlank()) onConfirm(selectedFlock?.id, count.toIntOrNull() ?: 0, size, defects.toIntOrNull() ?: 0, notes.trim()) },
                enabled = count.isNotBlank()
            ) { Text("Record") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
