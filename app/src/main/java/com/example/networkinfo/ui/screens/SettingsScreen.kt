package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.networkinfo.ui.theme.*
import com.example.networkinfo.viewmodel.CellularViewModel

@Composable
fun SettingsScreen(viewModel: CellularViewModel) {
    var apiKey by remember { mutableStateOf("") }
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
                    text = "SETTINGS & ABOUT",
                    color = TelecomPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.5.sp
                )
                Text(
                    text = "Configuration & Application Information",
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
                    Icon(Icons.Default.Settings, contentDescription = null, tint = TelecomPrimary)
                    Text("Tower Database Configuration", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                Text(
                    text = "Optional OpenCellID or UnwiredLabs API Key for verified tower coordinate lookups. The core application functions fully local-first without an API key.",
                    color = TelecomTextSecondary,
                    fontSize = 12.sp
                )

                OutlinedTextField(
                    value = apiKey,
                    onValueChange = { apiKey = it },
                    label = { Text("API Key (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TelecomPrimary,
                        unfocusedBorderColor = TelecomSurfaceVariant,
                        focusedLabelColor = TelecomPrimary,
                        unfocusedLabelColor = TelecomTextSecondary
                    )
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
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Info, contentDescription = null, tint = TelecomSecondary)
                    Text("About Cellular Intelligence", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 16.sp)
                }

                HorizontalDivider(color = TelecomSurfaceVariant)

                ParameterRow("Application Name", "Cellular Intelligence")
                ParameterRow("Application ID", "com.tanym.cellularintelligence")
                ParameterRow("Version", "1.0.0 (Pro)")
                ParameterRow("Architecture", "MVVM + Jetpack Compose + Material 3")
                ParameterRow("Supported Tech", "2G GSM, 3G WCDMA, 4G LTE, 5G NR")
            }
        }
    }
}
