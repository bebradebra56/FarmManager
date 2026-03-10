package com.farmenegse.mensefa.ui.screens.health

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
fun HealthScreen(navController: NavController, viewModel: HealthViewModel) {
    val state by viewModel.state.collectAsState()
    val filtered = viewModel.filteredRecords()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Health Journal", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = { viewModel.showAddDialog() }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Record") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = state.filter == "ALL", onClick = { viewModel.setFilter("ALL") }, label = { Text("All") })
                }
                items(HealthEventType.all) { type ->
                    FilterChip(selected = state.filter == type, onClick = { viewModel.setFilter(type) }, label = { Text(type) })
                }
            }
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(icon = Icons.Filled.HealthAndSafety, title = "No health records", subtitle = "Tap + to add a record")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { record ->
                        HealthRecordCard(
                            record = record,
                            flocks = state.flocks,
                            onDelete = { viewModel.deleteRecord(record) }
                        )
                    }
                    item { Spacer(Modifier.height(80.dp)) }
                }
            }
        }
    }
    if (state.showAddDialog) {
        AddHealthRecordDialog(flocks = state.flocks, onDismiss = { viewModel.hideAddDialog() }, onConfirm = { fid, type, desc, treat, med, count -> viewModel.addRecord(fid, type, desc, treat, med, count) })
    }
}

@Composable
fun HealthRecordCard(record: HealthRecordEntity, flocks: List<FlockEntity>, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val typeColor = when (record.type) {
        HealthEventType.DISEASE -> Color(0xFFB71C1C)
        HealthEventType.VACCINATION -> Color(0xFF0277BD)
        HealthEventType.DEATH -> Color(0xFF37474F)
        HealthEventType.TREATMENT -> Color(0xFF1B5E20)
        else -> Color(0xFF4A148C)
    }
    val typeIcon = when (record.type) {
        HealthEventType.DISEASE -> Icons.Filled.Warning
        HealthEventType.VACCINATION -> Icons.Filled.HealthAndSafety
        HealthEventType.DEATH -> Icons.Filled.Warning
        HealthEventType.TREATMENT -> Icons.Filled.LocalHospital
        else -> Icons.Filled.MonitorHeart
    }
    val flockName = flocks.find { it.id == record.flockId }?.name

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.elevatedCardElevation(2.dp)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(typeColor.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                Icon(typeIcon, null, tint = typeColor, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusChip(record.type, typeColor.copy(alpha = 0.12f), typeColor)
                    if (record.affectedCount > 0) StatusChip("${record.affectedCount} birds", MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(Modifier.weight(1f))
                    Text(record.date.toShortDateString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Text(record.description, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                if (record.treatment.isNotEmpty()) Text("Treatment: ${record.treatment}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (record.medication.isNotEmpty()) Text("Medication: ${record.medication}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                if (flockName != null) Text("Flock: $flockName", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.MoreVert, null, modifier = Modifier.size(16.dp)) }
        }
        if (expanded) {
            HorizontalDivider()
            TextButton(onClick = { onDelete(); expanded = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete Record") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddHealthRecordDialog(flocks: List<FlockEntity>, onDismiss: () -> Unit, onConfirm: (Long?, String, String, String, String, Int) -> Unit) {
    var type by remember { mutableStateOf(HealthEventType.CHECKUP) }
    var description by remember { mutableStateOf("") }
    var treatment by remember { mutableStateOf("") }
    var medication by remember { mutableStateOf("") }
    var affectedCount by remember { mutableStateOf("0") }
    var selectedFlock by remember { mutableStateOf<FlockEntity?>(null) }
    var typeExpanded by remember { mutableStateOf(false) }
    var flockExpanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Health Record") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ExposedDropdownMenuBox(expanded = typeExpanded, onExpandedChange = { typeExpanded = it }) {
                    OutlinedTextField(value = type, onValueChange = {}, readOnly = true, label = { Text("Event Type") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(typeExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = typeExpanded, onDismissRequest = { typeExpanded = false }) {
                        HealthEventType.all.forEach { t -> DropdownMenuItem(text = { Text(t) }, onClick = { type = t; typeExpanded = false }) }
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description *") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
                OutlinedTextField(value = treatment, onValueChange = { treatment = it }, label = { Text("Treatment") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = medication, onValueChange = { medication = it }, label = { Text("Medication") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = affectedCount, onValueChange = { affectedCount = it.filter { c -> c.isDigit() } }, label = { Text("Birds Affected") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                if (flocks.isNotEmpty()) {
                    ExposedDropdownMenuBox(expanded = flockExpanded, onExpandedChange = { flockExpanded = it }) {
                        OutlinedTextField(value = selectedFlock?.name ?: "General", onValueChange = {}, readOnly = true, label = { Text("Flock") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(flockExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                        ExposedDropdownMenu(expanded = flockExpanded, onDismissRequest = { flockExpanded = false }) {
                            DropdownMenuItem(text = { Text("General") }, onClick = { selectedFlock = null; flockExpanded = false })
                            flocks.forEach { f -> DropdownMenuItem(text = { Text(f.name) }, onClick = { selectedFlock = f; flockExpanded = false }) }
                        }
                    }
                }
            }
        },
        confirmButton = { Button(onClick = { if (description.isNotBlank()) onConfirm(selectedFlock?.id, type, description.trim(), treatment.trim(), medication.trim(), affectedCount.toIntOrNull() ?: 0) }, enabled = description.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
