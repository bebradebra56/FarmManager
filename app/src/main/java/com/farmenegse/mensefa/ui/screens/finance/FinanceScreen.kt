package com.farmenegse.mensefa.ui.screens.finance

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
import androidx.compose.material3.ExperimentalMaterial3Api

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinanceScreen(navController: NavController, viewModel: FinanceViewModel) {
    val state by viewModel.state.collectAsState()
    val filtered = viewModel.filteredRecords()
    val balance = viewModel.balance

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Farm Finance", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "Back") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        },
        floatingActionButton = { ExtendedFloatingActionButton(onClick = { viewModel.showAddDialog() }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Record") }) }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            Card(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (balance >= 0) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Financial Overview", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Income", style = MaterialTheme.typography.labelMedium, color = Color(0xFF1B5E20))
                            Text("${"%.2f".format(state.totalIncome)}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF1B5E20))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Expenses", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                            Text("${"%.2f".format(state.totalExpense)}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.error)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Balance", style = MaterialTheme.typography.labelMedium)
                            Text("${"%.2f".format(balance)}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = if (balance >= 0) Color(0xFF1B5E20) else MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }

            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = state.filterType == "ALL", onClick = { viewModel.setFilter("ALL") }, label = { Text("All") }) }
                item { FilterChip(selected = state.filterType == FinanceType.INCOME, onClick = { viewModel.setFilter(FinanceType.INCOME) }, label = { Text("Income") }, leadingIcon = { Icon(Icons.Filled.TrendingUp, null, Modifier.size(14.dp)) }) }
                item { FilterChip(selected = state.filterType == FinanceType.EXPENSE, onClick = { viewModel.setFilter(FinanceType.EXPENSE) }, label = { Text("Expenses") }, leadingIcon = { Icon(Icons.Filled.TrendingDown, null, Modifier.size(14.dp)) }) }
            }
            Spacer(Modifier.height(8.dp))

            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(icon = Icons.Filled.AttachMoney, title = "No financial records", subtitle = "Tap + to add a record")
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(start = 16.dp,end = 16.dp, bottom = 80.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { record ->
                        FinanceRecordCard(record = record, onDelete = { viewModel.deleteRecord(record) })
                    }
                }
            }
        }
    }
    if (state.showAddDialog) {
        AddFinanceDialog(onDismiss = { viewModel.hideAddDialog() }, onConfirm = { type, cat, amt, desc, date -> viewModel.addRecord(type, cat, amt, desc, date) })
    }
}

@Composable
fun FinanceRecordCard(record: FinanceRecordEntity, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val isIncome = record.type == FinanceType.INCOME
    val amtColor = if (isIncome) Color(0xFF1B5E20) else MaterialTheme.colorScheme.error
    val bgColor = if (isIncome) Color(0xFF1B5E20).copy(alpha = 0.1f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.elevatedCardElevation(2.dp)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(Modifier.size(44.dp).clip(CircleShape).background(bgColor), contentAlignment = Alignment.Center) {
                Icon(
                    if (isIncome) Icons.Filled.TrendingUp else Icons.Filled.TrendingDown,
                    null,
                    tint = amtColor,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(Modifier.weight(1f)) {
                Text(record.category, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                if (record.description.isNotEmpty()) Text(record.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(record.date.toDateString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    "${if (isIncome) "+" else "-"}${"%.2f".format(record.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = amtColor
                )
                StatusChip(record.type, amtColor.copy(alpha = 0.1f), amtColor)
            }
            IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.MoreVert, null, modifier = Modifier.size(16.dp)) }
        }
        if (expanded) {
            HorizontalDivider()
            TextButton(onClick = { onDelete(); expanded = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddFinanceDialog(onDismiss: () -> Unit, onConfirm: (String, String, Double, String, Long) -> Unit) {
    var type by remember { mutableStateOf(FinanceType.INCOME) }
    var category by remember { mutableStateOf(IncomeCategory.all.first()) }
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var typeExpanded by remember { mutableStateOf(false) }
    var catExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = System.currentTimeMillis())
    val selectedDate = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
    val categories = if (type == FinanceType.INCOME) IncomeCategory.all else ExpenseCategory.all

    if (showDatePicker) {
        DatePickerDialog(onDismissRequest = { showDatePicker = false }, confirmButton = { TextButton(onClick = { showDatePicker = false }) { Text("OK") } }) { DatePicker(state = datePickerState) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Finance Record") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(FinanceType.INCOME, FinanceType.EXPENSE).forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t; category = if (t == FinanceType.INCOME) IncomeCategory.all.first() else ExpenseCategory.all.first() }, label = { Text(t) }, modifier = Modifier.weight(1f))
                    }
                }
                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = it }) {
                    OutlinedTextField(value = category, onValueChange = {}, readOnly = true, label = { Text("Category") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) }, modifier = Modifier.fillMaxWidth().menuAnchor())
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { c -> DropdownMenuItem(text = { Text(c) }, onClick = { category = c; catExpanded = false }) }
                    }
                }
                OutlinedTextField(value = amount, onValueChange = { amount = it }, label = { Text("Amount *") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.fillMaxWidth()) {
                    Icon(Icons.Filled.CalendarToday, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Date: ${selectedDate.toDateString()}")
                }
            }
        },
        confirmButton = { Button(onClick = { amount.toDoubleOrNull()?.let { amt -> onConfirm(type, category, amt, description.trim(), selectedDate) } }, enabled = amount.isNotBlank()) { Text("Add") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
