package com.example.networkinfo.data.model

data class NetworkIdentity(
    val operatorName: String = "N/A",
    val simOperatorName: String = "N/A",
    val mcc: String = "N/A",
    val mnc: String = "N/A",
    val countryIso: String = "N/A",
    val operatorNumeric: String = "N/A",
    val simState: String = "N/A",
    val simSlotIndex: Int = 0,
    val isRoaming: Boolean = false,
    val voiceNetworkType: String = "N/A",
    val dataNetworkType: String = "N/A",
    val networkGeneration: String = "N/A", // 2G, 3G, 4G, 5G, Unknown
    val registrationState: String = "N/A"
)

data class ServingCellInfo(
    val technology: String = "N/A", // GSM, WCDMA, LTE, NR, Unknown
    val cellId: String = "N/A",
    val eNodeBId: String = "N/A",
    val gNodeBId: String = "N/A",
    val tac: String = "N/A",
    val pci: String = "N/A", // PCI for LTE/5G, PSC for WCDMA, BSIC for GSM
    val arfcn: String = "N/A", // EARFCN / NR-ARFCN / UARFCN / ARFCN
    val band: String = "N/A",
    val frequencyMHz: Double = 0.0,
    val bandwidthMHz: Double = 0.0,
    val rsrp: Int = 0, // dBm
    val rsrq: Int = 0, // dB
    val sinr: Int = 0, // dB
    val rssi: Int = 0, // dBm
    val dbm: Int = 0, // Signal strength in dBm
    val timingAdvance: Int = -1,
    val level: Int = 0, // 0-4 signal bars
    val isRegistered: Boolean = true,
    val mcc: String = "N/A",
    val mnc: String = "N/A"
)

data class NeighborCellInfo(
    val technology: String = "N/A",
    val cellId: String = "N/A",
    val pci: String = "N/A",
    val tac: String = "N/A",
    val arfcn: String = "N/A",
    val dbm: Int = 0,
    val level: Int = 0,
    val isRegistered: Boolean = false
)

data class LocationInfo(
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val altitude: Double = 0.0,
    val accuracy: Float = 0f,
    val speed: Float = 0f,
    val bearing: Float = 0f,
    val provider: String = "N/A",
    val timestamp: Long = 0L,
    val hasFix: Boolean = false
)

data class TowerAnalysisInfo(
    val estimatedLatitude: Double = 0.0,
    val estimatedLongitude: Double = 0.0,
    val distanceKm: Double = -1.0,
    val bearingDegrees: Float = 0f,
    val status: TowerStatus = TowerStatus.UNAVAILABLE,
    val dataSource: String = "Local Estimation / Heuristic",
    val lastUpdated: Long = 0L,
    val taDistanceMeters: Double = -1.0
)

enum class TowerStatus {
    VERIFIED_DATABASE,
    ESTIMATED,
    UNAVAILABLE
}

data class SignalHistoryRecord(
    val timestamp: Long,
    val dbm: Int,
    val rsrp: Int,
    val rsrq: Int,
    val sinr: Int,
    val technology: String,
    val cellId: String
)
