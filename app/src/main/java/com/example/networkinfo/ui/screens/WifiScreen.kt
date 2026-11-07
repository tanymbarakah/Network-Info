package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.networkinfo.data.wifi.WifiDataSource
import com.example.networkinfo.data.wifi.WifiInfoModel
import com.example.networkinfo.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive

@Composable
fun WifiScreen(navController: NavController) {
    val context = LocalContext.current
    val wifiDataSource = remember { WifiDataSource(context) }
    var wifiInfo by remember { mutableStateOf(WifiInfoModel()) }
    val scrollState = rememberScrollState()

    LaunchedEffect(Unit) {
        while (isActive) {
            wifiInfo = wifiDataSource.getWifiInfo()
            delay(3000L)
        }
    }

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
                    text = "Wi-Fi Signal Intelligence",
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
            // Status Card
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
                            Icon(Icons.Default.Wifi, contentDescription = null, tint = TelecomPrimary)
                            Text("Connection Status", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                        }
                        Badge(containerColor = if (wifiInfo.isConnected) TelecomAccent else TelecomError) {
                            Text(
                                text = if (wifiInfo.isConnected) "Connected" else "Disconnected",
                                color = if (wifiInfo.isConnected) androidx.compose.ui.graphics.Color.Black else androidx.compose.ui.graphics.Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = TelecomSurfaceVariant)

                    ParameterRow("SSID (Network Name)", wifiInfo.ssid)
                    ParameterRow("BSSID (MAC Address)", wifiInfo.bssid)
                    ParameterRow("Signal Strength (RSSI)", "${wifiInfo.rssi} dBm")
                    ParameterRow("Signal Quality", wifiInfo.signalQuality)
                    ParameterRow("Signal Bars", "${wifiInfo.signalBars} / 4")
                }
            }

            // Technical Specifications Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = TelecomSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Technical Parameters", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                    HorizontalDivider(color = TelecomSurfaceVariant)

                    ParameterRow("Frequency", "${wifiInfo.frequencyMHz} MHz")
                    ParameterRow("Wi-Fi Band", wifiInfo.band)
                    ParameterRow("Channel Number", if (wifiInfo.channel > 0) "${wifiInfo.channel}" else "N/A")
                    ParameterRow("Link Speed", "${wifiInfo.linkSpeedMbps} Mbps")
                    ParameterRow("IP Address", wifiInfo.ipAddress)
                    ParameterRow("Gateway", wifiInfo.gateway)
                    ParameterRow("Security", wifiInfo.securityType)
                }
            }
        }
    }
}
