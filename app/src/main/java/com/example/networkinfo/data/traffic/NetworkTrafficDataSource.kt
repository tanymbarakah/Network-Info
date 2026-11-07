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
    val totalUploadBytes: Long = 0L
)

class NetworkTrafficDataSource(context: Context) {
    private val connectivityManager = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private var lastRxBytes: Long = TrafficStats.getTotalRxBytes()
    private var lastTxBytes: Long = TrafficStats.getTotalTxBytes()
    private var lastTimeMs: Long = System.currentTimeMillis()

    private val sessionRxStart: Long = lastRxBytes
    private val sessionTxStart: Long = lastTxBytes

    private var peakRxSpeed: Long = 0L
    private var peakTxSpeed: Long = 0L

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

        val timeDeltaSec = (currentTime - lastTimeMs) / 1000f
        var rxSpeed = 0L
        var txSpeed = 0L

        val unsupportedLong = TrafficStats.UNSUPPORTED.toLong()
        if (timeDeltaSec > 0f && lastRxBytes != unsupportedLong && lastTxBytes != unsupportedLong) {
            val rxDiff = currentRx - lastRxBytes
            val txDiff = currentTx - lastTxBytes
            if (rxDiff >= 0) rxSpeed = (rxDiff / timeDeltaSec).toLong()
            if (txDiff >= 0) txSpeed = (txDiff / timeDeltaSec).toLong()
        }

        lastRxBytes = currentRx
        lastTxBytes = currentTx
        lastTimeMs = currentTime

        peakRxSpeed = maxOf(peakRxSpeed, rxSpeed)
        peakTxSpeed = maxOf(peakTxSpeed, txSpeed)

        val totalRx = if (currentRx >= sessionRxStart) currentRx - sessionRxStart else 0L
        val totalTx = if (currentTx >= sessionTxStart) currentTx - sessionTxStart else 0L

        val networkTitle = if (isWifi) "Wi-Fi Active" else "Cellular Mobile Data"

        return NetworkTrafficModel(
            isActive = true,
            connectionType = connectionType,
            networkTitle = networkTitle,
            downloadSpeedBps = rxSpeed,
            uploadSpeedBps = txSpeed,
            peakDownloadBps = peakRxSpeed,
            peakUploadBps = peakTxSpeed,
            totalDownloadBytes = totalRx,
            totalUploadBytes = totalTx
        )
    }
}
