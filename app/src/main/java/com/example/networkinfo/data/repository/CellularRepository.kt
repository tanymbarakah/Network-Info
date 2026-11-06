package com.example.networkinfo.data.repository

import android.content.Context
import com.example.networkinfo.data.local.CellHistoryDao
import com.example.networkinfo.data.local.CellHistoryEntity
import com.example.networkinfo.data.location.LocationDataSource
import com.example.networkinfo.data.model.*
import com.example.networkinfo.data.telephony.TelephonyDataSource
import com.example.networkinfo.data.tower.TowerLocator
import kotlinx.coroutines.flow.*

class CellularRepository(context: Context, private val historyDao: CellHistoryDao) {
    private val telephonyDataSource = TelephonyDataSource(context)
    private val locationDataSource = LocationDataSource(context)

    fun getNetworkIdentity(): NetworkIdentity {
        return telephonyDataSource.getNetworkIdentity()
    }

    fun getServingAndNeighborCells(): Pair<ServingCellInfo, List<NeighborCellInfo>> {
        return telephonyDataSource.getServingAndNeighborCells()
    }

    fun getLocationFlow(): Flow<LocationInfo> {
        return locationDataSource.getLocationFlow()
    }

    fun getHistoryFlow(): Flow<List<CellHistoryEntity>> {
        return historyDao.getAllHistory()
    }

    suspend fun saveHistoryRecord(record: CellHistoryEntity) {
        historyDao.insertRecord(record)
    }

    suspend fun clearHistory() {
        historyDao.clearHistory()
    }

    fun calculateTowerAnalysis(deviceLocation: LocationInfo, servingCell: ServingCellInfo): TowerAnalysisInfo {
        return TowerLocator.estimateTowerLocation(
            deviceLat = deviceLocation.latitude,
            deviceLon = deviceLocation.longitude,
            servingCell = servingCell
        )
    }
}
