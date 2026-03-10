package com.farmenegse.mensefa.ui.navigation

import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.farmenegse.mensefa.ui.screens.analytics.AnalyticsScreen
import com.farmenegse.mensefa.ui.screens.analytics.AnalyticsViewModel
import com.farmenegse.mensefa.ui.screens.coops.CoopScreen
import com.farmenegse.mensefa.ui.screens.coops.CoopViewModel
import com.farmenegse.mensefa.ui.screens.dashboard.DashboardScreen
import com.farmenegse.mensefa.ui.screens.dashboard.DashboardViewModel
import com.farmenegse.mensefa.ui.screens.eggs.EggProductionScreen
import com.farmenegse.mensefa.ui.screens.eggs.EggViewModel
import com.farmenegse.mensefa.ui.screens.farmlog.FarmLogScreen
import com.farmenegse.mensefa.ui.screens.farmlog.FarmLogViewModel
import com.farmenegse.mensefa.ui.screens.feed.FeedScreen
import com.farmenegse.mensefa.ui.screens.feed.FeedViewModel
import com.farmenegse.mensefa.ui.screens.finance.FinanceScreen
import com.farmenegse.mensefa.ui.screens.finance.FinanceViewModel
import com.farmenegse.mensefa.ui.screens.flocks.FlockDetailScreen
import com.farmenegse.mensefa.ui.screens.flocks.FlocksScreen
import com.farmenegse.mensefa.ui.screens.flocks.FlocksViewModel
import com.farmenegse.mensefa.ui.screens.health.HealthScreen
import com.farmenegse.mensefa.ui.screens.health.HealthViewModel
import com.farmenegse.mensefa.ui.screens.incubation.IncubationScreen
import com.farmenegse.mensefa.ui.screens.incubation.IncubationViewModel
import com.farmenegse.mensefa.ui.screens.inventory.InventoryScreen
import com.farmenegse.mensefa.ui.screens.inventory.InventoryViewModel
import com.farmenegse.mensefa.ui.screens.more.MoreScreen
import com.farmenegse.mensefa.ui.screens.reminders.ReminderScreen
import com.farmenegse.mensefa.ui.screens.reminders.ReminderViewModel
import com.farmenegse.mensefa.ui.screens.tasks.TaskScreen
import com.farmenegse.mensefa.ui.screens.tasks.TaskViewModel

data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val route: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    val bottomNavItems = listOf(
        BottomNavItem("Dashboard", Icons.Filled.Home, Screen.Dashboard.route),
        BottomNavItem("Flocks", Icons.Filled.Pets, Screen.Flocks.route),
        BottomNavItem("Eggs", Icons.Filled.Egg, Screen.Eggs.route),
        BottomNavItem("Tasks", Icons.Filled.Assignment, Screen.Tasks.route),
        BottomNavItem("More", Icons.Filled.GridView, Screen.More.route)
    )

    val bottomNavRoutes = bottomNavItems.map { it.route }.toSet()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = currentDestination?.route in bottomNavRoutes

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    bottomNavItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        NavigationBarItem(
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) },
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                val vm: DashboardViewModel = viewModel(factory = DashboardViewModel.Factory)
                DashboardScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Flocks.route) {
                val vm: FlocksViewModel = viewModel(factory = FlocksViewModel.Factory)
                FlocksScreen(navController = navController, viewModel = vm)
            }
            composable(
                route = Screen.FlockDetail.route,
                arguments = listOf(navArgument("flockId") { type = NavType.LongType })
            ) { backStackEntry ->
                val flockId = backStackEntry.arguments?.getLong("flockId") ?: return@composable
                val vm: FlocksViewModel = viewModel(factory = FlocksViewModel.Factory)
                FlockDetailScreen(navController = navController, viewModel = vm, flockId = flockId)
            }
            composable(Screen.Eggs.route) {
                val vm: EggViewModel = viewModel(factory = EggViewModel.Factory)
                EggProductionScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Tasks.route) {
                val vm: TaskViewModel = viewModel(factory = TaskViewModel.Factory)
                TaskScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.More.route) {
                MoreScreen(navController = navController)
            }
            composable(Screen.Incubation.route) {
                val vm: IncubationViewModel = viewModel(factory = IncubationViewModel.Factory)
                IncubationScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Feed.route) {
                val vm: FeedViewModel = viewModel(factory = FeedViewModel.Factory)
                FeedScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Health.route) {
                val vm: HealthViewModel = viewModel(factory = HealthViewModel.Factory)
                HealthScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Coops.route) {
                val vm: CoopViewModel = viewModel(factory = CoopViewModel.Factory)
                CoopScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Finance.route) {
                val vm: FinanceViewModel = viewModel(factory = FinanceViewModel.Factory)
                FinanceScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Analytics.route) {
                val vm: AnalyticsViewModel = viewModel(factory = AnalyticsViewModel.Factory)
                AnalyticsScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Inventory.route) {
                val vm: InventoryViewModel = viewModel(factory = InventoryViewModel.Factory)
                InventoryScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.Reminders.route) {
                val vm: ReminderViewModel = viewModel(factory = ReminderViewModel.Factory)
                ReminderScreen(navController = navController, viewModel = vm)
            }
            composable(Screen.FarmLog.route) {
                val vm: FarmLogViewModel = viewModel(factory = FarmLogViewModel.Factory)
                FarmLogScreen(navController = navController, viewModel = vm)
            }
        }
    }
}
