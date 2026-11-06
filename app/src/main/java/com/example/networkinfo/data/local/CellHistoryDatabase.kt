package com.example.networkinfo.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [CellHistoryEntity::class], version = 1, exportSchema = false)
abstract class CellHistoryDatabase : RoomDatabase() {
    abstract fun cellHistoryDao(): CellHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: CellHistoryDatabase? = null

        fun getDatabase(context: Context): CellHistoryDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    CellHistoryDatabase::class.java,
                    "cell_history_database"
                )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
