package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.ManageSearch
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.QuotaUsageEntity
import com.example.model.ApiKeySource
import com.example.model.ShinobiScreen
import com.example.model.UiStatus
import com.example.model.VideoItem
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ShinobiAnalytics

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DashboardScreen(
    state: ShinobiMainState,
    favorites: List<FavoriteEntity>,
    history: List<HistoryEntity>,
    quota: QuotaUsageEntity?,
    onNavigate: (ShinobiScreen) -> Unit,
    onQuickSearch: (String) -> Unit,
    onAnalyzeVideo: (VideoItem) -> Unit,
    onTestConnection: () -> Unit,
    onLoadTrending: () -> Unit
) {
    val totalSearches = history.count { it.type == "SEARCH" || it.type == "KEYWORD" }
    val totalChannels = history.count { it.type == "CHANNEL" }
    val totalVideosFound = history.sumOf { if (it.type == "SEARCH" || it.type == "VIDEO") it.resultCount else 0 }
    val savedKeywords = favorites.count { it.type == "KEYWORD" }

    val trendingVideos = (state.trendingResults as? UiStatus.Success)?.data.orEmpty()
    val searchVideos = (state.searchResults as? UiStatus.Success)?.data.orEmpty()
    val combinedVideos = (searchVideos + trendingVideos).distinctBy { it.id }
    val topKeywords = if (combinedVideos.isNotEmpty()) {
        ShinobiAnalytics.extractKeywordsFromVideos(combinedVideos, 8)
    } else {
        history.filter { it.type == "SEARCH" || it.type == "KEYWORD" }.map { it.query }.distinct().take(6)
    }
    val quotaUnits = quota?.unitsUsed ?: 0
    val quotaPct = (quotaUnits / 10_000f).coerceIn(0f, 1f)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // API Connection & Quota Status Card
        item {
            val isConfigured = state.apiKeySource != ApiKeySource.MISSING
            val statusColor = when {
                state.connectionStatusOk == true -> JadeSuccess
                state.connectionStatusOk == false -> SharinganRed
                isConfigured -> ChidoriCyan
                else -> ChakraAmber
            }
            NeonGlassCard(accent = statusColor) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(
                            imageVector = if (isConfigured && state.connectionStatusOk != false) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
                            contentDescription = "API Status",
                            tint = statusColor,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = when (state.apiKeySource) {
                                    ApiKeySource.BUILD_CONFIG -> "YOUTUBE API V3 • SECRET ACTIVE"
                                    ApiKeySource.USER_OVERRIDE -> "YOUTUBE API V3 • LOCAL KEY ACTIVE"
                                    ApiKeySource.MISSING -> "API KEY NOT CONFIGURED"
                                },
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                                color = statusColor
                            )
                            Text(
                                text = if (isConfigured) state.connectionStatusText
                                else "Set YOUTUBE_API_KEY in Secrets or Settings.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = if (isConfigured) onTestConnection else ({ onNavigate(ShinobiScreen.SETTINGS) }),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("dashboard_api_button")
                    ) {
                        Text(
                            if (state.isTestingConnection) "..." else if (isConfigured) "Test" else "Setup",
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Est. Quota Today: $quotaUnits / 10,000 units",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "${quota?.requestCount ?: 0} calls",
                        style = MaterialTheme.typography.labelSmall,
                        color = ChakraAmber
                    )
                }
                Spacer(modifier = Modifier.height(5.dp))
                LinearProgressIndicator(
                    progress = { quotaPct },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = if (quotaPct > 0.8f) SharinganRed else ChakraOrange,
                    trackColor = ObsidianElevated
                )
            }
        }

        // Core Telemetry Metrics (2x2 Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DashboardStatTile("Searches", totalSearches.toString(), Icons.Rounded.ManageSearch, ChakraOrange, Modifier.weight(1f)) {
                        onNavigate(ShinobiScreen.SEARCH_HISTORY)
                    }
                    DashboardStatTile("Channels", totalChannels.toString(), Icons.Rounded.PersonSearch, ChidoriBlue, Modifier.weight(1f)) {
                        onNavigate(ShinobiScreen.CHANNEL_RESEARCH)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DashboardStatTile("Videos Found", ShinobiAnalytics.formatCompact(totalVideosFound.toLong()), Icons.Rounded.Analytics, SharinganRed, Modifier.weight(1f)) {
                        onNavigate(ShinobiScreen.YOUTUBE_RESEARCH)
                    }
                    DashboardStatTile("Saved Keywords", savedKeywords.toString(), Icons.Rounded.Key, RinneganViolet, Modifier.weight(1f)) {
                        onNavigate(ShinobiScreen.FAVORITES)
                    }
                }
            }
        }

        // Quick Action Modules Grid
        item {
            SectionHeader("Command Modules", "All 14 Shinobi tools ready", ChidoriBlue)
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                QuickModulePill("Research", Icons.Rounded.ManageSearch, ChakraOrange) { onNavigate(ShinobiScreen.YOUTUBE_RESEARCH) }
                QuickModulePill("Channel", Icons.Rounded.PersonSearch, ChidoriBlue) { onNavigate(ShinobiScreen.CHANNEL_RESEARCH) }
                QuickModulePill("Trending", Icons.AutoMirrored.Rounded.TrendingUp, SharinganRed) { onNavigate(ShinobiScreen.TRENDING) }
                QuickModulePill("Compete", Icons.Rounded.CompareArrows, ChidoriCyan) { onNavigate(ShinobiScreen.COMPETITOR_ANALYSIS) }
                QuickModulePill("Keywords", Icons.Rounded.Key, ChakraAmber) { onNavigate(ShinobiScreen.KEYWORD_EXPLORER) }
                QuickModulePill("Video", Icons.Rounded.Analytics, SharinganRed) { onNavigate(ShinobiScreen.VIDEO_ANALYZER) }
                QuickModulePill("SEO", Icons.Rounded.Speed, RinneganViolet) { onNavigate(ShinobiScreen.SEO_ANALYZER) }
                QuickModulePill("Thumbs", Icons.Rounded.ImageSearch, RinneganViolet) { onNavigate(ShinobiScreen.THUMBNAIL_RESEARCH) }
                QuickModulePill("Ideas", Icons.Rounded.AutoAwesome, ChakraOrange) { onNavigate(ShinobiScreen.CONTENT_IDEAS) }
                QuickModulePill("Favorites", Icons.Rounded.Bookmark, SharinganRed) { onNavigate(ShinobiScreen.FAVORITES) }
                QuickModulePill("History", Icons.Rounded.History, ChidoriBlue) { onNavigate(ShinobiScreen.SEARCH_HISTORY) }
                QuickModulePill("Reports", Icons.Rounded.Description, RinneganViolet) { onNavigate(ShinobiScreen.REPORTS) }
                QuickModulePill("Settings", Icons.Rounded.Settings, ChidoriCyan) { onNavigate(ShinobiScreen.SETTINGS) }
            }
        }

        // SHINOBI INTELLIGENCE Section
        item {
            SectionHeader(
                title = "Shinobi Intelligence",
                subtitle = "Live insights computed from fetched API data",
                accent = SharinganRed,
                trailing = {
                    OutlinedButton(
                        onClick = onLoadTrending,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        border = BorderStroke(1.dp, ChakraOrange.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh", tint = ChakraOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Sync", style = MaterialTheme.typography.labelSmall, color = ChakraOrange)
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))

            NeonGlassCard(accent = ChakraOrange) {
                Text("TOP EXTRACTED KEYWORDS", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                Spacer(modifier = Modifier.height(8.dp))
                if (topKeywords.isEmpty()) {
                    Text(
                        "No live keyword data yet. Run YouTube Research or sync Trending to compute real keyword signals.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                } else {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        topKeywords.forEach { kw ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = ChakraOrange.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, ChakraOrange.copy(alpha = 0.5f)),
                                modifier = Modifier.clickable { onQuickSearch(kw) }
                            ) {
                                Text(
                                    text = "#$kw",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Best Performing Videos from Live Data
        item {
            if (combinedVideos.isNotEmpty()) {
                val topVids = combinedVideos.sortedByDescending { it.viewCount }.take(4)
                NeonGlassCard(accent = ChidoriBlue) {
                    Text("BEST PERFORMING VIDEOS (FETCHED)", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChidoriCyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    topVids.forEachIndexed { idx, vid ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onAnalyzeVideo(vid) }
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(if (idx == 0) ChakraOrange else ChidoriBlue.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${idx + 1}", style = MaterialTheme.typography.labelSmall, color = if (idx == 0) ObsidianVoid else TextPrimary)
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(vid.title, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(vid.channelTitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "${ShinobiAnalytics.formatCompact(vid.viewCount)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChakraAmber
                            )
                        }
                    }
                }
            } else {
                NeonGlassCard(accent = RinneganViolet) {
                    Text("CONTENT OPPORTUNITIES & NICHES", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = RinneganViolet)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Explore these starting queries using live YouTube Data API v3 data:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Tutorial Android", "AI Technology", "Naruto AMV", "Islamic Motivation", "Gaming", "Education").forEach { seed ->
                            Button(
                                onClick = { onQuickSearch(seed) },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = RinneganViolet.copy(alpha = 0.25f), contentColor = TextPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text(seed, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }

        // Recent History
        if (history.isNotEmpty()) {
            item {
                SectionHeader("Recent Activity", "${history.size} logged entries", ChakraOrange)
            }
            items(history.take(5), key = { it.id }) { entry ->
                NeonGlassCard(
                    accent = if (entry.type == "CHANNEL") ChidoriBlue else ChakraOrange,
                    contentPadding = PaddingValues(12.dp),
                    onClick = {
                        when (entry.type) {
                            "CHANNEL" -> onNavigate(ShinobiScreen.CHANNEL_RESEARCH)
                            "KEYWORD" -> onNavigate(ShinobiScreen.KEYWORD_EXPLORER)
                            else -> onQuickSearch(entry.query)
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.query, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(entry.summary, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = ObsidianElevated
                        ) {
                            Text(
                                entry.type,
                                style = MaterialTheme.typography.labelSmall,
                                color = ChakraAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun DashboardStatTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    NeonGlassCard(
        modifier = modifier,
        accent = accent,
        contentPadding = PaddingValues(12.dp),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(19.dp))
            }
            Text(
                text = value,
                style = MaterialTheme.typography.headlineLarge.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = TextPrimary
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
    }
}

@Composable
private fun QuickModulePill(
    label: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = TextPrimary)
        }
    }
}
