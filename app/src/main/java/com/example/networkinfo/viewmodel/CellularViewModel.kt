package com.example.networkinfo.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.networkinfo.data.local.CellHistoryDatabase
import com.example.networkinfo.data.local.CellHistoryEntity
import com.example.networkinfo.data.model.*
import com.example.networkinfo.data.repository.CellularRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class CellularViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CellularRepository by lazy {
        try {
            val database = CellHistoryDatabase.getDatabase(application)
            CellularRepository(application, database.cellHistoryDao())
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback repository if database fails
            CellularRepository(application, object : com.example.networkinfo.data.local.CellHistoryDao {
                override fun getAllHistory(): Flow<List<CellHistoryEntity>> = flowOf(emptyList())
                override suspend fun insertRecord(record: CellHistoryEntity) {}
                override suspend fun clearHistory() {}
            })
        }
    }

    private val _networkIdentity = MutableStateFlow(NetworkIdentity())
    val networkIdentity: StateFlow<NetworkIdentity> = _networkIdentity.asStateFlow()

    private val _servingCell = MutableStateFlow(ServingCellInfo())
    val servingCell: StateFlow<ServingCellInfo> = _servingCell.asStateFlow()

    private val _neighborCells = MutableStateFlow<List<NeighborCellInfo>>(emptyList())
    val neighborCells: StateFlow<List<NeighborCellInfo>> = _neighborCells.asStateFlow()

    private val _locationInfo = MutableStateFlow(LocationInfo())
    val locationInfo: StateFlow<LocationInfo> = _locationInfo.asStateFlow()

    private val _towerAnalysis = MutableStateFlow(TowerAnalysisInfo())
    val towerAnalysis: StateFlow<TowerAnalysisInfo> = _towerAnalysis.asStateFlow()

    val historyRecords: StateFlow<List<CellHistoryEntity>> = flowOf(emptyList<CellHistoryEntity>())
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _signalHistory = MutableStateFlow<List<SignalHistoryRecord>>(emptyList())
    val signalHistory: StateFlow<List<SignalHistoryRecord>> = _signalHistory.asStateFlow()

    private var pollingJob: Job? = null
    private var historyCounter = 0

    init {
        try {
            startMonitoring()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun restartLocation() {
        viewModelScope.launch {
            try {
                repository.getLocationFlow().collect { loc ->
                    _locationInfo.value = loc
                    updateTowerAnalysis()
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun startMonitoring() {
        if (pollingJob?.isActive == true) return

        viewModelScope.launch {
            while (isActive) {
                try {
                    repository.getLocationFlow().collect { loc ->
                        _locationInfo.value = loc
                        updateTowerAnalysis()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(3000L)
            }
        }

        pollingJob = viewModelScope.launch {
            while (isActive) {
                try {
                    refreshTelephonyData()
                } catch (e: Exception) {
                    e.printStackTrace()
                }
                delay(3000L)
            }
        }
    }

    fun refreshTelephonyData() {
        try {
            val identity = repository.getNetworkIdentity()
            _networkIdentity.value = identity

            val (serving, neighbors) = repository.getServingAndNeighborCells()
            _servingCell.value = serving
            _neighborCells.value = neighbors

            updateTowerAnalysis()

            val record = SignalHistoryRecord(
                timestamp = System.currentTimeMillis(),
                dbm = serving.dbm,
                rsrp = serving.rsrp,
                rsrq = serving.rsrq,
                sinr = serving.sinr,
                technology = serving.technology,
                cellId = serving.cellId
            )

            val currentList = _signalHistory.value.toMutableList()
            currentList.add(record)
            if (currentList.size > 50) currentList.removeAt(0)
            _signalHistory.value = currentList

            historyCounter++
            if (historyCounter >= 5) {
                historyCounter = 0
                viewModelScope.launch {
                    try {
                        repository.saveHistoryRecord(
                            CellHistoryEntity(
                                timestamp = record.timestamp,
                                dbm = record.dbm,
                                rsrp = record.rsrp,
                                rsrq = record.rsrq,
                                sinr = record.sinr,
                                technology = record.technology,
                                cellId = record.cellId,
                                operatorName = identity.operatorName
                            )
                        )
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun updateTowerAnalysis() {
        try {
            val loc = _locationInfo.value
            val serving = _servingCell.value
            val analysis = repository.calculateTowerAnalysis(loc, serving)
            _towerAnalysis.value = analysis
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            try {
                repository.clearHistory()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}
