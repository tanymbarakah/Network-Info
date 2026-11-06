package com.example.networkinfo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CellHistoryDao {
    @Query("SELECT * FROM cell_history ORDER BY timestamp DESC LIMIT 200")
    fun getAllHistory(): Flow<List<CellHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: CellHistoryEntity)

    @Query("DELETE FROM cell_history")
    suspend fun clearHistory()
}
