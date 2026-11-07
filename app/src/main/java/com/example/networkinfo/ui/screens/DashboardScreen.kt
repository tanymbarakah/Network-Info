package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.networkinfo.ui.components.LiveNetworkWidget
import com.example.networkinfo.ui.navigation.Screen
import com.example.networkinfo.ui.theme.*
import com.example.networkinfo.viewmodel.CellularViewModel
import java.util.Locale

@Composable
fun DashboardScreen(viewModel: CellularViewModel, navController: NavController) {
    val identity by viewModel.networkIdentity.collectAsState()
    val servingCell by viewModel.servingCell.collectAsState()
    val location by viewModel.locationInfo.collectAsState()
    val tower by viewModel.towerAnalysis.collectAsState()

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TelecomDarkBackground)
            .statusBarsPadding()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header Banner
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "CELLULAR INTELLIGENCE",
                    color = TelecomPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Professional Radio Network Monitor",
                    color = TelecomTextSecondary,
                    fontSize = 12.sp
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.navigate(Screen.DeveloperProfile.route) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = "Developer Profile",
                        tint = TelecomPrimary
                    )
                }
                Badge(
                    containerColor = when (identity.networkGeneration) {
                        "5G" -> TelecomPrimary
                        "4G" -> TelecomSecondary
                        "3G" -> TelecomWarning
                        else -> TelecomSurfaceVariant
                    }
                ) {
                    Text(
                        text = identity.networkGeneration,
                        color = if (identity.networkGeneration == "5G" || identity.networkGeneration == "4G") Color.Black else Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Stunning Semi-Transparent Glassmorphism Live Network Monitor Widget
        LiveNetworkWidget()

        // Advanced Network Intelligence Quick Access Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TelecomSurfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "ADVANCED NETWORK INTELLIGENCE",
                    color = TelecomPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { navController.navigate(Screen.WifiIntelligence.route) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TelecomSurface)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = TelecomPrimary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Wi-Fi", color = TelecomTextPrimary, fontSize = 11.sp)
                        }
                    }
                    Button(
                        onClick = { navController.navigate(Screen.CellularScan.route) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TelecomSurface)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.NetworkCheck, contentDescription = null, tint = TelecomSecondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Operators", color = TelecomTextPrimary, fontSize = 11.sp)
                        }
                    }
                    Button(
                        onClick = { navController.navigate(Screen.NetworkPerformance.route) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = TelecomSurface)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Default.Speed, contentDescription = null, tint = TelecomAccent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Speed Test", color = TelecomTextPrimary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Serving Cell & Signal Strength Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TelecomSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.CellTower, contentDescription = null, tint = TelecomPrimary)
                        Text("Serving Cell", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                    }
                    Text(servingCell.technology, color = TelecomPrimary, fontWeight = FontWeight.SemiBold)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    MetricItem("Cell ID", servingCell.cellId)
                    MetricItem("Signal (dBm)", "${servingCell.dbm} dBm")
                    MetricItem("TAC / LAC", servingCell.tac)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (servingCell.technology == "LTE") {
                        MetricItem("eNodeB", servingCell.eNodeBId)
                        MetricItem("PCI", servingCell.pci)
                        MetricItem("RSRP", "${servingCell.rsrp} dBm")
                    } else if (servingCell.technology == "5G NR") {
                        MetricItem("gNodeB", servingCell.gNodeBId)
                        MetricItem("PCI", servingCell.pci)
                        MetricItem("SS-RSRP", "${servingCell.rsrp} dBm")
                    } else {
                        MetricItem("PCI / PSC", servingCell.pci)
                        MetricItem("ARFCN", servingCell.arfcn)
                        MetricItem("Signal Quality", "${servingCell.level}/4 Bars")
                    }
                }
            }
        }

        // Network Identity Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TelecomSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.SimCard, contentDescription = null, tint = TelecomSecondary)
                    Text("Network & SIM Identity", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricItem("Operator", identity.operatorName)
                    MetricItem("SIM Operator", identity.simOperatorName)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricItem("MCC / MNC", "${identity.mcc} / ${identity.mnc}")
                    MetricItem("Country ISO", identity.countryIso)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricItem("SIM State", identity.simState)
                    MetricItem("Roaming", if (identity.isRoaming) "Yes" else "No")
                }
            }
        }

        // Location & Tower Summary Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TelecomSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = TelecomAccent)
                    Text("GPS & Tower Distance", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricItem("Latitude", String.format(Locale.US, "%.5f", location.latitude))
                    MetricItem("Longitude", String.format(Locale.US, "%.5f", location.longitude))
                    MetricItem("GPS Accuracy", "${location.accuracy}m")
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricItem("Est. Tower Distance", if (tower.distanceKm >= 0) String.format(Locale.US, "%.2f km", tower.distanceKm) else "Unavailable")
                    MetricItem("Tower Status", tower.status.name)
                }
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String) {
    Column {
        Text(text = label, color = TelecomTextSecondary, fontSize = 11.sp)
        Text(text = value, color = TelecomTextPrimary, fontWeight = FontWeight.Medium, fontSize = 14.sp)
    }
}
