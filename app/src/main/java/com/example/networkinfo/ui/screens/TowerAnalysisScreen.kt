package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.networkinfo.ui.theme.*
import com.example.networkinfo.viewmodel.CellularViewModel
import java.util.Locale

@Composable
fun TowerAnalysisScreen(viewModel: CellularViewModel) {
    val tower by viewModel.towerAnalysis.collectAsState()
    val location by viewModel.locationInfo.collectAsState()
    val servingCell by viewModel.servingCell.collectAsState()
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "TOWER ANALYSIS & DISTANCE",
                    color = TelecomPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "GPS & Cell Tower Proximity Estimation",
                    color = TelecomTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TelecomSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.MyLocation, contentDescription = null, tint = TelecomPrimary)
                    Text("Proximity & Estimation Status", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                ParameterRow("Tower Status", tower.status.name)
                ParameterRow("Estimated Distance", if (tower.distanceKm >= 0) String.format(Locale.US, "%.2f km", tower.distanceKm) else "Tower coordinates unavailable")
                ParameterRow("Timing Advance", if (servingCell.timingAdvance >= 0) "${servingCell.timingAdvance}" else "N/A")
                ParameterRow("TA Distance Approx.", if (tower.taDistanceMeters >= 0) String.format(Locale.US, "%.1f meters", tower.taDistanceMeters) else "N/A")
                ParameterRow("Data Source", tower.dataSource)
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = TelecomSurface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Device GPS Coordinates", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                HorizontalDivider(color = TelecomSurfaceVariant)

                ParameterRow("Latitude", String.format(Locale.US, "%.6f", location.latitude))
                ParameterRow("Longitude", String.format(Locale.US, "%.6f", location.longitude))
                ParameterRow("Altitude", String.format(Locale.US, "%.1f meters", location.altitude))
                ParameterRow("Accuracy", "${location.accuracy} meters")
                ParameterRow("Provider", location.provider)
            }
        }
    }
}
