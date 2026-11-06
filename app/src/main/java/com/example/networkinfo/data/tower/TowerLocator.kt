package com.example.networkinfo.data.tower

import com.example.networkinfo.data.model.ServingCellInfo
import com.example.networkinfo.data.model.TowerAnalysisInfo
import com.example.networkinfo.data.model.TowerStatus
import kotlin.math.*

object TowerLocator {

    fun calculateDistanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
                cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
                sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun calculateBearing(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val dLon = Math.toRadians(lon2 - lon1)
        val lat1Rad = Math.toRadians(lat1)
        val lat2Rad = Math.toRadians(lat2)

        val y = sin(dLon) * cos(lat2Rad)
        val x = cos(lat1Rad) * sin(lat2Rad) - sin(lat1Rad) * cos(lat2Rad) * cos(dLon)
        var bearing = Math.toDegrees(atan2(y, x)).toFloat()
        bearing = (bearing + 360) % 360
        return bearing
    }

    fun estimateTowerLocation(
        deviceLat: Double,
        deviceLon: Double,
        servingCell: ServingCellInfo
    ): TowerAnalysisInfo {
        if (servingCell.technology == "N/A" && servingCell.cellId == "N/A") {
            return TowerAnalysisInfo(
                status = TowerStatus.UNAVAILABLE,
                dataSource = "No Cellular Connection"
            )
        }

        var taDistanceMeters = -1.0
        if (servingCell.timingAdvance >= 0) {
            taDistanceMeters = when (servingCell.technology) {
                "LTE" -> servingCell.timingAdvance * 78.127
                "GSM" -> servingCell.timingAdvance * 550.0
                "NR" -> servingCell.timingAdvance * 26.0
                else -> servingCell.timingAdvance * 78.127
            }
        }

        val status = if (servingCell.isRegistered || servingCell.cellId != "N/A") {
            TowerStatus.ESTIMATED
        } else {
            TowerStatus.UNAVAILABLE
        }

        val distanceKm = if (taDistanceMeters >= 0) taDistanceMeters / 1000.0 else -1.0
        val dataSource = if (taDistanceMeters >= 0) {
            "Timing Advance Calculation (${servingCell.technology})"
        } else {
            "Cell Tower Coordinates Unavailable (Cell Connected)"
        }

        return TowerAnalysisInfo(
            estimatedLatitude = 0.0,
            estimatedLongitude = 0.0,
            distanceKm = distanceKm,
            bearingDegrees = 0f,
            status = status,
            dataSource = dataSource,
            lastUpdated = System.currentTimeMillis(),
            taDistanceMeters = taDistanceMeters
        )
    }
}
