package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val type: String, // VIDEO, CHANNEL, KEYWORD, ANALYSIS
    val title: String,
    val subtitle: String,
    val thumbnailUrl: String = "",
    val metricText: String = "",
    val url: String = "",
    val payloadJson: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "history")
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String, // SEARCH, CHANNEL, VIDEO, KEYWORD, SEO
    val query: String,
    val summary: String,
    val resultCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "api_cache")
data class ApiCacheEntity(
    @PrimaryKey val cacheKey: String,
    val responseJson: String,
    val cachedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "quota_usage")
data class QuotaUsageEntity(
    @PrimaryKey val dayKey: String, // yyyy-MM-dd
    val unitsUsed: Int = 0,
    val requestCount: Int = 0,
    val lastUpdated: Long = System.currentTimeMillis()
)

@Entity(tableName = "reports")
data class ReportLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val format: String,
    val fileName: String,
    val itemCount: Int,
    val createdAt: Long = System.currentTimeMillis()
)
