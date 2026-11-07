package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.networkinfo.data.performance.NetworkPerformanceDataSource
import com.example.networkinfo.data.performance.PingResult
import com.example.networkinfo.data.performance.SpeedTestDataSource
import com.example.networkinfo.data.performance.SpeedTestResult
import com.example.networkinfo.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun PerformanceScreen(navController: NavController) {
    val scope = rememberCoroutineScope()
    val perfDataSource = remember { NetworkPerformanceDataSource() }
    val speedDataSource = remember { SpeedTestDataSource() }

    var pingResult by remember { mutableStateOf(PingResult(stability = "Ready to test")) }
    var speedResult by remember { mutableStateOf(SpeedTestResult(statusText = "Ready to test")) }
    var isTestingPing by remember { mutableStateOf(false) }
    var isTestingSpeed by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(TelecomDarkBackground)
            .statusBarsPadding()
    ) {
        // Top Bar
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = TelecomSurface,
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = TelecomPrimary)
                }
                Text(
                    text = "Network Performance & Speed Test",
                    color = TelecomTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Ping & Latency Card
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
                            Icon(Icons.Default.Speed, contentDescription = null, tint = TelecomPrimary)
                            Text("Ping & Latency Test", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                        }
                        Button(
                            onClick = {
                                if (!isTestingPing) {
                                    isTestingPing = true
                                    scope.launch {
                                        pingResult = perfDataSource.measurePing()
                                        isTestingPing = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TelecomPrimary),
                            enabled = !isTestingPing
                        ) {
                            Text(if (isTestingPing) "Testing..." else "Start Ping", color = TelecomDarkBackground)
                        }
                    }

                    HorizontalDivider(color = TelecomSurfaceVariant)

                    ParameterRow("Current Latency", "${pingResult.currentMs} ms")
                    ParameterRow("Minimum Latency", "${pingResult.minMs} ms")
                    ParameterRow("Average Latency", "${pingResult.avgMs} ms")
                    ParameterRow("Maximum Latency", "${pingResult.maxMs} ms")
                    ParameterRow("Jitter Variation", "${pingResult.jitterMs} ms")
                    ParameterRow("Packet Loss", String.format(Locale.US, "%.1f %%", pingResult.packetLossPercent))
                    ParameterRow("Connection Stability", pingResult.stability)
                }
            }

            // Speed Test Card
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
                        Text("Internet Speed Test", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                        Button(
                            onClick = {
                                if (!isTestingSpeed) {
                                    isTestingSpeed = true
                                    scope.launch {
                                        speedDataSource.runSpeedTest { res ->
                                            speedResult = res
                                        }
                                        isTestingSpeed = false
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = TelecomSecondary),
                            enabled = !isTestingSpeed
                        ) {
                            Text(if (isTestingSpeed) "Testing..." else "Start Speed Test", color = Color.White)
                        }
                    }

                    HorizontalDivider(color = TelecomSurfaceVariant)

                    ParameterRow("Status", speedResult.statusText)
                    ParameterRow("Download Speed", String.format(Locale.US, "%.2f Mbps", speedResult.downloadMbps))
                    ParameterRow("Upload Speed", String.format(Locale.US, "%.2f Mbps", speedResult.uploadMbps))
                    ParameterRow("Peak Download", String.format(Locale.US, "%.2f Mbps", speedResult.peakDownloadMbps))
                }
            }
        }
    }
}
