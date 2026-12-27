package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.ManageSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.example.data.local.FavoriteEntity
import com.example.model.ExportFormat
import com.example.model.SearchFilters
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
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun YouTubeResearchScreen(
    state: ShinobiMainState,
    favorites: List<FavoriteEntity>,
    defaultExportFormat: ExportFormat,
    onQueryChange: (String) -> Unit,
    onFiltersChange: (SearchFilters) -> Unit,
    onSearch: () -> Unit,
    onLoadMore: () -> Unit,
    onSortChange: (String) -> Unit,
    onToggleSaveVideo: (VideoItem) -> Unit,
    onSaveKeyword: (String) -> Unit,
    onAnalyzeVideo: (VideoItem) -> Unit,
    onSeoAudit: (VideoItem) -> Unit,
    onOpenUrl: (String) -> Unit,
    onExport: (List<VideoItem>) -> Unit,
    onOpenSettings: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    var showFilters by remember { mutableStateOf(false) }
    val savedIds = remember(favorites) { favorites.map { it.id }.toSet() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("YouTube Keyword Research", "Live search.list + videos.list enrichment", ChakraOrange)
            Spacer(modifier = Modifier.height(10.dp))

            NeonGlassCard(accent = ChakraOrange) {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("e.g. Naruto AMV, Tutorial Android, AI", color = TextSecondary) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ChakraOrange) },
                    trailingIcon = {
                        IconButton(onClick = { showFilters = !showFilters }) {
                            Icon(
                                Icons.Rounded.FilterList,
                                contentDescription = "Toggle search filters",
                                tint = if (showFilters) ChidoriCyan else TextSecondary
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboard?.hide()
                        onSearch()
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChakraOrange,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianElevated.copy(alpha = 0.7f),
                        unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("research_query_input")
                )

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            keyboard?.hide()
                            onSearch()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ChakraOrange, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("research_search_button")
                    ) {
                        Icon(Icons.Rounded.ManageSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Search YouTube", style = MaterialTheme.typography.labelLarge)
                    }
                    OutlinedButton(
                        onClick = { if (state.searchQuery.isNotBlank()) onSaveKeyword(state.searchQuery) },
                        border = BorderStroke(1.dp, ChidoriBlue.copy(alpha = 0.6f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Bookmark, contentDescription = "Save keyword", tint = ChidoriCyan, modifier = Modifier.size(18.dp))
                    }
                }

                AnimatedVisibility(visible = showFilters) {
                    Column(modifier = Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        val f = state.searchFilters
                        FilterRow("Country", listOf("ID", "US", "JP", "GB", "SG", "ALL"), f.regionCode) {
                            onFiltersChange(f.copy(regionCode = it))
                        }
                        FilterRow("Duration", listOf("any", "short", "medium", "long"), f.duration) {
                            onFiltersChange(f.copy(duration = it))
                        }
                        FilterRow("Date Range", listOf("any", "24h", "7d", "30d", "90d", "1y"), f.publishedAfterPreset) {
                            onFiltersChange(f.copy(publishedAfterPreset = it))
                        }
                        FilterRow("Order", listOf("relevance", "date", "viewCount", "rating"), f.order) {
                            onFiltersChange(f.copy(order = it))
                        }
                        FilterRow("Max Results", listOf("10", "25", "50"), f.maxResults.toString()) {
                            onFiltersChange(f.copy(maxResults = it.toIntOrNull() ?: 25))
                        }
                    }
                }
            }
        }

        when (val res = state.searchResults) {
            is UiStatus.Idle -> item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.ManageSearch,
                    title = "Ready for Keyword Intelligence",
                    message = "Enter any topic above (like \"Naruto AMV\", \"Gaming\", \"Tutorial Android\", or \"AI technology\") to fetch live YouTube video statistics.",
                    accent = ChakraOrange
                )
            }
            is UiStatus.Loading -> item { ShinobiShimmerList(4) }
            is UiStatus.Error -> item {
                ShinobiErrorCard(
                    message = res.message,
                    isApiKeyIssue = res.isApiKeyIssue,
                    onRetry = onSearch,
                    onOpenSettings = onOpenSettings
                )
            }
            is UiStatus.Success -> {
                val sorted = when (state.searchSortMode) {
                    "views" -> res.data.sortedByDescending { it.viewCount }
                    "newest" -> res.data.sortedByDescending { it.publishedAt }
                    else -> res.data
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${sorted.size} videos ${if (res.fromCache) "(cached)" else "(live)"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ChakraAmber
                        )
                        OutlinedButton(
                            onClick = { onExport(sorted) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, ChidoriBlue.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = ChidoriCyan, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export ${defaultExportFormat.name}", style = MaterialTheme.typography.labelSmall, color = ChidoriCyan)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("relevance" to "Relevance", "views" to "Top Views", "newest" to "Newest").forEach { (key, label) ->
                            FilterChip(
                                selected = state.searchSortMode == key,
                                onClick = { onSortChange(key) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = ChakraOrange.copy(alpha = 0.28f),
                                    selectedLabelColor = ChakraAmber
                                )
                            )
                        }
                    }
                }

                if (sorted.isEmpty()) {
                    item {
                        ShinobiEmptyState(
                            icon = Icons.Rounded.Search,
                            title = "No Videos Found",
                            message = "Try loosening your filters or searching a broader keyword.",
                            accent = ChidoriBlue
                        )
                    }
                } else {
                    items(sorted, key = { it.id }) { video ->
                        VideoResultCard(
                            video = video,
                            isSaved = "video:${video.id}" in savedIds,
                            onToggleSave = { onToggleSaveVideo(video) },
                            onAnalyze = { onAnalyzeVideo(video) },
                            onSeoAudit = { onSeoAudit(video) },
                            onOpenUrl = { onOpenUrl(video.watchUrl) }
                        )
                    }

                    if (state.searchNextPageToken != null && sorted.size < 50) {
                        item {
                            OutlinedButton(
                                onClick = onLoadMore,
                                enabled = !state.isLoadingMoreSearch,
                                border = BorderStroke(1.dp, ChakraOrange.copy(alpha = 0.7f)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (state.isLoadingMoreSearch) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), color = ChakraOrange, strokeWidth = 2.dp)
                                } else {
                                    Text("Load More (max 50 • uses 101 quota units)", color = ChakraAmber)
                                }
                            }
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FilterRow(
    title: String,
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    Column {
        Text(title.uppercase(), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            options.forEach { opt ->
                FilterChip(
                    selected = opt == selected,
                    onClick = { onSelect(opt) },
                    label = { Text(opt.uppercase(), style = MaterialTheme.typography.labelSmall) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChidoriBlue.copy(alpha = 0.30f),
                        selectedLabelColor = ChidoriCyan
                    )
                )
            }
        }
    }
}
