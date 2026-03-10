package com.farmenegse.mensefa.ui.screens.farmlog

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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.farmenegse.mensefa.data.entity.FarmLogEntity
import com.farmenegse.mensefa.data.entity.FarmLogType
import com.farmenegse.mensefa.ui.components.*
import com.farmenegse.mensefa.ui.screens.dashboard.logTypeIcon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FarmLogScreen(navController: NavController, viewModel: FarmLogViewModel) {
    val state by viewModel.state.collectAsState()
    val filtered = viewModel.filteredLogs()
    var showClearDialog by remember { mutableStateOf(false) }

    val logTypes = listOf("ALL", FarmLogType.ADD_BIRD, FarmLogType.COLLECT_EGGS, FarmLogType.TREATMENT, FarmLogType.VACCINATION, FarmLogType.HATCH, FarmLogType.FEED, FarmLogType.DEATH, FarmLogType.FINANCE)

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("Farm Log", fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.Filled.ArrowBack, "Back") } },
                actions = {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(Icons.Filled.DeleteSweep, null, tint = MaterialTheme.colorScheme.onPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary, titleContentColor = MaterialTheme.colorScheme.onPrimary, navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(logTypes) { type ->
                    FilterChip(
                        selected = state.filterType == type,
                        onClick = { viewModel.setFilter(type) },
                        label = { Text(if (type == "ALL") "All" else type.replace("_", " ")) }
                    )
                }
            }
            if (filtered.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    EmptyState(icon = Icons.Filled.EventNote, title = "No log entries", subtitle = "Farm events will be recorded here automatically")
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
                    contentPadding = PaddingValues(start = 16.dp,end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(filtered, key = { it.id }) { log ->
                        FarmLogCard(log = log, onDelete = { viewModel.deleteLog(log) })
                    }
                }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            icon = { Icon(Icons.Filled.Warning, null) },
            title = { Text("Clear All Logs") },
            text = { Text("This will permanently delete all farm log entries. This action cannot be undone.") },
            confirmButton = { Button(onClick = { viewModel.clearAll(); showClearDialog = false }, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) { Text("Clear All") } },
            dismissButton = { TextButton(onClick = { showClearDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun FarmLogCard(log: FarmLogEntity, onDelete: () -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val typeColor = when (log.type) {
        FarmLogType.TREATMENT, FarmLogType.VACCINATION -> Color(0xFFB71C1C)
        FarmLogType.COLLECT_EGGS -> Color(0xFF1B5E20)
        FarmLogType.FINANCE -> Color(0xFF0D47A1)
        FarmLogType.HATCH -> Color(0xFFE65100)
        FarmLogType.DEATH -> Color(0xFF37474F)
        FarmLogType.FEED -> Color(0xFF4E342E)
        FarmLogType.COOP_CLEAN -> Color(0xFF00695C)
        else -> Color(0xFF4A148C)
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), elevation = CardDefaults.elevatedCardElevation(2.dp)) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
                modifier = Modifier.size(44.dp).clip(CircleShape).background(typeColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(logTypeIcon(log.type), null, tint = typeColor, modifier = Modifier.size(22.dp))
            }
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(log.description, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    StatusChip(log.type.replace("_", " "), typeColor.copy(alpha = 0.12f), typeColor)
                    Text(log.date.toDateTimeString(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            IconButton(onClick = { expanded = !expanded }, modifier = Modifier.size(32.dp)) { Icon(Icons.Filled.MoreVert, null, modifier = Modifier.size(16.dp)) }
        }
        if (expanded) {
            HorizontalDivider()
            TextButton(onClick = { onDelete(); expanded = false }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)) { Text("Delete") }
        }
    }
}
