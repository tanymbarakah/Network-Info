package com.example.networkinfo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CellTower
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.networkinfo.data.traffic.NetworkTrafficDataSource
import com.example.networkinfo.data.traffic.NetworkTrafficModel
import com.example.networkinfo.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import java.util.Locale

@Composable
fun LiveNetworkWidget() {
    val context = LocalContext.current
    val dataSource = remember { NetworkTrafficDataSource(context) }
    var traffic by remember { mutableStateOf(NetworkTrafficModel()) }

    val downloadHistory = remember { mutableStateListOf<Float>() }
    val uploadHistory = remember { mutableStateListOf<Float>() }

    LaunchedEffect(Unit) {
        while (isActive) {
            val t = dataSource.pollTraffic()
            traffic = t

            val downKb = t.downloadSpeedBps / 1024f
            val upKb = t.uploadSpeedBps / 1024f

            if (downloadHistory.size >= 25) downloadHistory.removeAt(0)
            if (uploadHistory.size >= 25) uploadHistory.removeAt(0)

            downloadHistory.add(downKb)
            uploadHistory.add(upKb)

            delay(1000L)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(TelecomSurface.copy(alpha = 0.65f))
            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(20.dp))
            .padding(16.dp)
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                    Icon(
                        imageVector = if (traffic.connectionType == "Wi-Fi") Icons.Default.Wifi else Icons.Default.CellTower,
                        contentDescription = null,
                        tint = TelecomPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "LIVE NETWORK MONITOR",
                        color = TelecomTextPrimary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }

                Badge(containerColor = if (traffic.isActive) TelecomAccent else TelecomError) {
                    Text(
                        text = if (traffic.isActive) "LIVE" else "OFFLINE",
                        color = Color.Black,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SpeedStatItem(
                    label = "DOWNLOAD",
                    speedText = formatSpeed(traffic.downloadSpeedBps),
                    color = TelecomPrimary
                )
                SpeedStatItem(
                    label = "UPLOAD",
                    speedText = formatSpeed(traffic.uploadSpeedBps),
                    color = TelecomAccent
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(0.5.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
                    .padding(8.dp)
            ) {
                if (downloadHistory.isNotEmpty() && uploadHistory.isNotEmpty()) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxVal = maxOf(
                            downloadHistory.maxOrNull() ?: 1f,
                            uploadHistory.maxOrNull() ?: 1f,
                            10f
                        )

                        val width = size.width
                        val height = size.height

                        val downPath = Path()
                        val upPath = Path()

                        val stepX = if (downloadHistory.size > 1) width / (downloadHistory.size - 1) else width

                        downloadHistory.forEachIndexed { index, value ->
                            val x = index * stepX
                            val y = height - (value / maxVal * height * 0.85f) - 5f
                            if (index == 0) downPath.moveTo(x, y) else downPath.lineTo(x, y)
                        }

                        uploadHistory.forEachIndexed { index, value ->
                            val x = index * stepX
                            val y = height - (value / maxVal * height * 0.85f) - 5f
                            if (index == 0) upPath.moveTo(x, y) else upPath.lineTo(x, y)
                        }

                        drawPath(
                            path = upPath,
                            color = TelecomAccent,
                            style = Stroke(width = 2.5f, cap = StrokeCap.Round)
                        )

                        drawPath(
                            path = downPath,
                            color = TelecomPrimary,
                            style = Stroke(width = 3f, cap = StrokeCap.Round)
                        )
                    }
                } else {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Gathering live traffic metrics...", color = TelecomTextSecondary, fontSize = 11.sp)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SecondaryStatColumn("Peak Down", formatSpeed(traffic.peakDownloadBps).let { "${it.first} ${it.second}" })
                SecondaryStatColumn("Peak Up", formatSpeed(traffic.peakUploadBps).let { "${it.first} ${it.second}" })
                SecondaryStatColumn("Total Down", formatBytes(traffic.totalDownloadBytes))
                SecondaryStatColumn("Total Up", formatBytes(traffic.totalUploadBytes))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mode: ${traffic.connectionType}",
                    color = TelecomTextSecondary,
                    fontSize = 11.sp
                )
                Text(
                    text = traffic.networkTitle,
                    color = TelecomPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun SpeedStatItem(label: String, speedText: Pair<String, String>, color: Color) {
    Column {
        Text(
            text = label,
            color = TelecomTextSecondary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = speedText.first,
                color = color,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = speedText.second,
                color = TelecomTextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.padding(bottom = 3.dp)
            )
        }
    }
}

@Composable
fun SecondaryStatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, color = TelecomTextSecondary, fontSize = 10.sp)
        Text(text = value, color = TelecomTextPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

fun formatSpeed(bytesPerSec: Long): Pair<String, String> {
    val bitsPerSec = bytesPerSec * 8L
    return when {
        bitsPerSec >= 1_000_000_000L -> String.format(Locale.US, "%.1f", bitsPerSec / 1_000_000_000f) to "Gbps"
        bitsPerSec >= 1_000_000L -> String.format(Locale.US, "%.1f", bitsPerSec / 1_000_000f) to "Mbps"
        bitsPerSec >= 1_000L -> String.format(Locale.US, "%.1f", bitsPerSec / 1_000f) to "Kbps"
        else -> "$bitsPerSec" to "bps"
    }
}

fun formatBytes(bytes: Long): String {
    return when {
        bytes >= 1_073_741_824L -> String.format(Locale.US, "%.2f GB", bytes / 1_073_741_824f)
        bytes >= 1_048_576L -> String.format(Locale.US, "%.2f MB", bytes / 1_048_576f)
        bytes >= 1_024L -> String.format(Locale.US, "%.1f KB", bytes / 1_024f)
        else -> "$bytes B"
    }
}
