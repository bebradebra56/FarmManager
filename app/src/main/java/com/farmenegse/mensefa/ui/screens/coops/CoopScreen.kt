package com.farmenegse.mensefa.ui.screens.coops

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
import com.farmenegse.mensefa.data.entity.CoopEntity
import com.farmenegse.mensefa.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoopScreen(navController: NavController, viewModel: CoopViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Coops", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = { viewModel.showAddDialog() }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Coop") }) }
    ) { padding ->
        if (state.coops.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(icon = Icons.Filled.Home, title = "No coops added", subtitle = "Tap + to add a coop")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.coops, key = { it.id }) { coop ->
                    CoopCard(coop = coop, onEdit = { viewModel.startEdit(coop) }, onClean = { viewModel.markCleaned(coop) }, onDelete = { viewModel.deleteCoop(coop) })
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (state.showAddDialog) {
        AddCoopDialog(onDismiss = { viewModel.hideAddDialog() }, onConfirm = { n, cap, temp, hum, notes -> viewModel.addCoop(n, cap, temp, hum, notes) })
    }
    state.editCoop?.let { coop ->
        EditCoopDialog(coop = coop, onDismiss = { viewModel.stopEdit() }, onConfirm = { viewModel.updateCoop(it) })
    }
}

@Composable
fun CoopCard(coop: CoopEntity, onEdit: () -> Unit, onClean: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.elevatedCardElevation(3.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Home, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(coop.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text("Capacity: ${coop.capacity} birds", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                IconButton(onClick = { expanded = !expanded }) { Icon(Icons.Filled.MoreVert, null) }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                CoopStatItem(Icons.Filled.Thermostat, "${coop.temperature}°C", "Temp", MaterialTheme.colorScheme.secondary)
                CoopStatItem(Icons.Filled.WaterDrop, "${coop.humidity}%", "Humidity", MaterialTheme.colorScheme.tertiary)
                CoopStatItem(Icons.Filled.Air, coop.ventilation, "Ventilation", MaterialTheme.colorScheme.primary)
            }

            if (coop.notes.isNotEmpty()) Text(coop.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            coop.lastCleaned?.let { Text("Last cleaned: ${it.toDateString()}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
        if (expanded) {
            HorizontalDivider()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { onEdit(); expanded = false }) { Text("Edit") }
                TextButton(onClick = { onClean(); expanded = false }) { Text("Mark Cleaned") }
                TextButton(onClick = { onDelete(); expanded = false }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete") }
            }
        }
    }
}

@Composable
private fun CoopStatItem(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Box(Modifier.size(36.dp).clip(CircleShape).background(color.copy(alpha = 0.1f)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = color, modifier = Modifier.size(18.dp))
        }
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCoopDialog(onDismiss: () -> Unit, onConfirm: (String, Int, Float, Float, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var capacity by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf("20") }
    var humidity by remember { mutableStateOf("60") }
    var notes by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Coop") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Coop Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = capacity, onValueChange = { capacity = it.filter { c -> c.isDigit() } }, label = { Text("Capacity (birds) *") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Temp (°C)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = humidity, onValueChange = { humidity = it }, label = { Text("Humidity (%)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = { Button(onClick = { if (name.isNotBlank() && capacity.isNotBlank()) onConfirm(name.trim(), capacity.toIntOrNull() ?: 0, temp.toFloatOrNull() ?: 20f, humidity.toFloatOrNull() ?: 60f, notes.trim()) }, enabled = name.isNotBlank() && capacity.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditCoopDialog(coop: CoopEntity, onDismiss: () -> Unit, onConfirm: (CoopEntity) -> Unit) {
    var temp by remember { mutableStateOf(coop.temperature.toString()) }
    var humidity by remember { mutableStateOf(coop.humidity.toString()) }
    var ventilation by remember { mutableStateOf(coop.ventilation) }
    var notes by remember { mutableStateOf(coop.notes) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${coop.name}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Temp (°C)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = humidity, onValueChange = { humidity = it }, label = { Text("Humidity (%)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                OutlinedTextField(value = ventilation, onValueChange = { ventilation = it }, label = { Text("Ventilation") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = { Button(onClick = { onConfirm(coop.copy(temperature = temp.toFloatOrNull() ?: coop.temperature, humidity = humidity.toFloatOrNull() ?: coop.humidity, ventilation = ventilation, notes = notes)) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
