package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteEntity
import com.example.model.UiStatus
import com.example.model.VideoItem
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShinobiEmptyState
import com.example.ui.components.ShinobiErrorCard
import com.example.ui.components.ShinobiShimmerList
import com.example.ui.components.VideoResultCard
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrendingScreen(
    state: ShinobiMainState,
    favorites: List<FavoriteEntity>,
    onFilterChange: (String, String) -> Unit,
    onRefresh: () -> Unit,
    onToggleSaveVideo: (VideoItem) -> Unit,
    onAnalyzeVideo: (VideoItem) -> Unit,
    onSeoAudit: (VideoItem) -> Unit,
    onOpenUrl: (String) -> Unit,
    onExport: (List<VideoItem>) -> Unit,
    onOpenSettings: () -> Unit
) {
    val savedIds = remember(favorites) { favorites.map { it.id }.toSet() }
    val regions = listOf("ID" to "ID", "US" to "US", "JP" to "JP", "GB" to "GB", "KR" to "KR", "SG" to "SG")
    val categories = listOf("" to "All", "10" to "Music", "20" to "Gaming", "24" to "Entertainment", "28" to "Tech", "27" to "Education")

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                "Trending Radar",
                "videos.list?chart=mostPopular",
                SharinganRed,
                trailing = {
                    OutlinedButton(
                        onClick = onRefresh,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        border = BorderStroke(1.dp, SharinganRed.copy(alpha = 0.7f)),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = "Refresh trending", tint = SharinganRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Refresh", style = MaterialTheme.typography.labelSmall, color = SharinganRed)
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            NeonGlassCard(accent = SharinganRed) {
                Text("REGION", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    regions.forEach { (code, label) ->
                        FilterChip(
                            selected = state.trendingRegion == code,
                            onClick = { onFilterChange(code, state.trendingCategory) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SharinganRed.copy(alpha = 0.30f), selectedLabelColor = ChakraAmber)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("CATEGORY", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    categories.forEach { (id, label) ->
                        FilterChip(
                            selected = state.trendingCategory == id,
                            onClick = { onFilterChange(state.trendingRegion, id) },
                            label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChidoriBlue.copy(alpha = 0.30f), selectedLabelColor = ChidoriCyan)
                        )
                    }
                }
            }
        }

        when (val res = state.trendingResults) {
            is UiStatus.Idle -> item {
                ShinobiEmptyState(
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    title = "Load Trending Videos",
                    message = "Tap below to fetch the most popular YouTube videos in ${state.trendingRegion}.",
                    accent = SharinganRed,
                    actionLabel = "Fetch Trending",
                    onAction = onRefresh
                )
            }
            is UiStatus.Loading -> item { ShinobiShimmerList(4) }
            is UiStatus.Error -> item {
                ShinobiErrorCard(res.message, res.isApiKeyIssue, onRefresh, onOpenSettings)
            }
            is UiStatus.Success -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${res.data.size} trending videos ${if (res.fromCache) "(cached)" else "(live)"}", style = MaterialTheme.typography.labelMedium, color = ChakraAmber)
                        OutlinedButton(
                            onClick = { onExport(res.data) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, ChidoriBlue.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = ChidoriCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export", style = MaterialTheme.typography.labelSmall, color = ChidoriCyan)
                        }
                    }
                }
                items(res.data, key = { it.id }) { video ->
                    VideoResultCard(
                        video = video,
                        isSaved = "video:${video.id}" in savedIds,
                        onToggleSave = { onToggleSaveVideo(video) },
                        onAnalyze = { onAnalyzeVideo(video) },
                        onSeoAudit = { onSeoAudit(video) },
                        onOpenUrl = { onOpenUrl(video.watchUrl) }
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
