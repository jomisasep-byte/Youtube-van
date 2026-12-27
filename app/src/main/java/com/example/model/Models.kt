package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.CompareArrows
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.ImageSearch
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.ManageSearch
import androidx.compose.material.icons.outlined.PersonSearch
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.ManageSearch
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.ui.graphics.vector.ImageVector

enum class ShinobiScreen(
    val route: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val accentRole: AccentRole
) {
    DASHBOARD("dashboard", "Dashboard", "Home", "Shinobi Intelligence Overview", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, AccentRole.ORANGE),
    YOUTUBE_RESEARCH("youtube_research", "YouTube Research", "Research", "Keyword & Video Discovery", Icons.Rounded.ManageSearch, Icons.Outlined.ManageSearch, AccentRole.ORANGE),
    CHANNEL_RESEARCH("channel_research", "Channel Research", "Channel", "Deep Channel Intelligence", Icons.Rounded.PersonSearch, Icons.Outlined.PersonSearch, AccentRole.BLUE),
    TRENDING("trending", "Trending", "Trending", "Most Popular Radar", Icons.AutoMirrored.Rounded.TrendingUp, Icons.AutoMirrored.Outlined.TrendingUp, AccentRole.RED),
    COMPETITOR_ANALYSIS("competitor_analysis", "Competitor Analysis", "Compete", "Compare up to 5 Channels", Icons.Rounded.CompareArrows, Icons.Outlined.CompareArrows, AccentRole.BLUE),
    KEYWORD_EXPLORER("keyword_explorer", "Keyword Explorer", "Keywords", "Related & Long-Tail Matrix", Icons.Rounded.Key, Icons.Outlined.Key, AccentRole.ORANGE),
    VIDEO_ANALYZER("video_analyzer", "Video Analyzer", "Video", "URL / ID Performance Audit", Icons.Rounded.Analytics, Icons.Outlined.Analytics, AccentRole.RED),
    SEO_ANALYZER("seo_analyzer", "SEO Analyzer", "SEO", "Transparent 0-100 Rubric", Icons.Rounded.Speed, Icons.Outlined.Speed, AccentRole.PURPLE),
    THUMBNAIL_RESEARCH("thumbnail_research", "Thumbnail Research", "Thumbs", "Visual Reference Gallery", Icons.Rounded.ImageSearch, Icons.Outlined.ImageSearch, AccentRole.PURPLE),
    CONTENT_IDEAS("content_ideas", "Content Ideas", "Ideas", "Data-Driven Topic Engine", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, AccentRole.ORANGE),
    FAVORITES("favorites", "Favorites", "Saved", "Saved Videos, Channels & Keys", Icons.Rounded.Bookmark, Icons.Outlined.BookmarkBorder, AccentRole.RED),
    SEARCH_HISTORY("search_history", "Search History", "History", "Past Research Sessions", Icons.Rounded.History, Icons.Outlined.History, AccentRole.BLUE),
    REPORTS("reports", "Reports & Export", "Reports", "PDF, CSV & JSON Export", Icons.Rounded.Description, Icons.Outlined.Description, AccentRole.PURPLE),
    SETTINGS("settings", "Settings", "Settings", "API, Theme, Sound & Cache", Icons.Rounded.Settings, Icons.Outlined.Settings, AccentRole.BLUE)
}

enum class AccentRole { ORANGE, BLUE, RED, PURPLE }

enum class BackgroundMode(val label: String) {
    DUO("Naruto & Sasuke"),
    KURAMA("Orange Chakra"),
    THUNDER("Blue Lightning"),
    DARK_NINJA("Dark Ninja")
}

enum class ExportFormat(val label: String, val extension: String, val mimeType: String) {
    PDF("PDF Report", "pdf", "application/pdf"),
    CSV("CSV Spreadsheet", "csv", "text/csv"),
    JSON("JSON Data", "json", "application/json")
}

enum class SoundCategory(val label: String) {
    CLICK("Button Click"),
    MENU("Menu Open"),
    SEARCH("Search Trigger"),
    LOADING("Analysis Loading"),
    SUCCESS("Result Found"),
    NOTIFICATION("Notification"),
    DASHBOARD("Dashboard Open")
}

data class VideoItem(
    val id: String,
    val title: String,
    val channelId: String,
    val channelTitle: String,
    val description: String,
    val publishedAt: String,
    val thumbnailUrl: String,
    val thumbnailHighUrl: String,
    val thumbnailWidth: Int,
    val thumbnailHeight: Int,
    val viewCount: Long,
    val likeCount: Long?,
    val commentCount: Long?,
    val durationIso: String,
    val durationSeconds: Long,
    val tags: List<String>,
    val categoryId: String,
    val nicheLabel: String = ""
) {
    val watchUrl: String get() = "https://www.youtube.com/watch?v=$id"
    val engagementRate: Double
        get() = if (viewCount > 0) {
            (((likeCount ?: 0L) + (commentCount ?: 0L)).toDouble() / viewCount.toDouble()) * 100.0
        } else 0.0
}

data class ChannelProfile(
    val id: String,
    val title: String,
    val handle: String,
    val description: String,
    val customUrl: String,
    val publishedAt: String,
    val country: String,
    val avatarUrl: String,
    val subscriberCount: Long,
    val hiddenSubscriberCount: Boolean,
    val viewCount: Long,
    val videoCount: Long,
    val uploadsPlaylistId: String,
    val recentVideos: List<VideoItem> = emptyList(),
    val keywords: List<String> = emptyList()
) {
    val channelUrl: String
        get() = if (customUrl.isNotBlank()) "https://www.youtube.com/${customUrl.trimStart('/')}"
        else "https://www.youtube.com/channel/$id"

    val averageViewsLifetime: Long
        get() = if (videoCount > 0) viewCount / videoCount else 0L

    val averageViewsRecent: Long
        get() = if (recentVideos.isNotEmpty()) recentVideos.map { it.viewCount }.average().toLong() else averageViewsLifetime

    val topRecentVideos: List<VideoItem>
        get() = recentVideos.sortedByDescending { it.viewCount }.take(5)
}

data class KeywordInsight(
    val query: String,
    val sampleSize: Int,
    val avgViews: Long,
    val medianViews: Long,
    val avgEngagementPct: Double,
    val competitionLevel: String,
    val opportunityScore: Int,
    val relevanceScore: Int,
    val relatedKeywords: List<String>,
    val variations: List<String>,
    val longTailKeywords: List<String>,
    val questions: List<String>,
    val titleIdeas: List<String>,
    val nicheClusters: Map<String, List<String>>,
    val sampleVideos: List<VideoItem>
)

data class SeoCriterion(
    val label: String,
    val score: Int,
    val maxScore: Int,
    val status: String,
    val detail: String,
    val recommendation: String
)

data class SeoAuditResult(
    val targetTitle: String,
    val primaryKeyword: String,
    val totalScore: Int,
    val grade: String,
    val criteria: List<SeoCriterion>,
    val topFixes: List<String>,
    val videoId: String? = null
)

data class ContentIdeaBundle(
    val seedKeyword: String,
    val titleIdeas: List<String>,
    val videoConcepts: List<String>,
    val descriptionTemplate: String,
    val hashtags: List<String>,
    val seriesPlan: List<String>,
    val recommendedKeywords: List<String>
)

data class SearchFilters(
    val regionCode: String = "ID",
    val relevanceLanguage: String = "id",
    val categoryId: String = "",
    val videoType: String = "any",
    val duration: String = "any",
    val publishedAfterPreset: String = "any",
    val order: String = "relevance",
    val maxResults: Int = 25
)

data class SoundSettings(
    val enabled: Boolean = true,
    val silentMode: Boolean = false,
    val volume: Float = 0.65f,
    val enabledCategories: Set<SoundCategory> = SoundCategory.entries.toSet()
)

data class AppSettings(
    val userApiKeyOverride: String = "",
    val backgroundMode: BackgroundMode = BackgroundMode.DUO,
    val backgroundOpacity: Float = 0.14f,
    val blurEnabled: Boolean = true,
    val lowAnimationMode: Boolean = false,
    val defaultRegion: String = "ID",
    val defaultExportFormat: ExportFormat = ExportFormat.PDF,
    val sound: SoundSettings = SoundSettings()
)

enum class ApiKeySource { USER_OVERRIDE, BUILD_CONFIG, MISSING }

sealed class UiStatus<out T> {
    data object Idle : UiStatus<Nothing>()
    data object Loading : UiStatus<Nothing>()
    data class Success<T>(val data: T, val fromCache: Boolean = false) : UiStatus<T>()
    data class Error(val message: String, val isApiKeyIssue: Boolean = false) : UiStatus<Nothing>()
}
