package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        HistoryEntity::class,
        ApiCacheEntity::class,
        QuotaUsageEntity::class,
        ReportLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ShinobiDatabase : RoomDatabase() {
    abstract fun shinobiDao(): ShinobiDao

    companion object {
        @Volatile
        private var INSTANCE: ShinobiDatabase? = null

        fun getInstance(context: Context): ShinobiDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShinobiDatabase::class.java,
                    "rivankhand_shinobi.db"
                ).fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
