package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Router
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

@Composable
fun NeighborCellsScreen(viewModel: CellularViewModel) {
    val neighbors by viewModel.neighborCells.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TelecomDarkBackground)
            .statusBarsPadding()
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
                    text = "NEIGHBOUR CELLS",
                    color = TelecomPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Detected Neighbouring Radio Transmitters (${neighbors.size})",
                    color = TelecomTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        if (neighbors.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No neighbouring cells detected or location/telephony permissions restricted.",
                    color = TelecomTextSecondary,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(neighbors) { cell ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = TelecomSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                    Icon(Icons.Default.Router, contentDescription = null, tint = TelecomSecondary)
                                    Text(cell.technology, fontWeight = FontWeight.Bold, color = TelecomTextPrimary)
                                }
                                Text("${cell.dbm} dBm", color = TelecomPrimary, fontWeight = FontWeight.SemiBold)
                            }

                            HorizontalDivider(color = TelecomSurfaceVariant)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MetricItem("Cell ID", cell.cellId)
                                MetricItem("PCI / PSC", cell.pci)
                                MetricItem("TAC", cell.tac)
                                MetricItem("Signal Bars", "${cell.level}/4")
                            }
                        }
                    }
                }
            }
        }
    }
}
