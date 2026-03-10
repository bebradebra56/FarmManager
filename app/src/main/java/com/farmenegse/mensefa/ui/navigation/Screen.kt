package com.farmenegse.mensefa.ui.navigation

sealed class Screen(val route: String) {
    data object Dashboard : Screen("dashboard")
    data object Flocks : Screen("flocks")
    data object FlockDetail : Screen("flock/{flockId}") {
        fun createRoute(flockId: Long) = "flock/$flockId"
    }
    data object Eggs : Screen("eggs")
    data object Tasks : Screen("tasks")
    data object More : Screen("more")
    data object Incubation : Screen("incubation")
    data object Feed : Screen("feed")
    data object Health : Screen("health")
    data object Coops : Screen("coops")
    data object Finance : Screen("finance")
    data object Analytics : Screen("analytics")
    data object Inventory : Screen("inventory")
    data object Reminders : Screen("reminders")
    data object FarmLog : Screen("farmlog")
}
