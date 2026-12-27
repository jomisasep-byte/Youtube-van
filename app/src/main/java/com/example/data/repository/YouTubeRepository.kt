package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.ApiCacheEntity
import com.example.data.local.FavoriteEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.QuotaUsageEntity
import com.example.data.local.ReportLogEntity
import com.example.data.local.ShinobiDao
import com.example.data.remote.YtChannelDto
import com.example.data.remote.YtErrorEnvelope
import com.example.data.remote.YtVideoDto
import com.example.data.remote.YouTubeApiService
import com.example.model.ApiKeySource
import com.example.model.ChannelProfile
import com.example.model.KeywordInsight
import com.example.model.SearchFilters
import com.example.model.VideoItem
import com.example.util.ShinobiAnalytics
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Ok<T>(val data: T, val fromCache: Boolean = false, val nextPageToken: String? = null) : ApiResult<T>()
    data class Err(val message: String, val isApiKeyIssue: Boolean = false) : ApiResult<Nothing>()
}

class YouTubeRepository(private val dao: ShinobiDao) {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val videoListAdapter = moshi.adapter<List<YtVideoDto>>(
        Types.newParameterizedType(List::class.java, YtVideoDto::class.java)
    )
    private val channelAdapter = moshi.adapter(YtChannelDto::class.java)
    private val errorAdapter = moshi.adapter(YtErrorEnvelope::class.java)

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(18, TimeUnit.SECONDS)
        .readTimeout(22, TimeUnit.SECONDS)
        .writeTimeout(18, TimeUnit.SECONDS)
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        })
        .build()

    private val api: YouTubeApiService = Retrofit.Builder()
        .baseUrl("https://www.googleapis.com/youtube/v3/")
        .client(okHttp)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(YouTubeApiService::class.java)

    private val cacheTtlMs = 30L * 60L * 1000L // 30 min cache to conserve API quota

    fun resolveApiKey(userOverride: String): Pair<String, ApiKeySource> {
        val overrideTrimmed = userOverride.trim()
        if (overrideTrimmed.isNotEmpty()) return overrideTrimmed to ApiKeySource.USER_OVERRIDE

        val buildKey = BuildConfig.YOUTUBE_API_KEY.trim()
        if (buildKey.isNotEmpty() && buildKey != "YOUR_YOUTUBE_DATA_API_V3_KEY") {
            return buildKey to ApiKeySource.BUILD_CONFIG
        }
        return "" to ApiKeySource.MISSING
    }

    fun observeFavorites(): Flow<List<FavoriteEntity>> = dao.observeFavorites()
    fun observeHistory(): Flow<List<HistoryEntity>> = dao.observeHistory()
    fun observeReports(): Flow<List<ReportLogEntity>> = dao.observeReports()
    fun observeCacheCount(): Flow<Int> = dao.observeCacheCount()
    fun observeTodayQuota(): Flow<QuotaUsageEntity?> = dao.observeQuota(todayKey())

    suspend fun toggleFavorite(item: FavoriteEntity): Boolean {
        val exists = dao.isFavorite(item.id)
        if (exists) {
            dao.deleteFavorite(item.id)
            return false
        }
        dao.upsertFavorite(item)
        return true
    }

    suspend fun deleteFavorite(id: String) = dao.deleteFavorite(id)
    suspend fun clearFavorites() = dao.clearFavorites()
    suspend fun logHistory(type: String, query: String, summary: String, resultCount: Int = 0) {
        dao.insertHistory(HistoryEntity(type = type, query = query, summary = summary, resultCount = resultCount))
    }
    suspend fun deleteHistory(id: Long) = dao.deleteHistory(id)
    suspend fun clearHistory() = dao.clearHistory()
    suspend fun clearCache() = dao.clearCache()
    suspend fun logReport(title: String, format: String, fileName: String, itemCount: Int) {
        dao.insertReport(ReportLogEntity(title = title, format = format, fileName = fileName, itemCount = itemCount))
    }

    suspend fun testConnection(userOverride: String): ApiResult<String> {
        val (key, source) = resolveApiKey(userOverride)
        if (key.isEmpty()) {
            return ApiResult.Err(
                "No YouTube Data API v3 key configured. Add YOUTUBE_API_KEY in AI Studio Secrets or enter your existing key in Settings.",
                isApiKeyIssue = true
            )
        }
        return try {
            val res = executeWithRetry {
                api.getVideos(
                    part = "id",
                    chart = "mostPopular",
                    regionCode = "ID",
                    maxResults = 1,
                    apiKey = key
                )
            }
            recordQuota(1)
            ApiResult.Ok("Connected via ${if (source == ApiKeySource.BUILD_CONFIG) "BuildConfig Secret" else "Local Config"} (${res.items.size} sample verified).")
        } catch (t: Throwable) {
            mapError(t)
        }
    }

    suspend fun searchVideos(
        query: String,
        filters: SearchFilters,
        userOverride: String,
        pageToken: String? = null,
        bypassCache: Boolean = false
    ): ApiResult<List<VideoItem>> {
        val (key, _) = resolveApiKey(userOverride)
        if (key.isEmpty()) return missingKeyError()
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return ApiResult.Err("Please enter a keyword to search.")

        val cacheKey = "search|$cleanQuery|${filters.regionCode}|${filters.relevanceLanguage}|${filters.categoryId}|${filters.videoType}|${filters.duration}|${filters.publishedAfterPreset}|${filters.order}|${filters.maxResults}|${pageToken.orEmpty()}"
        if (!bypassCache && pageToken == null) {
            readCachedVideos(cacheKey)?.let { cached ->
                return ApiResult.Ok(cached, fromCache = true)
            }
        }

        return try {
            val searchRes = executeWithRetry {
                api.search(
                    query = cleanQuery,
                    type = "video",
                    maxResults = filters.maxResults.coerceIn(5, 50),
                    order = filters.order,
                    regionCode = filters.regionCode.takeIf { it.isNotBlank() && it != "ALL" },
                    relevanceLanguage = filters.relevanceLanguage.takeIf { it.isNotBlank() && it != "all" },
                    videoCategoryId = filters.categoryId.takeIf { it.isNotBlank() },
                    videoDuration = filters.duration.takeIf { it != "any" },
                    videoType = filters.videoType.takeIf { it != "any" },
                    publishedAfter = ShinobiAnalytics.computePublishedAfterIso(filters.publishedAfterPreset),
                    pageToken = pageToken,
                    apiKey = key
                )
            }
            recordQuota(100)

            val ids = searchRes.items.mapNotNull { it.id?.videoId }.distinct()
            if (ids.isEmpty()) {
                return ApiResult.Ok(emptyList(), fromCache = false, nextPageToken = null)
            }

            val videoDtos = executeWithRetry {
                api.getVideos(
                    ids = ids.joinToString(","),
                    apiKey = key
                )
            }.items
            recordQuota(1)

            val items = videoDtos.map { mapVideoDto(it, cleanQuery) }
            if (pageToken == null) {
                writeCachedVideos(cacheKey, videoDtos)
            }
            logHistory("SEARCH", cleanQuery, "${items.size} videos (${filters.regionCode}, ${filters.order})", items.size)
            ApiResult.Ok(items, fromCache = false, nextPageToken = searchRes.nextPageToken)
        } catch (t: Throwable) {
            mapError(t)
        }
    }

    suspend fun getTrending(
        regionCode: String,
        categoryId: String,
        userOverride: String,
        maxResults: Int = 25,
        bypassCache: Boolean = false
    ): ApiResult<List<VideoItem>> {
        val (key, _) = resolveApiKey(userOverride)
        if (key.isEmpty()) return missingKeyError()

        val cacheKey = "trending|$regionCode|$categoryId|$maxResults"
        if (!bypassCache) {
            readCachedVideos(cacheKey)?.let { cached ->
                return ApiResult.Ok(cached, fromCache = true)
            }
        }

        return try {
            val res = executeWithRetry {
                api.getVideos(
                    part = "snippet,contentDetails,statistics",
                    chart = "mostPopular",
                    regionCode = regionCode.ifBlank { "ID" },
                    videoCategoryId = categoryId.takeIf { it.isNotBlank() },
                    maxResults = maxResults.coerceIn(5, 50),
                    apiKey = key
                )
            }
            recordQuota(1)
            val items = res.items.map { mapVideoDto(it, "Trending") }
            writeCachedVideos(cacheKey, res.items)
            ApiResult.Ok(items, fromCache = false, nextPageToken = res.nextPageToken)
        } catch (t: Throwable) {
            mapError(t)
        }
    }

    suspend fun fetchVideoByInput(
        urlOrId: String,
        userOverride: String
    ): ApiResult<VideoItem> {
        val (key, _) = resolveApiKey(userOverride)
        if (key.isEmpty()) return missingKeyError()
        val videoId = ShinobiAnalytics.extractVideoId(urlOrId)
            ?: return ApiResult.Err("Invalid YouTube video URL or 11-character ID.")

        return try {
            val res = executeWithRetry {
                api.getVideos(ids = videoId, apiKey = key)
            }
            recordQuota(1)
            val dto = res.items.firstOrNull()
                ?: return ApiResult.Err("Video not found or unavailable publicly.")
            val video = mapVideoDto(dto)
            logHistory("VIDEO", video.title, "Views: ${ShinobiAnalytics.formatCompact(video.viewCount)}", 1)
            ApiResult.Ok(video)
        } catch (t: Throwable) {
            mapError(t)
        }
    }

    suspend fun fetchChannel(
        query: String,
        userOverride: String,
        includeRecentVideos: Boolean = true,
        logSearch: Boolean = true
    ): ApiResult<ChannelProfile> {
        val (key, _) = resolveApiKey(userOverride)
        if (key.isEmpty()) return missingKeyError()
        val raw = query.trim()
        if (raw.isEmpty()) return ApiResult.Err("Enter a channel name, @handle, username, or UC channel ID.")

        val cacheKey = "channel|$raw|$includeRecentVideos"
        dao.getCache(cacheKey)?.let { cached ->
            if (System.currentTimeMillis() - cached.cachedAt < cacheTtlMs) {
                runCatching {
                    val dto = channelAdapter.fromJson(cached.responseJson)
                    if (dto != null) {
                        val base = mapChannelDto(dto)
                        val recent = if (includeRecentVideos && base.uploadsPlaylistId.isNotBlank()) {
                            fetchRecentFromUploads(base.uploadsPlaylistId, key, 10)
                        } else emptyList()
                        return ApiResult.Ok(base.copy(recentVideos = recent), fromCache = true)
                    }
                }
            }
        }

        return try {
            var dto: YtChannelDto? = null
            when {
                raw.startsWith("UC") && raw.length >= 20 -> {
                    dto = executeWithRetry { api.getChannels(id = raw, apiKey = key) }.items.firstOrNull()
                    recordQuota(1)
                }
                raw.startsWith("@") -> {
                    dto = executeWithRetry { api.getChannels(forHandle = raw, apiKey = key) }.items.firstOrNull()
                    recordQuota(1)
                }
                raw.contains("youtube.com/") -> {
                    val handleMatch = Regex("youtube\\.com/@([a-zA-Z0-9._-]+)").find(raw)?.groupValues?.getOrNull(1)
                    val idMatch = Regex("youtube\\.com/channel/(UC[a-zA-Z0-9_-]+)").find(raw)?.groupValues?.getOrNull(1)
                    if (idMatch != null) {
                        dto = executeWithRetry { api.getChannels(id = idMatch, apiKey = key) }.items.firstOrNull()
                        recordQuota(1)
                    } else if (handleMatch != null) {
                        dto = executeWithRetry { api.getChannels(forHandle = "@$handleMatch", apiKey = key) }.items.firstOrNull()
                        recordQuota(1)
                    }
                }
            }

            if (dto == null && !raw.contains(" ")) {
                dto = executeWithRetry { api.getChannels(forHandle = "@$raw", apiKey = key) }.items.firstOrNull()
                recordQuota(1)
                if (dto == null) {
                    dto = executeWithRetry { api.getChannels(forUsername = raw, apiKey = key) }.items.firstOrNull()
                    recordQuota(1)
                }
            }

            if (dto == null) {
                val searchRes = executeWithRetry {
                    api.search(query = raw, type = "channel", maxResults = 1, apiKey = key)
                }
                recordQuota(100)
                val foundId = searchRes.items.firstOrNull()?.id?.channelId
                    ?: return ApiResult.Err("No YouTube channel matched \"$raw\".")
                dto = executeWithRetry { api.getChannels(id = foundId, apiKey = key) }.items.firstOrNull()
                recordQuota(1)
            }

            val finalDto = dto ?: return ApiResult.Err("Channel details unavailable.")
            dao.putCache(ApiCacheEntity(cacheKey, channelAdapter.toJson(finalDto)))
            val base = mapChannelDto(finalDto)
            val recent = if (includeRecentVideos && base.uploadsPlaylistId.isNotBlank()) {
                fetchRecentFromUploads(base.uploadsPlaylistId, key, 10)
            } else emptyList()
            val profile = base.copy(recentVideos = recent)
            if (logSearch) {
                logHistory(
                    "CHANNEL",
                    profile.title,
                    "Subs: ${ShinobiAnalytics.formatCompact(profile.subscriberCount)} • Videos: ${profile.videoCount}",
                    recent.size
                )
            }
            ApiResult.Ok(profile, fromCache = false)
        } catch (t: Throwable) {
            mapError(t)
        }
    }

    suspend fun exploreKeywords(
        query: String,
        regionCode: String,
        userOverride: String
    ): ApiResult<KeywordInsight> {
        val searchRes = searchVideos(
            query = query,
            filters = SearchFilters(regionCode = regionCode, relevanceLanguage = "", maxResults = 20, order = "relevance"),
            userOverride = userOverride
        )
        return when (searchRes) {
            is ApiResult.Ok -> {
                val insight = ShinobiAnalytics.buildKeywordInsight(query, searchRes.data)
                logHistory("KEYWORD", query, "Opportunity: ${insight.opportunityScore}/100 • Comp: ${insight.competitionLevel}", searchRes.data.size)
                ApiResult.Ok(insight, fromCache = searchRes.fromCache)
            }
            is ApiResult.Err -> searchRes
        }
    }

    private suspend fun fetchRecentFromUploads(playlistId: String, key: String, max: Int): List<VideoItem> {
        return runCatching {
            val pl = executeWithRetry { api.getPlaylistItems(playlistId = playlistId, maxResults = max, apiKey = key) }
            recordQuota(1)
            val ids = pl.items.mapNotNull { it.contentDetails?.videoId }.distinct()
            if (ids.isEmpty()) return emptyList()
            val vids = executeWithRetry { api.getVideos(ids = ids.joinToString(","), apiKey = key) }.items
            recordQuota(1)
            vids.map { mapVideoDto(it) }
        }.getOrDefault(emptyList())
    }

    private suspend fun readCachedVideos(key: String): List<VideoItem>? {
        val entry = dao.getCache(key) ?: return null
        if (System.currentTimeMillis() - entry.cachedAt > cacheTtlMs) return null
        return runCatching {
            videoListAdapter.fromJson(entry.responseJson)?.map { mapVideoDto(it) }
        }.getOrNull()
    }

    private suspend fun writeCachedVideos(key: String, dtos: List<YtVideoDto>) {
        runCatching {
            dao.putCache(ApiCacheEntity(key, videoListAdapter.toJson(dtos)))
        }
    }

    private suspend fun recordQuota(units: Int) {
        val key = todayKey()
        val existing = dao.getQuotaOnce(key)
        dao.upsertQuota(
            QuotaUsageEntity(
                dayKey = key,
                unitsUsed = (existing?.unitsUsed ?: 0) + units,
                requestCount = (existing?.requestCount ?: 0) + 1,
                lastUpdated = System.currentTimeMillis()
            )
        )
    }

    private fun todayKey(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun mapVideoDto(dto: YtVideoDto, niche: String = ""): VideoItem {
        val sn = dto.snippet
        val thumbs = sn?.thumbnails
        val best = thumbs?.maxres ?: thumbs?.standard ?: thumbs?.high ?: thumbs?.medium ?: thumbs?.default
        val mid = thumbs?.high ?: thumbs?.medium ?: thumbs?.default ?: best
        val durIso = dto.contentDetails?.duration.orEmpty()
        return VideoItem(
            id = dto.id.orEmpty(),
            title = sn?.title.orEmpty().ifBlank { "Untitled Video" },
            channelId = sn?.channelId.orEmpty(),
            channelTitle = sn?.channelTitle.orEmpty(),
            description = sn?.description.orEmpty(),
            publishedAt = sn?.publishedAt.orEmpty(),
            thumbnailUrl = mid?.url.orEmpty(),
            thumbnailHighUrl = best?.url.orEmpty(),
            thumbnailWidth = best?.width ?: mid?.width ?: 0,
            thumbnailHeight = best?.height ?: mid?.height ?: 0,
            viewCount = dto.statistics?.viewCount?.toLongOrNull() ?: 0L,
            likeCount = dto.statistics?.likeCount?.toLongOrNull(),
            commentCount = dto.statistics?.commentCount?.toLongOrNull(),
            durationIso = durIso,
            durationSeconds = ShinobiAnalytics.parseIsoDurationSeconds(durIso),
            tags = sn?.tags.orEmpty(),
            categoryId = sn?.categoryId.orEmpty(),
            nicheLabel = niche
        )
    }

    private fun mapChannelDto(dto: YtChannelDto): ChannelProfile {
        val sn = dto.snippet
        val thumbs = sn?.thumbnails
        val avatar = thumbs?.high?.url ?: thumbs?.medium?.url ?: thumbs?.default?.url.orEmpty()
        val rawKeywords = dto.brandingSettings?.channel?.keywords.orEmpty()
        val parsedKeywords = Regex("\"([^\"]+)\"|(\\S+)")
            .findAll(rawKeywords)
            .map { it.groupValues[1].ifBlank { it.groupValues[2] }.trim() }
            .filter { it.length >= 2 }
            .distinct()
            .take(15)
            .toList()

        return ChannelProfile(
            id = dto.id.orEmpty(),
            title = sn?.title.orEmpty().ifBlank { "Unknown Channel" },
            handle = sn?.customUrl.orEmpty().ifBlank { "@${sn?.title?.replace(" ", "").orEmpty()}" },
            description = sn?.description.orEmpty(),
            customUrl = sn?.customUrl.orEmpty(),
            publishedAt = sn?.publishedAt.orEmpty(),
            country = sn?.country ?: dto.brandingSettings?.channel?.country.orEmpty(),
            avatarUrl = avatar,
            subscriberCount = dto.statistics?.subscriberCount?.toLongOrNull() ?: 0L,
            hiddenSubscriberCount = dto.statistics?.hiddenSubscriberCount ?: false,
            viewCount = dto.statistics?.viewCount?.toLongOrNull() ?: 0L,
            videoCount = dto.statistics?.videoCount?.toLongOrNull() ?: 0L,
            uploadsPlaylistId = dto.contentDetails?.relatedPlaylists?.uploads.orEmpty(),
            keywords = parsedKeywords
        )
    }

    private suspend fun <T> executeWithRetry(maxAttempts: Int = 3, block: suspend () -> T): T {
        var attempt = 0
        var lastError: Throwable? = null
        while (attempt < maxAttempts) {
            try {
                return block()
            } catch (e: HttpException) {
                if (e.code() == 429 || e.code() in 500..599) {
                    lastError = e
                    delay(450L * (attempt + 1))
                    attempt++
                } else {
                    throw e
                }
            } catch (e: IOException) {
                lastError = e
                delay(450L * (attempt + 1))
                attempt++
            }
        }
        throw lastError ?: IOException("Request failed after $maxAttempts attempts")
    }

    private fun missingKeyError() = ApiResult.Err(
        "YouTube Data API v3 key is not set yet. Configure YOUTUBE_API_KEY in AI Studio Secrets or enter your existing key in Settings.",
        isApiKeyIssue = true
    )

    private fun mapError(t: Throwable): ApiResult.Err {
        return when (t) {
            is HttpException -> {
                val rawErr = runCatching { t.response()?.errorBody()?.string() }.getOrNull()
                val parsedMsg = rawErr?.let { runCatching { errorAdapter.fromJson(it)?.error?.message }.getOrNull() }
                val cleanMsg = parsedMsg ?: "HTTP ${t.code()} error from YouTube Data API v3"
                val keyIssue = t.code() == 400 || t.code() == 403 || cleanMsg.contains("API key", ignoreCase = true)
                ApiResult.Err(cleanMsg, isApiKeyIssue = keyIssue)
            }
            is IOException -> ApiResult.Err("Network error: check your internet connection and retry.")
            else -> ApiResult.Err(t.message ?: "Unexpected error while querying YouTube Data API v3.")
        }
    }
}
