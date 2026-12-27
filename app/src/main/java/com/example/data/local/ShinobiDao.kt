package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ShinobiDao {
    // Favorites
    @Query("SELECT * FROM favorites ORDER BY createdAt DESC")
    fun observeFavorites(): Flow<List<FavoriteEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE id = :id)")
    suspend fun isFavorite(id: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFavorite(item: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun deleteFavorite(id: String)

    @Query("DELETE FROM favorites")
    suspend fun clearFavorites()

    // History
    @Query("SELECT * FROM history ORDER BY createdAt DESC LIMIT 200")
    fun observeHistory(): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(item: HistoryEntity)

    @Query("DELETE FROM history WHERE id = :id")
    suspend fun deleteHistory(id: Long)

    @Query("DELETE FROM history")
    suspend fun clearHistory()

    // Cache
    @Query("SELECT * FROM api_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getCache(key: String): ApiCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putCache(entry: ApiCacheEntity)

    @Query("DELETE FROM api_cache")
    suspend fun clearCache()

    @Query("SELECT COUNT(*) FROM api_cache")
    fun observeCacheCount(): Flow<Int>

    // Quota Usage
    @Query("SELECT * FROM quota_usage WHERE dayKey = :dayKey LIMIT 1")
    fun observeQuota(dayKey: String): Flow<QuotaUsageEntity?>

    @Query("SELECT * FROM quota_usage WHERE dayKey = :dayKey LIMIT 1")
    suspend fun getQuotaOnce(dayKey: String): QuotaUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertQuota(quota: QuotaUsageEntity)

    // Reports
    @Query("SELECT * FROM reports ORDER BY createdAt DESC LIMIT 100")
    fun observeReports(): Flow<List<ReportLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: ReportLogEntity)

    @Query("DELETE FROM reports")
    suspend fun clearReports()
}
