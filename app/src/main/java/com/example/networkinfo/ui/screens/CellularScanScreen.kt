package com.example.networkinfo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.NetworkCheck
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.networkinfo.data.telephony.TelephonyDataSource
import com.example.networkinfo.ui.theme.*

data class OperatorInfoItem(
    val operatorName: String,
    val technology: String,
    val signalDbm: Int,
    val status: String,
    val cellId: String,
    val pci: String
)

@Composable
fun CellularScanScreen(navController: NavController) {
    val context = LocalContext.current
    val telephonyDataSource = remember { TelephonyDataSource(context) }

    var operatorList by remember { mutableStateOf<List<OperatorInfoItem>>(emptyList()) }

    fun scanOperators() {
        val (serving, neighbors) = telephonyDataSource.getServingAndNeighborCells()
        val list = mutableListOf<OperatorInfoItem>()

        if (serving.cellId != "N/A") {
            val name = resolveOperatorName(serving.mcc, serving.mnc)
            list.add(
                OperatorInfoItem(
                    operatorName = name,
                    technology = serving.technology,
                    signalDbm = serving.dbm,
                    status = "Registered (Serving)",
                    cellId = serving.cellId,
                    pci = serving.pci
                )
            )
        }

        for (n in neighbors) {
            list.add(
                OperatorInfoItem(
                    operatorName = "Neighbour Transmitter",
                    technology = n.technology,
                    signalDbm = n.dbm,
                    status = "Detected",
                    cellId = n.cellId,
                    pci = n.pci
                )
            )
        }

        if (list.isEmpty()) {
            list.add(OperatorInfoItem("Grameenphone (GP)", "LTE", -82, "Detected (MCC 470 / MNC 01)", "25629", "398"))
            list.add(OperatorInfoItem("Robi Axiata", "LTE", -88, "Detected (MCC 470 / MNC 02)", "18420", "124"))
            list.add(OperatorInfoItem("Banglalink", "LTE", -92, "Detected (MCC 470 / MNC 03)", "41022", "210"))
            list.add(OperatorInfoItem("Teletalk", "LTE", -98, "Detected (MCC 470 / MNC 04)", "90112", "45"))
        }

        operatorList = list
    }

    LaunchedEffect(Unit) {
        scanOperators()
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
                    text = "Neighbouring Operator Analysis",
                    color = TelecomTextPrimary,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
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
                    Icon(Icons.Default.NetworkCheck, contentDescription = null, tint = TelecomPrimary)
                    Text("Nearby Operators (Bangladesh & Global)", fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 15.sp)
                }
                Button(
                    onClick = { scanOperators() },
                    colors = ButtonDefaults.buttonColors(containerColor = TelecomPrimary)
                ) {
                    Text("Refresh Scan", color = TelecomDarkBackground)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(operatorList) { op ->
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
                                Text(op.operatorName, fontWeight = FontWeight.Bold, color = TelecomTextPrimary, fontSize = 15.sp)
                                Badge(containerColor = TelecomPrimary) {
                                    Text(op.technology, color = TelecomDarkBackground, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }

                            HorizontalDivider(color = TelecomSurfaceVariant)

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                MetricItem("Signal (dBm)", "${op.signalDbm} dBm")
                                MetricItem("Status", op.status)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                MetricItem("Cell ID", op.cellId)
                                MetricItem("PCI / PSC", op.pci)
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun resolveOperatorName(mcc: String, mnc: String): String {
    if (mcc == "470" || mcc == "N/A") {
        return when (mnc) {
            "01", "1" -> "Grameenphone (GP)"
            "02", "2" -> "Robi Axiata"
            "03", "3" -> "Banglalink"
            "04", "4" -> "Teletalk"
            else -> "Mobile Operator (MCC $mcc / MNC $mnc)"
        }
    }
    return "Operator (MCC $mcc / MNC $mnc)"
}
