package com.example.networkinfo.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.networkinfo.ui.screens.*
import com.example.networkinfo.viewmodel.CellularViewModel

@Composable
fun NavGraph(viewModel: CellularViewModel) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                val primaryItems = listOf(
                    Screen.Dashboard,
                    Screen.CellInfo,
                    Screen.TowerAnalysis,
                    Screen.NetworkMap,
                    Screen.SignalAnalytics
                )

                primaryItems.forEach { screen ->
                    NavigationBarItem(
                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            if (currentRoute != screen.route) {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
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
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            composable(Screen.Dashboard.route) { DashboardScreen(viewModel, navController) }
            composable(Screen.CellInfo.route) { CellInfoScreen(viewModel) }
            composable(Screen.TowerAnalysis.route) { TowerAnalysisScreen(viewModel) }
            composable(Screen.NetworkMap.route) { NetworkMapScreen(viewModel) }
            composable(Screen.NeighborCells.route) { NeighborCellsScreen(viewModel) }
            composable(Screen.SignalAnalytics.route) { SignalAnalyticsScreen(viewModel) }
            composable(Screen.History.route) { HistoryScreen(viewModel) }
            composable(Screen.Settings.route) { SettingsScreen(viewModel) }
            composable(Screen.DeveloperProfile.route) { DeveloperProfileScreen(navController) }
            composable(Screen.WifiIntelligence.route) { WifiScreen(navController) }
            composable(Screen.NetworkPerformance.route) { PerformanceScreen(navController) }
            composable(Screen.CellularScan.route) { CellularScanScreen(navController) }
        }
    }
}
