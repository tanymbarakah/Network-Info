package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CellTower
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
fun CellInfoScreen(viewModel: CellularViewModel) {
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
                    text = "SERVING CELL DETAILS",
                    color = TelecomPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Advanced Radio Parameters",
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
                    Icon(Icons.Default.CellTower, contentDescription = null, tint = TelecomPrimary)
                    Text("Radio Identification", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                ParameterRow("Technology", servingCell.technology)
                ParameterRow("Cell ID", servingCell.cellId)
                ParameterRow("eNodeB ID (LTE)", servingCell.eNodeBId)
                ParameterRow("gNodeB ID (5G)", servingCell.gNodeBId)
                ParameterRow("TAC / LAC", servingCell.tac)
                ParameterRow("PCI / PSC / BSIC", servingCell.pci)
                ParameterRow("ARFCN (Channel)", servingCell.arfcn)
                ParameterRow("MCC / MNC", "${servingCell.mcc} / ${servingCell.mnc}")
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
                    Icon(Icons.Default.CellTower, contentDescription = null, tint = TelecomSecondary)
                    Text("Signal & Power Metrics", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                ParameterRow("Signal Strength (dBm)", "${servingCell.dbm} dBm")
                ParameterRow("RSRP (Reference Signal Received Power)", "${servingCell.rsrp} dBm")
                ParameterRow("RSRQ (Reference Signal Received Quality)", "${servingCell.rsrq} dB")
                ParameterRow("SINR / SNR", "${servingCell.sinr} dB")
                ParameterRow("Timing Advance", if (servingCell.timingAdvance >= 0) "${servingCell.timingAdvance}" else "N/A")
                ParameterRow("Signal Bars Level", "${servingCell.level} / 4")
            }
        }
    }
}

@Composable
fun ParameterRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TelecomTextSecondary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Text(text = value, color = TelecomTextPrimary, fontWeight = FontWeight.Medium, fontSize = 13.sp)
    }
}
