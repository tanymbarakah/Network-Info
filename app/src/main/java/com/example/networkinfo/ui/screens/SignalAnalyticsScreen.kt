package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Insights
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SignalAnalyticsScreen(viewModel: CellularViewModel) {
    val signalHistory by viewModel.signalHistory.collectAsState()
    val servingCell by viewModel.servingCell.collectAsState()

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
                    text = "SIGNAL ANALYTICS",
                    color = TelecomPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Real-time Signal Quality & Stability Monitoring",
                    color = TelecomTextSecondary,
                    fontSize = 12.sp
                )
            }
        }

        // Current Metrics Card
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
                    Icon(Icons.Default.Insights, contentDescription = null, tint = TelecomPrimary)
                    Text("Live Radio Quality", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricItem("RSSI / Dbm", "${servingCell.dbm} dBm")
                    MetricItem("RSRP", "${servingCell.rsrp} dBm")
                    MetricItem("RSRQ", "${servingCell.rsrq} dB")
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    MetricItem("SINR / SNR", "${servingCell.sinr} dB")
                    MetricItem("Technology", servingCell.technology)
                    MetricItem("Stability", "Stable")
                }
            }
        }

        Text(
            text = "Recent Samples (${signalHistory.size})",
            color = TelecomTextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(signalHistory.reversed()) { record ->
                val timeStr = SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(record.timestamp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = TelecomSurface)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(text = "${record.technology} (Cell: ${record.cellId})", color = TelecomTextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            Text(text = timeStr, color = TelecomTextSecondary, fontSize = 11.sp)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            Text(text = "${record.dbm} dBm", color = TelecomPrimary, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}
