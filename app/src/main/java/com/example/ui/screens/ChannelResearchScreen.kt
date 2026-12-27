package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.FavoriteEntity
import com.example.model.ChannelProfile
import com.example.model.UiStatus
import com.example.model.VideoItem
import com.example.ui.ShinobiMainState
import com.example.ui.components.MetricChip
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
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ShinobiAnalytics

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChannelResearchScreen(
    state: ShinobiMainState,
    favorites: List<FavoriteEntity>,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onSaveChannel: (ChannelProfile) -> Unit,
    onCompareChannel: (ChannelProfile) -> Unit,
    onGenerateIdeas: (String) -> Unit,
    onExportChannel: (ChannelProfile) -> Unit,
    onToggleSaveVideo: (VideoItem) -> Unit,
    onAnalyzeVideo: (VideoItem) -> Unit,
    onSeoAudit: (VideoItem) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val savedIds = remember(favorites) { favorites.map { it.id }.toSet() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Channel Research", "Name, @handle, username, or UC channel ID", ChidoriBlue)
            Spacer(modifier = Modifier.height(10.dp))

            NeonGlassCard(accent = ChidoriBlue) {
                OutlinedTextField(
                    value = state.channelQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("e.g. @GoogleDevelopers or UC...", color = TextSecondary) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ChidoriCyan) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboard?.hide()
                        onSearch()
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChidoriBlue,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianElevated.copy(alpha = 0.7f),
                        unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("channel_query_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        keyboard?.hide()
                        onSearch()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChidoriBlue, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("channel_search_button")
                ) {
                    Icon(Icons.Rounded.PersonSearch, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Inspect Channel", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        when (val res = state.channelResult) {
            is UiStatus.Idle -> item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.PersonSearch,
                    title = "Analyze Any Public Channel",
                    message = "Search by channel name, @handle, legacy username, or channel ID to inspect stats, upload cadence, keywords, and top recent videos.",
                    accent = ChidoriBlue
                )
            }
            is UiStatus.Loading -> item { ShinobiShimmerList(3) }
            is UiStatus.Error -> item {
                ShinobiErrorCard(
                    message = res.message,
                    isApiKeyIssue = res.isApiKeyIssue,
                    onRetry = onSearch,
                    onOpenSettings = onOpenSettings
                )
            }
            is UiStatus.Success -> {
                val ch = res.data
                val isSaved = "channel:${ch.id}" in savedIds
                val cadence = ShinobiAnalytics.estimateUploadFrequency(ch.recentVideos)

                // Channel Profile Card
                item {
                    NeonGlassCard(accent = ChidoriBlue) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AsyncImage(
                                model = ch.avatarUrl,
                                contentDescription = stringResource(R.string.cd_channel_avatar),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(ObsidianElevated)
                                    .border(2.dp, ChidoriCyan, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ch.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                Text(
                                    "${ch.handle}  •  ${ch.country.ifBlank { "Global" }}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ChidoriCyan
                                )
                                Text(
                                    "Joined ${ShinobiAnalytics.formatPublishedDate(ch.publishedAt)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                        if (ch.description.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(ch.description, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 4, overflow = TextOverflow.Ellipsis)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip(
                                "Subscribers",
                                if (ch.hiddenSubscriberCount) "Hidden" else ShinobiAnalytics.formatCompact(ch.subscriberCount),
                                ChakraOrange,
                                Modifier.weight(1f)
                            )
                            MetricChip("Total Views", ShinobiAnalytics.formatCompact(ch.viewCount), ChidoriCyan, Modifier.weight(1f))
                            MetricChip("Uploads", ShinobiAnalytics.formatCompact(ch.videoCount), RinneganViolet, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip("Avg Recent Views", ShinobiAnalytics.formatCompact(ch.averageViewsRecent), ChakraAmber, Modifier.weight(1f))
                            MetricChip("Upload Cadence", cadence, SharinganRed, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { onSaveChannel(ch) }, border = BorderStroke(1.dp, if (isSaved) SharinganRed else ChidoriBlue), shape = RoundedCornerShape(10.dp)) {
                                Icon(if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder, contentDescription = null, tint = if (isSaved) SharinganRed else ChidoriCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isSaved) "Saved" else "Save", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(onClick = { onCompareChannel(ch) }, border = BorderStroke(1.dp, ChakraOrange), shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.CompareArrows, contentDescription = null, tint = ChakraOrange, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Compare", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(onClick = { onGenerateIdeas(ch.keywords.firstOrNull() ?: ch.title) }, border = BorderStroke(1.dp, RinneganViolet), shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = RinneganViolet, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Ideas", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(onClick = { onExportChannel(ch) }, border = BorderStroke(1.dp, ChidoriCyan), shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.Download, contentDescription = null, tint = ChidoriCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Export", color = TextPrimary, style = MaterialTheme.typography.labelSmall)
                            }
                            OutlinedButton(onClick = { onOpenUrl(ch.channelUrl) }, border = BorderStroke(1.dp, ObsidianOutline), shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open", color = TextSecondary, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }

                // Channel Keywords & Public Data Note
                if (ch.keywords.isNotEmpty()) {
                    item {
                        NeonGlassCard(accent = RinneganViolet) {
                            Text("CHANNEL KEYWORDS & NICHE", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = RinneganViolet)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                ch.keywords.forEach { kw ->
                                    Surface(shape = RoundedCornerShape(50), color = RinneganViolet.copy(alpha = 0.18f), border = BorderStroke(1.dp, RinneganViolet.copy(alpha = 0.5f))) {
                                        Text(kw, style = MaterialTheme.typography.labelSmall, color = TextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    NeonGlassCard(accent = ChakraAmber, contentPadding = PaddingValues(10.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Info, contentDescription = null, tint = ChakraAmber, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Public stats only via YouTube Data API v3. Private analytics (CTR, watch time, revenue) require official OAuth owner consent.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                    }
                }

                if (ch.topRecentVideos.isNotEmpty()) {
                    item {
                        SectionHeader("Top Performing Recent Uploads", "From uploads playlist", ChakraOrange)
                    }
                    items(ch.topRecentVideos, key = { it.id }) { video ->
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
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
