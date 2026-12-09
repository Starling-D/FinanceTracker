package com.example.financetracker.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.financetracker.ui.screens.addedit.AddTransactionScreen
import com.example.financetracker.ui.screens.categories.CategoriesScreen
import com.example.financetracker.ui.screens.dashboard.DashboardScreen
import com.example.financetracker.ui.screens.history.HistoryScreen
import com.example.financetracker.ui.screens.settings.SettingsScreen
import com.example.financetracker.viewmodel.FinanceViewModel
import com.example.financetracker.viewmodel.SettingsViewModel

sealed class Screen(val route: String, val label: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Home)
    object History : Screen("history", "History", Icons.Default.List)
    object Add : Screen("add_edit?transactionId={transactionId}", "Add", Icons.Default.Add) {
        fun createRoute(transactionId: Long? = null) = "add_edit?transactionId=${transactionId ?: -1L}"
    }
    object Categories : Screen("categories", "Categories", Icons.Default.Category)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

@Composable
fun AppNavigation(
    financeViewModel: FinanceViewModel,
    settingsViewModel: SettingsViewModel
) {
    val navController = rememberNavController()
    val items = listOf(
        Screen.Dashboard,
        Screen.History,
        Screen.Add,
        Screen.Categories,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                items.forEach { screen ->
                    val isSelected = if (screen is Screen.Add) {
                        currentRoute?.startsWith("add_edit") == true
                    } else {
                        currentRoute == screen.route
                    }

                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.label) },
                        label = { Text(screen.label) },
                        selected = isSelected,
                        onClick = {
                            val routeToNavigate = if (screen is Screen.Add) {
                                Screen.Add.createRoute()
                            } else {
                                screen.route
                            }

                            navController.navigate(routeToNavigate) {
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
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Dashboard
            composable(Screen.Dashboard.route) {
                DashboardScreen(
                    viewModel = financeViewModel,
                    onEditTransaction = { id -> navController.navigate(Screen.Add.createRoute(id)) }
                )
            }

            // 2. History
            composable(Screen.History.route) {
                HistoryScreen(
                    viewModel = financeViewModel,
                    onEditTransaction = { id -> navController.navigate(Screen.Add.createRoute(id)) }
                )
            }

            // 3. Add / Edit Transaction
            composable(
                route = Screen.Add.route,
                arguments = listOf(navArgument("transactionId") {
                    type = NavType.LongType
                    defaultValue = -1L
                })
            ) { backStackEntry ->
                val id = backStackEntry.arguments?.getLong("transactionId")
                AddTransactionScreen(
                    viewModel = financeViewModel,
                    transactionId = if (id == -1L) null else id,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            // 4. Categories
            composable(Screen.Categories.route) {
                CategoriesScreen(viewModel = financeViewModel)
            }

            // 5. Settings
            composable(Screen.Settings.route) {
                SettingsScreen(viewModel = settingsViewModel)
            }
        }
    }
}