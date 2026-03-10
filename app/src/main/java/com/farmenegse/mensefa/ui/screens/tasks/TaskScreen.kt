package com.farmenegse.mensefa.ui.screens.tasks

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.farmenegse.mensefa.data.entity.TaskCategory
import com.farmenegse.mensefa.data.entity.TaskEntity
import com.farmenegse.mensefa.data.entity.TaskPriority
import com.farmenegse.mensefa.ui.components.*
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskScreen(navController: NavController, viewModel: TaskViewModel) {
    val state by viewModel.state.collectAsState()
    val filtered = viewModel.filteredTasks()

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Tasks", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { viewModel.toggleShowCompleted() }) {
                        Icon(
                            if (state.showCompleted) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                            contentDescription = "Toggle completed",
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, actionIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = { viewModel.showAddDialog() }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Task") }) }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = state.filterCategory == "ALL", onClick = { viewModel.setFilterCategory("ALL") }, label = { Text("All") }) }
                items(TaskCategory.all) { cat ->
                    FilterChip(selected = state.filterCategory == cat, onClick = { viewModel.setFilterCategory(cat) }, label = { Text(cat) })
                }
            }
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(icon = Icons.Filled.Assignment, title = "No tasks", subtitle = "Tap + to add a task")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(start = 16.dp,end = 16.dp, bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filtered, key = { it.id }) { task ->
                        TaskCard(task = task, onToggle = { viewModel.toggleComplete(task) }, onDelete = { viewModel.deleteTask(task) })
                    }
                }
            }
        }
    }
    if (state.showAddDialog) {
        AddTaskDialog(onDismiss = { viewModel.hideAddDialog() }, onConfirm = { title, desc, cat, due, recurring, interval, priority -> viewModel.addTask(title, desc, cat, due, recurring, interval, priority) })
    }
}

@Composable
fun TaskCard(task: TaskEntity, onToggle: () -> Unit, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val priorityColor = when (task.priority) {
        TaskPriority.HIGH -> Color(0xFFB71C1C)
        TaskPriority.MEDIUM -> Color(0xFFE65100)
        else -> Color(0xFF1B5E20)
    }
    val catIcon = when (task.category) {
        TaskCategory.EGGS -> Icons.Filled.Egg
        TaskCategory.WATER -> Icons.Filled.WaterDrop
        TaskCategory.FEEDING -> Icons.Filled.LocalDining
        TaskCategory.CLEANING -> Icons.Filled.CleaningServices
        TaskCategory.HEALTH -> Icons.Filled.HealthAndSafety
        TaskCategory.INCUBATION -> Icons.Filled.Egg
        else -> Icons.Filled.Assignment
    }
    val isOverdue = !task.isCompleted && task.dueDate < System.currentTimeMillis()

    ElevatedCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (task.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
            else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
            Checkbox(
                checked = task.isCompleted,
                onCheckedChange = { onToggle() },
                modifier = Modifier.padding(top = 2.dp)
            )
            Spacer(Modifier.width(4.dp))
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape)
                    .background(priorityColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(catIcon, null, tint = priorityColor, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        textDecoration = if (task.isCompleted) TextDecoration.LineThrough else null
                    )
                )
                if (task.description.isNotEmpty()) {
                    Text(task.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 2.dp))
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusChip(task.priority, priorityColor.copy(alpha = 0.12f), priorityColor)
                    StatusChip(task.category)
                    if (task.isRecurring) StatusChip("Recurring", MaterialTheme.colorScheme.tertiaryContainer, MaterialTheme.colorScheme.onTertiaryContainer)
                }
                Spacer(Modifier.height(4.dp))
                Text(
                    task.dueDate.toShortDateString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isOverdue) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp).padding(top = 2.dp)) {
                Icon(Icons.Filled.MoreVert, null, modifier = Modifier.size(16.dp))
            }
        }
        if (expanded) {
            HorizontalDivider()
            TextButton(onClick = { onDelete(); expanded = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete Task") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onConfirm: (String, String, String, Long, Boolean, Int, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(TaskCategory.OTHER) }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }
    var isRecurring by remember { mutableStateOf(false) }
    var recurInterval by remember { mutableStateOf("1") }
    var catExpanded by remember { mutableStateOf(false) }
    var prioExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    val selectedDate = datePickerState.selectedDateMillis ?: System.currentTimeMillis()

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = { TextButton(onClick = { showDatePicker = false }) { Text("OK") } }
        ) { DatePicker(state = datePickerState) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Task") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title *") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), maxLines = 2)
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                    OutlinedTextField(value = category, onValueChange = {}, readOnly = true, label = { Text("Category") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        TaskCategory.all.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { category = c; catExpanded = false }) }
                    }
                }
                ExposedDropdownMenuBox(expanded = prioExpanded, onExpandedChange = { prioExpanded = it }) {
                    OutlinedTextField(value = priority, onValueChange = {}, readOnly = true, label = { Text("Priority") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(prioExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = prioExpanded, onDismissRequest = { prioExpanded = false }) {
                        TaskPriority.all.forEach { p -> DropdownMenuItem(text = { Text(p) }, onClick = { priority = p; prioExpanded = false }) }
                    }
                }
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.CalendarToday, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Due: ${selectedDate.toDateString()}")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(checked = isRecurring, onCheckedChange = { isRecurring = it })
                    Spacer(Modifier.width(8.dp))
                    Text("Recurring task", style = MaterialTheme.typography.bodyMedium)
                }
                if (isRecurring) {
                    OutlinedTextField(value = recurInterval, onValueChange = { recurInterval = it.filter { c -> c.isDigit() } }, label = { Text("Repeat every X days") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            }
        },
        confirmButton = { Button(onClick = { if (title.isNotBlank()) onConfirm(title.trim(), description.trim(), category, selectedDate, isRecurring, recurInterval.toIntOrNull() ?: 1, priority) }, enabled = title.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
