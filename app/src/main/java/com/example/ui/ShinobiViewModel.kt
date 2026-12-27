package com.example.ui

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.FavoriteEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.QuotaUsageEntity
import com.example.data.local.ReportLogEntity
import com.example.data.local.ShinobiDatabase
import com.example.data.prefs.PreferencesManager
import com.example.data.repository.ApiResult
import com.example.data.repository.YouTubeRepository
import com.example.model.ApiKeySource
import com.example.model.AppSettings
import com.example.model.BackgroundMode
import com.example.model.ChannelProfile
import com.example.model.ContentIdeaBundle
import com.example.model.ExportFormat
import com.example.model.KeywordInsight
import com.example.model.SearchFilters
import com.example.model.SeoAuditResult
import com.example.model.ShinobiScreen
import com.example.model.SoundCategory
import com.example.model.UiStatus
import com.example.model.VideoItem
import com.example.util.ReportExporter
import com.example.util.ReportPayload
import com.example.util.ShinobiAnalytics
import com.example.util.ShinobiSoundEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class ShinobiMainState(
    val hasEnteredApp: Boolean = false,
    val currentScreen: ShinobiScreen = ShinobiScreen.DASHBOARD,
    val screenHistoryStack: List<ShinobiScreen> = emptyList(),
    val apiKeySource: ApiKeySource = ApiKeySource.MISSING,
    val connectionStatusText: String = "Not tested yet",
    val connectionStatusOk: Boolean? = null,
    val isTestingConnection: Boolean = false,

    // Search
    val searchQuery: String = "",
    val searchFilters: SearchFilters = SearchFilters(),
    val searchResults: UiStatus<List<VideoItem>> = UiStatus.Idle,
    val searchNextPageToken: String? = null,
    val isLoadingMoreSearch: Boolean = false,
    val searchSortMode: String = "relevance", // relevance, views, newest

    // Trending
    val trendingRegion: String = "ID",
    val trendingCategory: String = "",
    val trendingResults: UiStatus<List<VideoItem>> = UiStatus.Idle,

    // Channel Research
    val channelQuery: String = "",
    val channelResult: UiStatus<ChannelProfile> = UiStatus.Idle,

    // Competitor Analysis (up to 5 channels)
    val competitorQuery: String = "",
    val competitorChannels: List<ChannelProfile> = emptyList(),
    val competitorLoading: Boolean = false,
    val competitorError: String? = null,

    // Keyword Explorer
    val keywordQuery: String = "",
    val keywordResult: UiStatus<KeywordInsight> = UiStatus.Idle,

    // Video Analyzer
    val videoUrlOrId: String = "",
    val videoAnalysisResult: UiStatus<VideoItem> = UiStatus.Idle,

    // SEO Analyzer
    val seoTitleInput: String = "",
    val seoPrimaryKeyword: String = "",
    val seoSecondaryKeywords: String = "",
    val seoDescriptionInput: String = "",
    val seoTagsInput: String = "",
    val seoThumbWidth: Int = 0,
    val seoThumbHeight: Int = 0,
    val seoVideoId: String? = null,
    val seoAuditResult: SeoAuditResult? = null,

    // Content Ideas
    val ideasSeedInput: String = "",
    val contentIdeas: ContentIdeaBundle? = null,

    // Thumbnail Gallery Niche Filter
    val thumbnailNicheFilter: String = "All",

    // Report Builder
    val lastMessage: String? = null
)

class ShinobiViewModel(application: Application) : AndroidViewModel(application) {

    private val db = ShinobiDatabase.getInstance(application)
    private val repo = YouTubeRepository(db.shinobiDao())
    private val prefs = PreferencesManager(application)
    val soundEngine = ShinobiSoundEngine()

    val settings: StateFlow<AppSettings> = prefs.settingsFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    val favorites: StateFlow<List<FavoriteEntity>> = repo.observeFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val history: StateFlow<List<HistoryEntity>> = repo.observeHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<ReportLogEntity>> = repo.observeReports()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val todayQuota: StateFlow<QuotaUsageEntity?> = repo.observeTodayQuota()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val cacheCount: StateFlow<Int> = repo.observeCacheCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    private val _state = MutableStateFlow(ShinobiMainState())
    val state: StateFlow<ShinobiMainState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            settings.collect { cfg ->
                soundEngine.updateSettings(cfg.sound)
                val (_, source) = repo.resolveApiKey(cfg.userApiKeyOverride)
                _state.update {
                    it.copy(
                        apiKeySource = source,
                        trendingRegion = if (it.trendingResults is UiStatus.Idle) cfg.defaultRegion else it.trendingRegion
                    )
                }
            }
        }
    }

    fun playSound(category: SoundCategory) = soundEngine.play(category)

    fun enterApp() {
        soundEngine.play(SoundCategory.DASHBOARD)
        _state.update { it.copy(hasEnteredApp = true, currentScreen = ShinobiScreen.DASHBOARD) }
        val currentSettings = settings.value
        val (key, _) = repo.resolveApiKey(currentSettings.userApiKeyOverride)
        if (key.isNotEmpty() && _state.value.trendingResults is UiStatus.Idle) {
            loadTrending(silent = true)
        }
    }

    fun navigateTo(screen: ShinobiScreen, addToStack: Boolean = true) {
        val current = _state.value.currentScreen
        if (current == screen) return
        soundEngine.play(if (screen == ShinobiScreen.DASHBOARD) SoundCategory.DASHBOARD else SoundCategory.MENU)
        _state.update {
            val newStack = if (addToStack) (it.screenHistoryStack + current).takeLast(12) else it.screenHistoryStack
            it.copy(currentScreen = screen, screenHistoryStack = newStack)
        }
        if (screen == ShinobiScreen.TRENDING && _state.value.trendingResults is UiStatus.Idle) {
            val (key, _) = repo.resolveApiKey(settings.value.userApiKeyOverride)
            if (key.isNotEmpty()) loadTrending(silent = true)
        }
    }

    fun navigateBack(): Boolean {
        val stack = _state.value.screenHistoryStack
        return if (stack.isNotEmpty()) {
            soundEngine.play(SoundCategory.CLICK)
            _state.update {
                it.copy(currentScreen = stack.last(), screenHistoryStack = stack.dropLast(1))
            }
            true
        } else if (_state.value.currentScreen != ShinobiScreen.DASHBOARD) {
            soundEngine.play(SoundCategory.CLICK)
            _state.update { it.copy(currentScreen = ShinobiScreen.DASHBOARD) }
            true
        } else false
    }

    fun testApiConnection() {
        soundEngine.play(SoundCategory.SEARCH)
        _state.update { it.copy(isTestingConnection = true, connectionStatusText = "Testing API connection...") }
        viewModelScope.launch {
            val res = repo.testConnection(settings.value.userApiKeyOverride)
            when (res) {
                is ApiResult.Ok -> {
                    soundEngine.play(SoundCategory.SUCCESS)
                    _state.update {
                        it.copy(
                            isTestingConnection = false,
                            connectionStatusOk = true,
                            connectionStatusText = res.data
                        )
                    }
                }
                is ApiResult.Err -> {
                    soundEngine.play(SoundCategory.NOTIFICATION)
                    _state.update {
                        it.copy(
                            isTestingConnection = false,
                            connectionStatusOk = false,
                            connectionStatusText = res.message
                        )
                    }
                }
            }
        }
    }

    // --- YouTube Research ---
    fun updateSearchQuery(value: String) = _state.update { it.copy(searchQuery = value) }
    fun updateSearchFilters(filters: SearchFilters) = _state.update { it.copy(searchFilters = filters) }
    fun updateSearchSort(sortMode: String) {
        soundEngine.play(SoundCategory.CLICK)
        _state.update { it.copy(searchSortMode = sortMode) }
    }

    fun runSearch(customQuery: String? = null, bypassCache: Boolean = false) {
        val q = (customQuery ?: _state.value.searchQuery).trim()
        if (q.isEmpty()) return
        soundEngine.play(SoundCategory.SEARCH)
        _state.update { it.copy(searchQuery = q, searchResults = UiStatus.Loading, searchNextPageToken = null) }
        viewModelScope.launch {
            soundEngine.play(SoundCategory.LOADING)
            val res = repo.searchVideos(
                query = q,
                filters = _state.value.searchFilters,
                userOverride = settings.value.userApiKeyOverride,
                bypassCache = bypassCache
            )
            when (res) {
                is ApiResult.Ok -> {
                    soundEngine.play(SoundCategory.SUCCESS)
                    _state.update {
                        it.copy(
                            searchResults = UiStatus.Success(res.data, res.fromCache),
                            searchNextPageToken = res.nextPageToken
                        )
                    }
                }
                is ApiResult.Err -> {
                    soundEngine.play(SoundCategory.NOTIFICATION)
                    _state.update { it.copy(searchResults = UiStatus.Error(res.message, res.isApiKeyIssue)) }
                }
            }
        }
    }

    fun loadMoreSearch() {
        val token = _state.value.searchNextPageToken ?: return
        val currentList = (_state.value.searchResults as? UiStatus.Success)?.data ?: return
        if (currentList.size >= 50 || _state.value.isLoadingMoreSearch) return
        soundEngine.play(SoundCategory.LOADING)
        _state.update { it.copy(isLoadingMoreSearch = true) }
        viewModelScope.launch {
            val res = repo.searchVideos(
                query = _state.value.searchQuery,
                filters = _state.value.searchFilters,
                userOverride = settings.value.userApiKeyOverride,
                pageToken = token
            )
            when (res) {
                is ApiResult.Ok -> {
                    val combined = (currentList + res.data).distinctBy { it.id }.take(50)
                    _state.update {
                        it.copy(
                            searchResults = UiStatus.Success(combined, false),
                            searchNextPageToken = if (combined.size >= 50) null else res.nextPageToken,
                            isLoadingMoreSearch = false
                        )
                    }
                }
                is ApiResult.Err -> {
                    toast(res.message)
                    _state.update { it.copy(isLoadingMoreSearch = false) }
                }
            }
        }
    }

    // --- Trending ---
    fun updateTrendingFilter(region: String, categoryId: String) {
        _state.update { it.copy(trendingRegion = region, trendingCategory = categoryId) }
        loadTrending(bypassCache = false)
    }

    fun loadTrending(bypassCache: Boolean = false, silent: Boolean = false) {
        if (!silent) soundEngine.play(SoundCategory.SEARCH)
        _state.update { it.copy(trendingResults = UiStatus.Loading) }
        viewModelScope.launch {
            val res = repo.getTrending(
                regionCode = _state.value.trendingRegion,
                categoryId = _state.value.trendingCategory,
                userOverride = settings.value.userApiKeyOverride,
                bypassCache = bypassCache
            )
            when (res) {
                is ApiResult.Ok -> {
                    if (!silent) soundEngine.play(SoundCategory.SUCCESS)
                    _state.update { it.copy(trendingResults = UiStatus.Success(res.data, res.fromCache)) }
                }
                is ApiResult.Err -> {
                    if (!silent) soundEngine.play(SoundCategory.NOTIFICATION)
                    _state.update { it.copy(trendingResults = UiStatus.Error(res.message, res.isApiKeyIssue)) }
                }
            }
        }
    }

    // --- Channel Research ---
    fun updateChannelQuery(value: String) = _state.update { it.copy(channelQuery = value) }

    fun searchChannel(customQuery: String? = null) {
        val q = (customQuery ?: _state.value.channelQuery).trim()
        if (q.isEmpty()) return
        soundEngine.play(SoundCategory.SEARCH)
        _state.update { it.copy(channelQuery = q, channelResult = UiStatus.Loading) }
        viewModelScope.launch {
            val res = repo.fetchChannel(q, settings.value.userApiKeyOverride, includeRecentVideos = true)
            when (res) {
                is ApiResult.Ok -> {
                    soundEngine.play(SoundCategory.SUCCESS)
                    _state.update { it.copy(channelResult = UiStatus.Success(res.data, res.fromCache)) }
                }
                is ApiResult.Err -> {
                    soundEngine.play(SoundCategory.NOTIFICATION)
                    _state.update { it.copy(channelResult = UiStatus.Error(res.message, res.isApiKeyIssue)) }
                }
            }
        }
    }

    // --- Competitor Analysis ---
    fun updateCompetitorQuery(value: String) = _state.update { it.copy(competitorQuery = value, competitorError = null) }

    fun addCompetitorChannel(customQuery: String? = null) {
        val q = (customQuery ?: _state.value.competitorQuery).trim()
        if (q.isEmpty()) return
        if (_state.value.competitorChannels.size >= 5) {
            _state.update { it.copy(competitorError = "Maximum 5 competitor channels can be compared at once.") }
            return
        }
        soundEngine.play(SoundCategory.SEARCH)
        _state.update { it.copy(competitorLoading = true, competitorError = null) }
        viewModelScope.launch {
            val res = repo.fetchChannel(q, settings.value.userApiKeyOverride, includeRecentVideos = true, logSearch = false)
            when (res) {
                is ApiResult.Ok -> {
                    val already = _state.value.competitorChannels.any { it.id == res.data.id }
                    if (already) {
                        _state.update { it.copy(competitorLoading = false, competitorError = "${res.data.title} is already in the comparison.") }
                    } else {
                        soundEngine.play(SoundCategory.SUCCESS)
                        _state.update {
                            it.copy(
                                competitorChannels = it.competitorChannels + res.data,
                                competitorQuery = "",
                                competitorLoading = false
                            )
                        }
                    }
                }
                is ApiResult.Err -> {
                    soundEngine.play(SoundCategory.NOTIFICATION)
                    _state.update { it.copy(competitorLoading = false, competitorError = res.message) }
                }
            }
        }
    }

    fun removeCompetitor(channelId: String) {
        soundEngine.play(SoundCategory.CLICK)
        _state.update { it.copy(competitorChannels = it.competitorChannels.filterNot { c -> c.id == channelId }) }
    }

    // --- Keyword Explorer ---
    fun updateKeywordQuery(value: String) = _state.update { it.copy(keywordQuery = value) }

    fun exploreKeyword(customQuery: String? = null) {
        val q = (customQuery ?: _state.value.keywordQuery).trim()
        if (q.isEmpty()) return
        soundEngine.play(SoundCategory.SEARCH)
        _state.update { it.copy(keywordQuery = q, keywordResult = UiStatus.Loading) }
        viewModelScope.launch {
            val res = repo.exploreKeywords(q, settings.value.defaultRegion, settings.value.userApiKeyOverride)
            when (res) {
                is ApiResult.Ok -> {
                    soundEngine.play(SoundCategory.SUCCESS)
                    _state.update { it.copy(keywordResult = UiStatus.Success(res.data, res.fromCache)) }
                }
                is ApiResult.Err -> {
                    soundEngine.play(SoundCategory.NOTIFICATION)
                    _state.update { it.copy(keywordResult = UiStatus.Error(res.message, res.isApiKeyIssue)) }
                }
            }
        }
    }

    // --- Video Analyzer ---
    fun updateVideoInput(value: String) = _state.update { it.copy(videoUrlOrId = value) }

    fun analyzeVideoByInput(customInput: String? = null) {
        val input = (customInput ?: _state.value.videoUrlOrId).trim()
        if (input.isEmpty()) return
        soundEngine.play(SoundCategory.SEARCH)
        _state.update { it.copy(videoUrlOrId = input, videoAnalysisResult = UiStatus.Loading) }
        viewModelScope.launch {
            val res = repo.fetchVideoByInput(input, settings.value.userApiKeyOverride)
            when (res) {
                is ApiResult.Ok -> {
                    soundEngine.play(SoundCategory.SUCCESS)
                    _state.update { it.copy(videoAnalysisResult = UiStatus.Success(res.data)) }
                }
                is ApiResult.Err -> {
                    soundEngine.play(SoundCategory.NOTIFICATION)
                    _state.update { it.copy(videoAnalysisResult = UiStatus.Error(res.message, res.isApiKeyIssue)) }
                }
            }
        }
    }

    fun inspectVideoAndNavigate(video: VideoItem) {
        soundEngine.play(SoundCategory.MENU)
        _state.update {
            it.copy(
                videoUrlOrId = video.id,
                videoAnalysisResult = UiStatus.Success(video)
            )
        }
        navigateTo(ShinobiScreen.VIDEO_ANALYZER)
    }

    // --- SEO Analyzer ---
    fun loadVideoIntoSeo(video: VideoItem) {
        val primaryGuess = video.tags.firstOrNull() ?: video.title.split(" ").take(3).joinToString(" ")
        val secondaryGuess = video.tags.drop(1).take(6).joinToString(", ")
        _state.update {
            it.copy(
                seoTitleInput = video.title,
                seoPrimaryKeyword = primaryGuess,
                seoSecondaryKeywords = secondaryGuess,
                seoDescriptionInput = video.description,
                seoTagsInput = video.tags.joinToString(", "),
                seoThumbWidth = video.thumbnailWidth,
                seoThumbHeight = video.thumbnailHeight,
                seoVideoId = video.id
            )
        }
        runSeoAudit()
        navigateTo(ShinobiScreen.SEO_ANALYZER)
    }

    fun updateSeoFields(
        title: String? = null,
        primary: String? = null,
        secondary: String? = null,
        description: String? = null,
        tags: String? = null
    ) {
        _state.update {
            it.copy(
                seoTitleInput = title ?: it.seoTitleInput,
                seoPrimaryKeyword = primary ?: it.seoPrimaryKeyword,
                seoSecondaryKeywords = secondary ?: it.seoSecondaryKeywords,
                seoDescriptionInput = description ?: it.seoDescriptionInput,
                seoTagsInput = tags ?: it.seoTagsInput
            )
        }
    }

    fun runSeoAudit() {
        soundEngine.play(SoundCategory.SUCCESS)
        val st = _state.value
        val audit = ShinobiAnalytics.calculateSeoAudit(
            title = st.seoTitleInput,
            primaryKeyword = st.seoPrimaryKeyword,
            secondaryKeywords = st.seoSecondaryKeywords.split(",").map { it.trim() }.filter { it.isNotBlank() },
            description = st.seoDescriptionInput,
            tags = st.seoTagsInput.split(",").map { it.trim() }.filter { it.isNotBlank() },
            thumbnailWidth = st.seoThumbWidth,
            thumbnailHeight = st.seoThumbHeight,
            videoId = st.seoVideoId
        )
        _state.update { it.copy(seoAuditResult = audit) }
        viewModelScope.launch {
            repo.logHistory("SEO", audit.targetTitle.take(60), "Score: ${audit.totalScore}/100 (${audit.grade})", 1)
        }
    }

    // --- Content Ideas ---
    fun updateIdeasSeed(value: String) = _state.update { it.copy(ideasSeedInput = value) }

    fun generateContentIdeas(customSeed: String? = null) {
        soundEngine.play(SoundCategory.SUCCESS)
        val seed = (customSeed ?: _state.value.ideasSeedInput).trim()
            .ifEmpty { _state.value.keywordQuery.ifEmpty { _state.value.searchQuery } }
        val poolVideos = ((_state.value.searchResults as? UiStatus.Success)?.data.orEmpty() +
            (_state.value.keywordResult as? UiStatus.Success)?.data?.sampleVideos.orEmpty()).distinctBy { it.id }
        val channel = (_state.value.channelResult as? UiStatus.Success)?.data
        val bundle = ShinobiAnalytics.buildContentIdeas(seed, poolVideos, channel)
        _state.update { it.copy(ideasSeedInput = bundle.seedKeyword, contentIdeas = bundle) }
    }

    fun setThumbnailNicheFilter(niche: String) {
        soundEngine.play(SoundCategory.CLICK)
        _state.update { it.copy(thumbnailNicheFilter = niche) }
    }

    // --- Favorites ---
    fun toggleVideoFavorite(video: VideoItem) {
        soundEngine.play(SoundCategory.CLICK)
        viewModelScope.launch {
            val saved = repo.toggleFavorite(
                FavoriteEntity(
                    id = "video:${video.id}",
                    type = "VIDEO",
                    title = video.title,
                    subtitle = video.channelTitle,
                    thumbnailUrl = video.thumbnailUrl,
                    metricText = "${ShinobiAnalytics.formatCompact(video.viewCount)} views",
                    url = video.watchUrl
                )
            )
            toast(if (saved) "Saved video to Favorites" else "Removed from Favorites")
        }
    }

    fun toggleChannelFavorite(channel: ChannelProfile) {
        soundEngine.play(SoundCategory.CLICK)
        viewModelScope.launch {
            val saved = repo.toggleFavorite(
                FavoriteEntity(
                    id = "channel:${channel.id}",
                    type = "CHANNEL",
                    title = channel.title,
                    subtitle = channel.handle,
                    thumbnailUrl = channel.avatarUrl,
                    metricText = "${ShinobiAnalytics.formatCompact(channel.subscriberCount)} subs",
                    url = channel.channelUrl
                )
            )
            toast(if (saved) "Saved channel to Favorites" else "Removed from Favorites")
        }
    }

    fun saveKeywordFavorite(keyword: String, summary: String = "Saved Keyword") {
        soundEngine.play(SoundCategory.CLICK)
        viewModelScope.launch {
            val saved = repo.toggleFavorite(
                FavoriteEntity(
                    id = "keyword:${keyword.lowercase()}",
                    type = "KEYWORD",
                    title = keyword,
                    subtitle = summary,
                    metricText = "Keyword"
                )
            )
            toast(if (saved) "Saved keyword \"$keyword\"" else "Removed keyword")
        }
    }

    fun deleteFavorite(id: String) {
        soundEngine.play(SoundCategory.CLICK)
        viewModelScope.launch { repo.deleteFavorite(id) }
    }

    fun deleteHistoryItem(id: Long) {
        soundEngine.play(SoundCategory.CLICK)
        viewModelScope.launch { repo.deleteHistory(id) }
    }

    fun clearAllHistory() {
        soundEngine.play(SoundCategory.NOTIFICATION)
        viewModelScope.launch {
            repo.clearHistory()
            toast("Search history cleared.")
        }
    }

    fun clearAllFavorites() {
        soundEngine.play(SoundCategory.NOTIFICATION)
        viewModelScope.launch {
            repo.clearFavorites()
            toast("Favorites cleared.")
        }
    }

    fun clearCache() {
        soundEngine.play(SoundCategory.NOTIFICATION)
        viewModelScope.launch {
            repo.clearCache()
            toast("API cache cleared.")
        }
    }

    // --- Export / Reports ---
    fun exportVideosReport(title: String, keyword: String, videos: List<VideoItem>, format: ExportFormat) {
        if (videos.isEmpty()) {
            toast("Run a research query first so there is real data to export.")
            return
        }
        val payload = ReportPayload(
            title = title,
            keyword = keyword,
            summaryLines = listOf(
                "Total Videos: ${videos.size}",
                "Total Views: ${ShinobiAnalytics.formatNumber(videos.sumOf { it.viewCount })}",
                "Average Views: ${ShinobiAnalytics.formatNumber(videos.map { it.viewCount }.average().toLong())}",
                "Top Video: ${videos.maxByOrNull { it.viewCount }?.title.orEmpty().take(55)}"
            ),
            headers = listOf("Title", "Channel", "Views", "Likes", "Comments", "Published", "Duration", "URL"),
            rows = videos.map {
                listOf(
                    it.title,
                    it.channelTitle,
                    it.viewCount.toString(),
                    (it.likeCount ?: 0L).toString(),
                    (it.commentCount ?: 0L).toString(),
                    ShinobiAnalytics.formatPublishedDate(it.publishedAt),
                    ShinobiAnalytics.formatDuration(it.durationSeconds),
                    it.watchUrl
                )
            },
            recommendations = listOf(
                "Prioritize topics that exceed your niche average views.",
                "Audit the top 3 thumbnails for contrast, focal subject, and text clarity."
            )
        )
        runExport(payload, format)
    }

    fun exportChannelReport(channel: ChannelProfile, format: ExportFormat) {
        val payload = ReportPayload(
            title = "Channel_${channel.title}",
            keyword = channel.handle,
            summaryLines = listOf(
                "Subscribers: ${if (channel.hiddenSubscriberCount) "Hidden" else ShinobiAnalytics.formatNumber(channel.subscriberCount)}",
                "Total Views: ${ShinobiAnalytics.formatNumber(channel.viewCount)}",
                "Total Uploads: ${ShinobiAnalytics.formatNumber(channel.videoCount)}",
                "Recent Avg Views: ${ShinobiAnalytics.formatNumber(channel.averageViewsRecent)}",
                "Upload Cadence: ${ShinobiAnalytics.estimateUploadFrequency(channel.recentVideos)}"
            ),
            headers = listOf("Video Title", "Views", "Likes", "Published", "URL"),
            rows = channel.recentVideos.map {
                listOf(it.title, it.viewCount.toString(), (it.likeCount ?: 0L).toString(), ShinobiAnalytics.formatPublishedDate(it.publishedAt), it.watchUrl)
            },
            recommendations = listOf("Public stats only — YouTube Analytics private metrics require channel owner OAuth.")
        )
        runExport(payload, format)
    }

    fun exportFavoritesReport(format: ExportFormat) {
        val favs = favorites.value
        if (favs.isEmpty()) {
            toast("No favorites saved yet.")
            return
        }
        val payload = ReportPayload(
            title = "Saved_Favorites",
            keyword = "Local Database",
            summaryLines = listOf("Total Saved Items: ${favs.size}"),
            headers = listOf("Type", "Title", "Subtitle", "Metric", "URL"),
            rows = favs.map { listOf(it.type, it.title, it.subtitle, it.metricText, it.url) }
        )
        runExport(payload, format)
    }

    fun exportHistoryReport(format: ExportFormat) {
        val hist = history.value
        if (hist.isEmpty()) {
            toast("No history recorded yet.")
            return
        }
        val payload = ReportPayload(
            title = "Search_History",
            keyword = "Local Log",
            summaryLines = listOf("Total History Entries: ${hist.size}"),
            headers = listOf("Type", "Query", "Summary", "Results"),
            rows = hist.map { listOf(it.type, it.query, it.summary, it.resultCount.toString()) }
        )
        runExport(payload, format)
    }

    private fun runExport(payload: ReportPayload, format: ExportFormat) {
        soundEngine.play(SoundCategory.LOADING)
        viewModelScope.launch {
            runCatching {
                val file = withContext(Dispatchers.IO) {
                    ReportExporter.generateReportFile(getApplication(), payload, format)
                }
                repo.logReport(payload.title, format.name, file.name, payload.rows.size)
                soundEngine.play(SoundCategory.SUCCESS)
                ReportExporter.shareFile(getApplication(), file, format)
            }.onFailure {
                soundEngine.play(SoundCategory.NOTIFICATION)
                toast("Export failed: ${it.message}")
            }
        }
    }

    // --- Settings updates ---
    fun saveApiKeyOverride(key: String) {
        viewModelScope.launch {
            prefs.setApiKeyOverride(key)
            soundEngine.play(SoundCategory.SUCCESS)
            toast(if (key.isBlank()) "Local API key cleared (falling back to BuildConfig secret)." else "API key saved locally.")
        }
    }

    fun setBackgroundMode(mode: BackgroundMode) = viewModelScope.launch {
        soundEngine.play(SoundCategory.CLICK)
        prefs.setBackgroundMode(mode)
    }

    fun setBackgroundOpacity(opacity: Float) = viewModelScope.launch { prefs.setBackgroundOpacity(opacity) }
    fun setBlurEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setBlurEnabled(enabled) }
    fun setLowAnimationMode(enabled: Boolean) = viewModelScope.launch { prefs.setLowAnimationMode(enabled) }
    fun setDefaultRegion(region: String) = viewModelScope.launch { prefs.setDefaultRegion(region) }
    fun setDefaultExportFormat(format: ExportFormat) = viewModelScope.launch { prefs.setDefaultExportFormat(format) }
    fun setSoundEnabled(enabled: Boolean) = viewModelScope.launch { prefs.setSoundEnabled(enabled) }
    fun setSilentMode(silent: Boolean) = viewModelScope.launch { prefs.setSilentMode(silent) }
    fun setSoundVolume(vol: Float) = viewModelScope.launch { prefs.setSoundVolume(vol) }
    fun toggleSoundCategory(category: SoundCategory, enabled: Boolean) = viewModelScope.launch {
        prefs.toggleSoundCategory(category, enabled)
    }

    fun getAllAvailableVideos(): List<VideoItem> {
        val fromSearch = (_state.value.searchResults as? UiStatus.Success)?.data.orEmpty()
        val fromTrend = (_state.value.trendingResults as? UiStatus.Success)?.data.orEmpty()
        val fromChannel = (_state.value.channelResult as? UiStatus.Success)?.data?.recentVideos.orEmpty()
        val fromKw = (_state.value.keywordResult as? UiStatus.Success)?.data?.sampleVideos.orEmpty()
        return (fromSearch + fromTrend + fromChannel + fromKw).distinctBy { it.id }
    }

    private fun toast(msg: String) {
        Toast.makeText(getApplication(), msg, Toast.LENGTH_SHORT).show()
    }
}
