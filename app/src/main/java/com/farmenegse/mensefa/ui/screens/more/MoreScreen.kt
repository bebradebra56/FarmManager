package com.farmenegse.mensefa.ui.screens.more

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.farmenegse.mensefa.ui.navigation.Screen

data class MoreMenuItem(
    val title: String,
    val icon: ImageVector,
    val route: String,
    val color: Color
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MoreScreen(navController: NavController) {
    val items = listOf(
        MoreMenuItem("Incubation", Icons.Filled.Egg, Screen.Incubation.route, Color(0xFF4A148C)),
        MoreMenuItem("Feed", Icons.Filled.LocalDining, Screen.Feed.route, Color(0xFFE65100)),
        MoreMenuItem("Health", Icons.Filled.HealthAndSafety, Screen.Health.route, Color(0xFFB71C1C)),
        MoreMenuItem("Coops", Icons.Filled.Home, Screen.Coops.route, Color(0xFF1B5E20)),
        MoreMenuItem("Finance", Icons.Filled.AttachMoney, Screen.Finance.route, Color(0xFF004D40)),
        MoreMenuItem("Analytics", Icons.Filled.Analytics, Screen.Analytics.route, Color(0xFF0D47A1)),
        MoreMenuItem("Inventory", Icons.Filled.Inventory, Screen.Inventory.route, Color(0xFF4E342E)),
        MoreMenuItem("Reminders", Icons.Filled.Alarm, Screen.Reminders.route, Color(0xFF37474F)),
        MoreMenuItem("Farm Log", Icons.Filled.EventNote, Screen.FarmLog.route, Color(0xFF33691E))
    )
    val context = LocalContext.current

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text("More", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items) { item ->
                MoreMenuCard(item = item, onClick = { navController.navigate(item.route) })
            }
            item {
                MoreMenuCard(item = MoreMenuItem(
                    title = "Privacy Policy",
                    icon = Icons.Default.PrivacyTip,
                    route = Screen.FarmLog.route,
                    color = Color(0xFF5F33AF)
                ), onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://farmmanagger.com/privacy-policy.html"))
                    context.startActivity(intent)
                })
            }
        }
    }
}

@Composable
fun MoreMenuCard(item: MoreMenuItem, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.aspectRatio(1f),
        colors = CardDefaults.cardColors(containerColor = item.color.copy(alpha = 0.1f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = item.icon,
                contentDescription = item.title,
                tint = item.color,
                modifier = Modifier.size(36.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium),
                color = item.color,
                textAlign = TextAlign.Center
            )
        }
    }
}
