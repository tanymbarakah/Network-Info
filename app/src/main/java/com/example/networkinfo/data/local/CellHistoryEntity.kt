package com.example.networkinfo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cell_history")
data class CellHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val timestamp: Long,
    val dbm: Int,
    val rsrp: Int,
    val rsrq: Int,
    val sinr: Int,
    val technology: String,
    val cellId: String,
    val operatorName: String
)
