package com.farmenegse.mensefa.ui.screens.dashboard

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
import com.farmenegse.mensefa.ui.components.*
import com.farmenegse.mensefa.ui.navigation.Screen
import java.text.SimpleDateFormat
import java.util.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel) {
    val state by viewModel.state.collectAsState()
    val today = SimpleDateFormat("EEEE, MMM dd", Locale.ENGLISH).format(Date())

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("FarmManager", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        Text(today, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                },
                actions = {
                    IconButton(onClick = { navController.navigate(Screen.Reminders.route) }) {
                        BadgedBox(badge = {
                            if (state.pendingReminders.isNotEmpty()) Badge { Text(state.pendingReminders.size.toString()) }
                        }) {
                            Icon(Icons.Filled.Notifications, contentDescription = "Reminders")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        StatCard(
                            title = "Total Chickens",
                            value = "${state.totalChickens}",
                            subtitle = "birds in all flocks",
                            icon = Icons.Filled.Pets,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.width(160.dp)
                        )
                    }
                    item {
                        StatCard(
                            title = "Eggs Today",
                            value = "${state.eggsToday}",
                            subtitle = "collected today",
                            icon = Icons.Filled.Egg,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.width(160.dp)
                        )
                    }
                    item {
                        StatCard(
                            title = "Tasks Today",
                            value = "${state.todayTaskCount}",
                            subtitle = "pending tasks",
                            icon = Icons.Filled.Assignment,
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.width(160.dp)
                        )
                    }
                    item {
                        StatCard(
                            title = "Coops",
                            value = "${state.coopCount}",
                            subtitle = "active coops",
                            icon = Icons.Filled.Home,
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.width(160.dp)
                        )
                    }
                    item {
                        val color = when (state.overallHealth) {
                            "GOOD" -> Color(0xFF1B5E20)
                            "FAIR" -> Color(0xFFE65100)
                            else -> Color(0xFFB71C1C)
                        }
                        StatCard(
                            title = "Herd Health",
                            value = state.overallHealth,
                            subtitle = "overall status",
                            icon = Icons.Filled.MonitorHeart,
                            containerColor = color.copy(alpha = 0.15f),
                            contentColor = color,
                            modifier = Modifier.width(160.dp)
                        )
                    }
                }
            }

            if (state.lowStockCount > 0) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        onClick = { navController.navigate(Screen.Inventory.route) }
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            Text(
                                "${state.lowStockCount} inventory items low on stock",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Spacer(Modifier.weight(1f))
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
                        }
                    }
                }
            }

            item { SectionHeader(title = "Today's Tasks", action = "View all") { navController.navigate(Screen.Tasks.route) } }
            if (state.todayTasks.isEmpty()) {
                item {
                    Text(
                        "No tasks for today ✓",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                items(state.todayTasks.take(4)) { task ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.elevatedCardElevation(2.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = if (task.isCompleted)
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                Modifier.size(36.dp).clip(CircleShape)
                                    .background(if (task.isCompleted) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                                    null,
                                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(Modifier.weight(1f)) {
                                Text(task.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                if (task.category.isNotEmpty()) {
                                    Text(task.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "Upcoming Reminders", action = "View all") { navController.navigate(Screen.Reminders.route) } }
            if (state.pendingReminders.isEmpty()) {
                item {
                    Text(
                        "No pending reminders",
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            } else {
                items(state.pendingReminders) { reminder ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.elevatedCardElevation(2.dp)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(Modifier.size(36.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer), contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Alarm, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(reminder.title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold))
                                Text(reminder.dueDate.toShortDateString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            item { SectionHeader(title = "Recent Activity", action = "View all") { navController.navigate(Screen.FarmLog.route) } }
            if (state.recentLogs.isEmpty()) {
                item {
                    EmptyState(icon = Icons.Filled.EventNote, title = "No activity yet",
                        subtitle = "Farm events will appear here", modifier = Modifier.padding(16.dp))
                }
            } else {
                items(state.recentLogs) { log ->
                    ElevatedCard(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.elevatedCardElevation(2.dp)
                    ) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(logTypeIcon(log.type), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            }
                            Column(Modifier.weight(1f)) {
                                Text(log.description, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                                Text(log.date.toDateTimeString(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

fun logTypeIcon(type: String) = when (type) {
    "ADD_BIRD", "REMOVE_BIRD" -> Icons.Filled.Pets
    "COLLECT_EGGS" -> Icons.Filled.Egg
    "TREATMENT", "VACCINATION" -> Icons.Filled.HealthAndSafety
    "HATCH" -> Icons.Filled.Egg
    "FEED" -> Icons.Filled.LocalDining
    "DEATH" -> Icons.Filled.Warning
    "COOP_CLEAN" -> Icons.Filled.CleaningServices
    "FINANCE" -> Icons.Filled.AttachMoney
    else -> Icons.Filled.EventNote
}
