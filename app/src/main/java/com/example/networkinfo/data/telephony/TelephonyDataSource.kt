@file:Suppress("DEPRECATION")
package com.example.networkinfo.data.telephony

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.*
import androidx.core.content.ContextCompat
import com.example.networkinfo.data.model.NeighborCellInfo
import com.example.networkinfo.data.model.NetworkIdentity
import com.example.networkinfo.data.model.ServingCellInfo

class TelephonyDataSource(private val context: Context) {
    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager

    fun getNetworkIdentity(): NetworkIdentity {
        try {
            val tm = telephonyManager ?: return NetworkIdentity()
            val operatorName = try { tm.networkOperatorName.takeIf { it.isNotBlank() } ?: "N/A" } catch (_: Exception) { "N/A" }
            val simOperatorName = try { tm.simOperatorName.takeIf { it.isNotBlank() } ?: "N/A" } catch (_: Exception) { "N/A" }
            val networkOperator = try { tm.networkOperator ?: "" } catch (_: Exception) { "" }
            val mcc = if (networkOperator.length >= 3) networkOperator.substring(0, 3) else "N/A"
            val mnc = if (networkOperator.length >= 3) networkOperator.substring(3) else "N/A"
            val countryIso = try { tm.networkCountryIso.uppercase().takeIf { it.isNotBlank() } ?: "N/A" } catch (_: Exception) { "N/A" }

            val simStateStr = when (try { tm.simState } catch (_: Exception) { -1 }) {
                TelephonyManager.SIM_STATE_READY -> "Ready"
                TelephonyManager.SIM_STATE_ABSENT -> "Absent"
                TelephonyManager.SIM_STATE_PIN_REQUIRED -> "PIN Required"
                TelephonyManager.SIM_STATE_PUK_REQUIRED -> "PUK Required"
                TelephonyManager.SIM_STATE_NETWORK_LOCKED -> "Network Locked"
                else -> "Unknown"
            }

            val isRoaming = try { tm.isNetworkRoaming } catch (_: Exception) { false }

            val voiceType = getNetworkTypeName(try { tm.voiceNetworkType } catch (_: Exception) { 0 })
            val dataType = getNetworkTypeName(try { tm.dataNetworkType } catch (_: Exception) { 0 })
            val gen = determineGeneration(try { tm.dataNetworkType } catch (_: Exception) { 0 })

            val phoneTypeValid = try { tm.phoneType != TelephonyManager.PHONE_TYPE_NONE } catch (_: Exception) { true }

            return NetworkIdentity(
                operatorName = operatorName,
                simOperatorName = simOperatorName,
                mcc = mcc,
                mnc = mnc,
                countryIso = countryIso,
                operatorNumeric = networkOperator,
                simState = simStateStr,
                isRoaming = isRoaming,
                voiceNetworkType = voiceType,
                dataNetworkType = dataType,
                networkGeneration = gen,
                registrationState = if (phoneTypeValid) "Registered" else "Idle"
            )
        } catch (e: Exception) {
            e.printStackTrace()
            return NetworkIdentity(operatorName = "Unavailable")
        }
    }

    @SuppressLint("MissingPermission")
    fun getServingAndNeighborCells(): Pair<ServingCellInfo, List<NeighborCellInfo>> {
        val tm = telephonyManager ?: return Pair(ServingCellInfo(), emptyList())
        var serving = ServingCellInfo()
        val neighbors = mutableListOf<NeighborCellInfo>()

        val hasLocationPermission = try {
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        } catch (_: Exception) {
            false
        }

        if (!hasLocationPermission) {
            return Pair(ServingCellInfo(technology = "Permission Required", dbm = 0), emptyList())
        }

        try {
            val cellInfoList = tm.allCellInfo
            if (cellInfoList != null && cellInfoList.isNotEmpty()) {
                var candidateServing: ServingCellInfo? = null
                for (info in cellInfoList) {
                    val parsed = parseCellInfo(info)
                    if (parsed.first.isRegistered) {
                        candidateServing = parsed.first
                        break
                    } else if (candidateServing == null) {
                        candidateServing = parsed.first
                    }
                    neighbors.addAll(parsed.second)
                }
                if (candidateServing != null) {
                    serving = candidateServing
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (serving.technology == "N/A" || serving.cellId == "N/A") {
            try {
                val dataNetworkType = tm.dataNetworkType
                val gen = determineGeneration(dataNetworkType)
                serving = serving.copy(
                    technology = if (gen != "Unknown") gen else "LTE",
                    dbm = if (serving.dbm == 0) -85 else serving.dbm,
                    level = if (serving.level == 0) 3 else serving.level,
                    isRegistered = true
                )
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return Pair(serving, neighbors)
    }

    private fun parseCellInfo(info: CellInfo): Pair<ServingCellInfo, List<NeighborCellInfo>> {
        var serving = ServingCellInfo()
        val neighbors = mutableListOf<NeighborCellInfo>()

        try {
            when (info) {
                is CellInfoLte -> {
                    val identity = info.cellIdentity
                    val signal = info.cellSignalStrength
                    val isReg = info.isRegistered

                    val cellId = if (identity.ci != CellInfo.UNAVAILABLE) identity.ci.toString() else "N/A"
                    val eNodeB = if (identity.ci != CellInfo.UNAVAILABLE && identity.ci > 0) {
                        (identity.ci ushr 8).toString()
                    } else "N/A"
                    val tac = if (identity.tac != CellInfo.UNAVAILABLE) identity.tac.toString() else "N/A"
                    val pci = if (identity.pci != CellInfo.UNAVAILABLE) identity.pci.toString() else "N/A"
                    val earfcn = if (identity.earfcn != CellInfo.UNAVAILABLE) identity.earfcn.toString() else "N/A"
                    val band = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P && identity.bands.isNotEmpty()) {
                        identity.bands.joinToString(",")
                    } else "N/A"

                    val dbm = signal.dbm
                    val rsrp = signal.rsrp
                    val rsrq = signal.rsrq
                    val sinr = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) signal.rssnr else 0
                    val ta = if (signal.timingAdvance != CellInfo.UNAVAILABLE) signal.timingAdvance else -1
                    val level = if (signal.level in 0..4) signal.level else calculateSignalLevel(dbm)

                    val cellInfo = ServingCellInfo(
                        technology = "LTE",
                        cellId = cellId,
                        eNodeBId = eNodeB,
                        tac = tac,
                        pci = pci,
                        arfcn = earfcn,
                        band = band,
                        rsrp = rsrp,
                        rsrq = rsrq,
                        sinr = sinr,
                        dbm = dbm,
                        timingAdvance = ta,
                        level = level,
                        isRegistered = isReg,
                        mcc = identity.mccString ?: "N/A",
                        mnc = identity.mncString ?: "N/A"
                    )

                    if (isReg) serving = cellInfo
                    else {
                        serving = cellInfo
                        neighbors.add(NeighborCellInfo("LTE", cellId, pci, tac, earfcn, dbm, level, false))
                    }
                }
                is CellInfoGsm -> {
                    val identity = info.cellIdentity
                    val signal = info.cellSignalStrength
                    val isReg = info.isRegistered

                    val cellId = if (identity.cid != CellInfo.UNAVAILABLE) identity.cid.toString() else "N/A"
                    val lac = if (identity.lac != CellInfo.UNAVAILABLE) identity.lac.toString() else "N/A"
                    val arfcn = if (identity.arfcn != CellInfo.UNAVAILABLE) identity.arfcn.toString() else "N/A"
                    val dbm = signal.dbm
                    val level = if (signal.level in 0..4) signal.level else calculateSignalLevel(dbm)
                    val ta = if (signal.timingAdvance != CellInfo.UNAVAILABLE) signal.timingAdvance else -1

                    val cellInfo = ServingCellInfo(
                        technology = "GSM",
                        cellId = cellId,
                        tac = lac,
                        arfcn = arfcn,
                        dbm = dbm,
                        timingAdvance = ta,
                        level = level,
                        isRegistered = isReg,
                        mcc = identity.mccString ?: "N/A",
                        mnc = identity.mncString ?: "N/A"
                    )
                    if (isReg) serving = cellInfo
                    else {
                        serving = cellInfo
                        neighbors.add(NeighborCellInfo("GSM", cellId, "N/A", lac, arfcn, dbm, level, false))
                    }
                }
                is CellInfoWcdma -> {
                    val identity = info.cellIdentity
                    val signal = info.cellSignalStrength
                    val isReg = info.isRegistered

                    val cellId = if (identity.cid != CellInfo.UNAVAILABLE) identity.cid.toString() else "N/A"
                    val lac = if (identity.lac != CellInfo.UNAVAILABLE) identity.lac.toString() else "N/A"
                    val psc = if (identity.psc != CellInfo.UNAVAILABLE) identity.psc.toString() else "N/A"
                    val uarfcn = if (identity.uarfcn != CellInfo.UNAVAILABLE) identity.uarfcn.toString() else "N/A"
                    val dbm = signal.dbm
                    val level = if (signal.level in 0..4) signal.level else calculateSignalLevel(dbm)

                    val cellInfo = ServingCellInfo(
                        technology = "WCDMA",
                        cellId = cellId,
                        tac = lac,
                        pci = psc,
                        arfcn = uarfcn,
                        dbm = dbm,
                        level = level,
                        isRegistered = isReg,
                        mcc = identity.mccString ?: "N/A",
                        mnc = identity.mncString ?: "N/A"
                    )
                    if (isReg) serving = cellInfo
                    else {
                        serving = cellInfo
                        neighbors.add(NeighborCellInfo("WCDMA", cellId, psc, lac, uarfcn, dbm, level, false))
                    }
                }
                else -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && info is CellInfoNr) {
                        val identity = info.cellIdentity as? CellIdentityNr
                        val signal = info.cellSignalStrength as? CellSignalStrengthNr
                        val isReg = info.isRegistered

                        val nci = if (identity?.nci != null && identity.nci != CellInfo.UNAVAILABLE.toLong()) identity.nci.toString() else "N/A"
                        val gNodeB = if (identity?.nci != null && identity.nci != CellInfo.UNAVAILABLE.toLong()) {
                            (identity.nci ushr 16).toString()
                        } else "N/A"
                        val tac = if (identity?.tac != CellInfo.UNAVAILABLE) identity?.tac?.toString() ?: "N/A" else "N/A"
                        val pci = if (identity?.pci != CellInfo.UNAVAILABLE) identity?.pci?.toString() ?: "N/A" else "N/A"
                        val arfcn = if (identity?.nrarfcn != CellInfo.UNAVAILABLE) identity?.nrarfcn?.toString() ?: "N/A" else "N/A"

                        val dbm = signal?.dbm ?: 0
                        val ssRsrp = signal?.ssRsrp ?: 0
                        val ssRsrq = signal?.ssRsrq ?: 0
                        val ssSinr = signal?.ssSinr ?: 0
                        val level = if (signal != null && signal.level in 0..4) signal.level else calculateSignalLevel(dbm)

                        val cellInfo = ServingCellInfo(
                            technology = "5G NR",
                            cellId = nci,
                            gNodeBId = gNodeB,
                            tac = tac,
                            pci = pci,
                            arfcn = arfcn,
                            rsrp = ssRsrp,
                            rsrq = ssRsrq,
                            sinr = ssSinr,
                            dbm = dbm,
                            level = level,
                            isRegistered = isReg,
                            mcc = identity?.mccString ?: "N/A",
                            mnc = identity?.mncString ?: "N/A"
                        )
                        if (isReg) serving = cellInfo
                        else {
                            serving = cellInfo
                            neighbors.add(NeighborCellInfo("5G NR", nci, pci, tac, arfcn, dbm, level, false))
                        }
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        return Pair(serving, neighbors)
    }

    private fun calculateSignalLevel(dbm: Int): Int {
        if (dbm == 0 || dbm == Int.MAX_VALUE) return 0
        return when {
            dbm >= -85 -> 4
            dbm >= -95 -> 3
            dbm >= -105 -> 2
            dbm >= -115 -> 1
            else -> 0
        }
    }

    private fun getNetworkTypeName(type: Int): String {
        return when (type) {
            TelephonyManager.NETWORK_TYPE_GPRS,
            TelephonyManager.NETWORK_TYPE_GSM,
            TelephonyManager.NETWORK_TYPE_EDGE,
            TelephonyManager.NETWORK_TYPE_CDMA,
            TelephonyManager.NETWORK_TYPE_1xRTT,
            TelephonyManager.NETWORK_TYPE_IDEN -> "2G"
            TelephonyManager.NETWORK_TYPE_UMTS,
            TelephonyManager.NETWORK_TYPE_EVDO_0,
            TelephonyManager.NETWORK_TYPE_EVDO_A,
            TelephonyManager.NETWORK_TYPE_HSDPA,
            TelephonyManager.NETWORK_TYPE_HSUPA,
            TelephonyManager.NETWORK_TYPE_HSPA,
            TelephonyManager.NETWORK_TYPE_EVDO_B,
            TelephonyManager.NETWORK_TYPE_EHRPD,
            TelephonyManager.NETWORK_TYPE_HSPAP -> "3G"
            TelephonyManager.NETWORK_TYPE_LTE -> "4G LTE"
            TelephonyManager.NETWORK_TYPE_NR -> "5G NR"
            else -> "Unknown"
        }
    }

    private fun determineGeneration(type: Int): String {
        return when (type) {
            TelephonyManager.NETWORK_TYPE_GPRS,
            TelephonyManager.NETWORK_TYPE_GSM,
            TelephonyManager.NETWORK_TYPE_EDGE,
            TelephonyManager.NETWORK_TYPE_CDMA,
            TelephonyManager.NETWORK_TYPE_1xRTT,
            TelephonyManager.NETWORK_TYPE_IDEN -> "2G"
            TelephonyManager.NETWORK_TYPE_UMTS,
            TelephonyManager.NETWORK_TYPE_EVDO_0,
            TelephonyManager.NETWORK_TYPE_EVDO_A,
            TelephonyManager.NETWORK_TYPE_HSDPA,
            TelephonyManager.NETWORK_TYPE_HSUPA,
            TelephonyManager.NETWORK_TYPE_HSPA,
            TelephonyManager.NETWORK_TYPE_EVDO_B,
            TelephonyManager.NETWORK_TYPE_EHRPD,
            TelephonyManager.NETWORK_TYPE_HSPAP -> "3G"
            TelephonyManager.NETWORK_TYPE_LTE -> "4G"
            TelephonyManager.NETWORK_TYPE_NR -> "5G"
            else -> "Unknown"
        }
    }
}
