@file:Suppress("DEPRECATION")
package com.example.networkinfo.data.wifi

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build

data class WifiInfoModel(
    val isConnected: Boolean = false,
    val ssid: String = "N/A",
    val bssid: String = "N/A",
    val rssi: Int = -100,
    val signalQuality: String = "N/A",
    val signalBars: Int = 0,
    val frequencyMHz: Int = 0,
    val band: String = "N/A",
    val channel: Int = 0,
    val linkSpeedMbps: Int = 0,
    val ipAddress: String = "N/A",
    val gateway: String = "N/A",
    val securityType: String = "N/A"
)

class WifiDataSource(private val context: Context) {
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    @SuppressLint("MissingPermission")
    fun getWifiInfo(): WifiInfoModel {
        val cm = connectivityManager
        val wm = wifiManager

        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)
        val isWifiConnected = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true

        if (!isWifiConnected && wm == null) {
            return WifiInfoModel(isConnected = false)
        }

        var ssid = "N/A"
        var bssid = "N/A"
        var rssi = -100
        var linkSpeed = 0
        var freq = 0

        try {
            val wifiInfo = wm?.connectionInfo
            if (wifiInfo != null) {
                ssid = wifiInfo.ssid?.removeSurrounding("\"") ?: "N/A"
                bssid = wifiInfo.bssid ?: "N/A"
                rssi = wifiInfo.rssi
                linkSpeed = wifiInfo.linkSpeed
                freq = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                    wifiInfo.frequency
                } else {
                    0
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val quality = getSignalQuality(rssi)
        val bars = getSignalBars(rssi)
        val band = getWifiBand(freq)
        val channel = getChannelFromFrequency(freq)

        // IP & Gateway info
        var ipStr = "N/A"
        var gwStr = "N/A"
        try {
            val dhcp = wm?.dhcpInfo
            if (dhcp != null) {
                ipStr = formatIpAddress(dhcp.ipAddress)
                gwStr = formatIpAddress(dhcp.gateway)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return WifiInfoModel(
            isConnected = isWifiConnected || ssid != "N/A",
            ssid = ssid,
            bssid = bssid,
            rssi = rssi,
            signalQuality = quality,
            signalBars = bars,
            frequencyMHz = freq,
            band = band,
            channel = channel,
            linkSpeedMbps = linkSpeed,
            ipAddress = ipStr,
            gateway = gwStr,
            securityType = "WPA2 / WPA3 / Secure"
        )
    }

    private fun getSignalQuality(rssi: Int): String {
        return when {
            rssi == -100 -> "Disconnected"
            rssi >= -50 -> "Excellent"
            rssi >= -60 -> "Good"
            rssi >= -70 -> "Fair"
            rssi >= -80 -> "Weak"
            else -> "Very Weak"
        }
    }

    private fun getSignalBars(rssi: Int): Int {
        return when {
            rssi >= -55 -> 4
            rssi >= -68 -> 3
            rssi >= -80 -> 2
            rssi >= -90 -> 1
            else -> 0
        }
    }

    private fun getWifiBand(freqMHz: Int): String {
        return when {
            freqMHz in 2400..2500 -> "2.4 GHz"
            freqMHz in 4900..5900 -> "5 GHz"
            freqMHz >= 5925 -> "6 GHz"
            else -> "N/A"
        }
    }

    private fun getChannelFromFrequency(freq: Int): Int {
        return when {
            freq in 2412..2484 -> (freq - 2412) / 5 + 1
            freq in 5170..5825 -> (freq - 5170) / 5 + 34
            else -> 0
        }
    }

    private fun formatIpAddress(ip: Int): String {
        return String.format(
            "%d.%d.%d.%d",
            (ip and 0xff),
            (ip shr 8 and 0xff),
            (ip shr 16 and 0xff),
            (ip shr 24 and 0xff)
        )
    }
}
