package com.farmenegse.mensefa.ui.screens.flocks

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.farmenegse.mensefa.data.entity.*
import com.farmenegse.mensefa.ui.components.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FlockDetailScreen(navController: NavController, viewModel: FlocksViewModel, flockId: Long) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(flockId) { viewModel.loadFlockDetail(flockId) }

    val flock = state.selectedFlock

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(flock?.name ?: "Flock Detail", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { viewModel.showAddBirdDialog() }) {
                Icon(Icons.Filled.Add, contentDescription = "Add Bird")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (flock != null) {
                item {
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Flock Info", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            HorizontalDivider()
                            InfoRow("Type", flock.type)
                            InfoRow("Breed", flock.breed.ifEmpty { "—" })
                            InfoRow("Total Birds", "${flock.count}")
                            InfoRow("Age", "${flock.ageWeeks} weeks")
                            InfoRow("Avg Weight", if (flock.weightGrams > 0) "${flock.weightGrams.toInt()}g" else "—")
                            InfoRow("Health", flock.healthStatus)
                            if (flock.notes.isNotEmpty()) InfoRow("Notes", flock.notes)
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Individual Birds (${state.birds.size})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold))
                    }
                }

                if (state.birds.isEmpty()) {
                    item {
                        EmptyState(
                            icon = Icons.Filled.Pets,
                            title = "No birds tracked",
                            subtitle = "Tap + to add individual bird records"
                        )
                    }
                } else {
                    items(state.birds, key = { it.id }) { bird ->
                        BirdCard(bird = bird, onDelete = { viewModel.deleteBird(bird) })
                    }
                }
                item { Spacer(Modifier.height(80.dp)) }
            }
        }
    }

    if (state.showAddBirdDialog && flock != null) {
        AddBirdDialog(
            flockId = flockId,
            onDismiss = { viewModel.hideAddBirdDialog() },
            onConfirm = { tagId, weight, birthDate, breed, notes ->
                viewModel.addBird(flockId, tagId, weight, birthDate, breed, notes)
            }
        )
    }
}

@Composable
fun BirdCard(bird: BirdEntity, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Bird #${bird.tagId}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    Text(bird.birthDate.toShortDateString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (bird.weightGrams > 0) {
                    Text("${bird.weightGrams.toInt()}g", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = null, modifier = Modifier.size(18.dp))
                }
            }
            if (bird.notes.isNotEmpty()) {
                Text(bird.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (expanded) {
            HorizontalDivider()
            TextButton(
                onClick = { onDelete(); expanded = false },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) { Text("Remove Bird") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddBirdDialog(flockId: Long, onDismiss: () -> Unit, onConfirm: (String, Float, Long, String, String) -> Unit) {
    var tagId by remember { mutableStateOf("") }
    var weight by remember { mutableStateOf("") }
    var breed by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Bird") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = tagId, onValueChange = { tagId = it }, label = { Text("Tag/ID *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (grams)") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = breed, onValueChange = { breed = it }, label = { Text("Breed") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
            }
        },
        confirmButton = {
            Button(
                onClick = { if (tagId.isNotBlank()) onConfirm(tagId.trim(), weight.toFloatOrNull() ?: 0f, System.currentTimeMillis(), breed.trim(), notes.trim()) },
                enabled = tagId.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
