package com.farmenegse.mensefa.ui.screens.incubation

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
import com.farmenegse.mensefa.data.entity.IncubationBatchEntity
import com.farmenegse.mensefa.data.entity.IncubationStatus
import com.farmenegse.mensefa.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncubationScreen(navController: NavController, viewModel: IncubationViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Incubation", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, contentDescription = "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { viewModel.showAddDialog() }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("New Batch") })
        }
    ) { padding ->
        if (state.batches.isEmpty()) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                EmptyState(icon = Icons.Filled.Egg, title = "No incubation batches", subtitle = "Tap + to start a new batch")
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.batches, key = { it.id }) { batch ->
                    IncubationBatchCard(
                        batch = batch,
                        daysIn = viewModel.daysInCubation(batch),
                        estimatedHatch = viewModel.estimatedHatch(batch),
                        hatchDate = viewModel.hatchDate(batch),
                        onStatusUpdate = { viewModel.updateStatus(batch, it) },
                        onDelete = { viewModel.deleteBatch(batch) }
                    )
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (state.showAddDialog) {
        AddBatchDialog(
            onDismiss = { viewModel.hideAddDialog() },
            onConfirm = { name, count, temp, humidity, turns, notes ->
                viewModel.addBatch(name, count, temp, humidity, turns, notes)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncubationBatchCard(batch: IncubationBatchEntity, daysIn: Int, estimatedHatch: Int, hatchDate: Long, onStatusUpdate: (String) -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val progress = (daysIn / 21f).coerceIn(0f, 1f)
    val statusColor = when (batch.status) {
        IncubationStatus.ACTIVE -> Color(0xFF1B5E20)
        IncubationStatus.LOCKDOWN -> Color(0xFFE65100)
        IncubationStatus.HATCHED -> Color(0xFF0277BD)
        else -> Color(0xFFB00020)
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), elevation = CardDefaults.elevatedCardElevation(3.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(Modifier.size(48.dp).clip(CircleShape).background(statusColor.copy(alpha = 0.12f)), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Egg, null, tint = statusColor, modifier = Modifier.size(24.dp))
                }
                Column(Modifier.weight(1f)) {
                    Text(batch.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                    Text("Started: ${batch.startDate.toDateString()}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                StatusChip(batch.status, statusColor.copy(alpha = 0.15f), statusColor)
                IconButton(onClick = { expanded = !expanded }) { Icon(Icons.Filled.MoreVert, null) }
            }

            if (batch.status == IncubationStatus.ACTIVE || batch.status == IncubationStatus.LOCKDOWN) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Day $daysIn of 21", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Hatch: ${hatchDate.toShortDateString()}", style = MaterialTheme.typography.labelMedium)
                }
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth(), color = MaterialTheme.colorScheme.primary)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column { Text("${batch.eggCount}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)); Text("Eggs", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Column { Text("$estimatedHatch", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)); Text("Est. Hatch", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Column { Text("${batch.temperature}°C", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)); Text("Temp", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
                Column { Text("${batch.humidity}%", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)); Text("Humidity", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(7, 14, 18).forEach { day ->
                    val done = daysIn >= day
                    FilterChip(selected = done, onClick = {}, label = { Text("Day $day") }, leadingIcon = { if (done) Icon(Icons.Filled.Check, null, Modifier.size(14.dp)) })
                }
            }
        }
        if (expanded) {
            HorizontalDivider()
            Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                if (batch.status == IncubationStatus.ACTIVE) {
                    TextButton(onClick = { onStatusUpdate(IncubationStatus.LOCKDOWN); expanded = false }) { Text("→ Lockdown") }
                }
                if (batch.status == IncubationStatus.LOCKDOWN) {
                    TextButton(onClick = { onStatusUpdate(IncubationStatus.HATCHED); expanded = false }) { Text("Mark Hatched") }
                }
                TextButton(onClick = { onDelete(); expanded = false }, colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBatchDialog(onDismiss: () -> Unit, onConfirm: (String, Int, Float, Float, Int, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var count by remember { mutableStateOf("") }
    var temp by remember { mutableStateOf("37.5") }
    var humidity by remember { mutableStateOf("55") }
    var turns by remember { mutableStateOf("3") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New Incubation Batch") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Batch Name *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = count, onValueChange = { count = it.filter { c -> c.isDigit() } }, label = { Text("Number of Eggs *") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Temp (°C)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    OutlinedTextField(value = humidity, onValueChange = { humidity = it }, label = { Text("Humidity (%)") }, modifier = Modifier.weight(1f), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
                OutlinedTextField(value = turns, onValueChange = { turns = it.filter { c -> c.isDigit() } }, label = { Text("Turns/day") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (name.isNotBlank() && count.isNotBlank()) onConfirm(name.trim(), count.toIntOrNull() ?: 0, temp.toFloatOrNull() ?: 37.5f, humidity.toFloatOrNull() ?: 55f, turns.toIntOrNull() ?: 3, notes.trim()) },
                enabled = name.isNotBlank() && count.isNotBlank()
            ) { Text("Start") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
