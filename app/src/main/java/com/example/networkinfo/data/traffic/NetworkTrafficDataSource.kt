package com.example.networkinfo.data.traffic

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.TrafficStats

data class NetworkTrafficModel(
    val isActive: Boolean = false,
    val connectionType: String = "Disconnected", // Wi-Fi / Cellular / Disconnected
    val networkTitle: String = "No Connection",
    val downloadSpeedBps: Long = 0L,
    val uploadSpeedBps: Long = 0L,
    val peakDownloadBps: Long = 0L,
    val peakUploadBps: Long = 0L,
    val totalDownloadBytes: Long = 0L,
    val totalUploadBytes: Long = 0L,
    val downloadHistoryKb: List<Float> = emptyList(),
    val uploadHistoryKb: List<Float> = emptyList()
)

class NetworkTrafficDataSource(private val context: Context) {
    private val connectivityManager = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val prefs = context.applicationContext.getSharedPreferences("NetworkTrafficPrefs", Context.MODE_PRIVATE)

    fun pollTraffic(): NetworkTrafficModel {
        val cm = connectivityManager
        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)

        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val connectionType = when {
            isWifi -> "Wi-Fi"
            isCellular -> "Cellular Data"
            else -> "Disconnected"
        }

        val isActive = isWifi || isCellular
        if (!isActive) {
            return NetworkTrafficModel(isActive = false, connectionType = "Disconnected")
        }

        val currentRx = TrafficStats.getTotalRxBytes()
        val currentTx = TrafficStats.getTotalTxBytes()
        val currentTime = System.currentTimeMillis()

        var lastRx = prefs.getLong("last_rx", currentRx)
        var lastTx = prefs.getLong("last_tx", currentTx)
        var lastTime = prefs.getLong("last_time", currentTime)

        val peakRx = prefs.getLong("peak_rx", 0L)
        val peakTx = prefs.getLong("peak_tx", 0L)
        val sessionStartRx = prefs.getLong("session_rx_start", 0L)
        val sessionStartTx = prefs.getLong("session_tx_start", 0L)

        var cachedRxSpeed = prefs.getLong("cached_rx_speed", 0L)
        var cachedTxSpeed = prefs.getLong("cached_tx_speed", 0L)

        val timeDeltaSec = (currentTime - lastTime) / 1000f
        val unsupportedLong = TrafficStats.UNSUPPORTED.toLong()

        if (timeDeltaSec >= 0.8f && lastRx != unsupportedLong && lastTx != unsupportedLong) {
            val rxDiff = currentRx - lastRx
            val txDiff = currentTx - lastTx
            if (rxDiff >= 0) {
                cachedRxSpeed = (rxDiff / timeDeltaSec).toLong()
            }
            if (txDiff >= 0) {
                cachedTxSpeed = (txDiff / timeDeltaSec).toLong()
            }
            lastRx = currentRx
            lastTx = currentTx
            lastTime = currentTime

            prefs.edit()
                .putLong("last_rx", lastRx)
                .putLong("last_tx", lastTx)
                .putLong("last_time", lastTime)
                .putLong("cached_rx_speed", cachedRxSpeed)
                .putLong("cached_tx_speed", cachedTxSpeed)
                .apply()
        }

        val newPeakRx = maxOf(peakRx, cachedRxSpeed)
        val newPeakTx = maxOf(peakTx, cachedTxSpeed)

        val actualSessionRxStart = if (sessionStartRx == 0L) currentRx else sessionStartRx
        val actualSessionTxStart = if (sessionStartTx == 0L) currentTx else sessionStartTx

        val totalRx = if (currentRx >= actualSessionRxStart) currentRx - actualSessionRxStart else 0L
        val totalTx = if (currentTx >= actualSessionTxStart) currentTx - actualSessionTxStart else 0L

        // Save session start if needed
        if (sessionStartRx == 0L || sessionStartTx == 0L) {
            prefs.edit()
                .putLong("session_rx_start", actualSessionRxStart)
                .putLong("session_tx_start", actualSessionTxStart)
                .apply()
        }

        val downKb = cachedRxSpeed / 1024f
        val upKb = cachedTxSpeed / 1024f

        // Retrieve and update history from SharedPreferences
        val historyStr = prefs.getString("down_history", "") ?: ""
        val upHistoryStr = prefs.getString("up_history", "") ?: ""

        val downList = if (historyStr.isNotEmpty()) historyStr.split(",").map { it.toFloatOrNull() ?: 0f }.toMutableList() else mutableListOf()
        val upList = if (upHistoryStr.isNotEmpty()) upHistoryStr.split(",").map { it.toFloatOrNull() ?: 0f }.toMutableList() else mutableListOf()

        // Only append new history sample if enough time passed to avoid duplicates
        val lastHistoryUpdate = prefs.getLong("last_history_time", 0L)
        if (currentTime - lastHistoryUpdate >= 900L) {
            if (downList.size >= 25) downList.removeAt(0)
            if (upList.size >= 25) upList.removeAt(0)
            downList.add(downKb)
            upList.add(upKb)

            prefs.edit()
                .putString("down_history", downList.joinToString(","))
                .putString("up_history", upList.joinToString(","))
                .putLong("last_history_time", currentTime)
                .apply()
        }

        val networkTitle = if (isWifi) "Wi-Fi Active" else "Cellular Mobile Data"

        return NetworkTrafficModel(
            isActive = true,
            connectionType = connectionType,
            networkTitle = networkTitle,
            downloadSpeedBps = cachedRxSpeed,
            uploadSpeedBps = cachedTxSpeed,
            peakDownloadBps = newPeakRx,
            peakUploadBps = newPeakTx,
            totalDownloadBytes = totalRx,
            totalUploadBytes = totalTx,
            downloadHistoryKb = downList.toList(),
            uploadHistoryKb = upList.toList()
        )
    }
}
