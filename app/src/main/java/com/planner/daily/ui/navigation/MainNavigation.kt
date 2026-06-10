package com.planner.daily.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.planner.daily.ui.screens.*
import com.planner.daily.ui.viewmodel.PlannerViewModel

private data class NavItem(val route: String, val title: String, val icon: ImageVector)

@Composable
fun MainNavigation(viewModel: PlannerViewModel) {
    val nav = rememberNavController()
    val items = listOf(
        NavItem("tasks", "Задачи", Icons.Default.CheckCircle),
        NavItem("notes", "Дневник", Icons.Default.MenuBook),
        NavItem("piggy", "Копилки", Icons.Default.AccountBalance),
        NavItem("settings", "Настройки", Icons.Default.Settings)
    )
    val route = nav.currentBackStackEntryAsState().value?.destination?.route

    Scaffold(bottomBar = {
        NavigationBar {
            items.forEach { item ->
                NavigationBarItem(
                    selected = route == item.route,
                    onClick = { nav.navigate(item.route) { popUpTo(nav.graph.findStartDestination().id) { saveState = true }; launchSingleTop = true; restoreState = true } },
                    icon = { Icon(item.icon, item.title) },
                    label = { Text(item.title) }
                )
            }
        }
    }) { padding ->
        NavHost(nav, "tasks", Modifier.padding(padding)) {
            composable("tasks") { TasksScreen(viewModel) }
            composable("notes") { NotesScreen(viewModel) }
            composable("piggy") { PiggyBanksScreen(viewModel) }
            composable("settings") { SettingsScreen(viewModel) }
        }
    }
}
