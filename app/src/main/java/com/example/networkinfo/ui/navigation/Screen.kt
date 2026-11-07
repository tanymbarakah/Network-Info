package com.example.networkinfo.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object CellInfo : Screen("cell_info", "Cell Info", Icons.Default.CellTower)
    object TowerAnalysis : Screen("tower", "Tower Analysis", Icons.Default.MyLocation)
    object NetworkMap : Screen("map", "Map", Icons.Default.Map)
    object NeighborCells : Screen("neighbors", "Neighbors", Icons.Default.Router)
    object SignalAnalytics : Screen("analytics", "Analytics", Icons.Default.Insights)
    object History : Screen("history", "History", Icons.Default.History)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
    object DeveloperProfile : Screen("developer_profile", "Developer Profile", Icons.Default.Info)
    object WifiIntelligence : Screen("wifi_intelligence", "Wi-Fi Intelligence", Icons.Default.Wifi)
    object NetworkPerformance : Screen("network_performance", "Network Performance", Icons.Default.Speed)
    object CellularScan : Screen("cellular_scan", "Operator Analysis", Icons.Default.NetworkCheck)
}
