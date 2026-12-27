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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Compare
import androidx.compose.material.icons.rounded.ImageSearch
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.VideoItem
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShinobiEmptyState
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ShinobiAnalytics

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThumbnailResearchScreen(
    state: ShinobiMainState,
    allVideos: List<VideoItem>,
    onFilterChange: (String) -> Unit,
    onSaveReference: (VideoItem) -> Unit,
    onOpenUrl: (String) -> Unit,
    onGoResearch: () -> Unit
) {
    val niches = remember(allVideos) {
        listOf("All") + allVideos.mapNotNull { it.nicheLabel.takeIf { n -> n.isNotBlank() } }.distinct()
    }
    val filtered = remember(allVideos, state.thumbnailNicheFilter) {
        if (state.thumbnailNicheFilter == "All") allVideos
        else allVideos.filter { it.nicheLabel == state.thumbnailNicheFilter }
    }
    val compareIds = remember { mutableStateListOf<String>() }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Thumbnail Research", "Visual gallery, resolution check & comparison", RinneganViolet)
            if (niches.size > 1) {
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    niches.forEach { niche ->
                        FilterChip(
                            selected = state.thumbnailNicheFilter == niche,
                            onClick = { onFilterChange(niche) },
                            label = { Text(niche, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RinneganViolet.copy(alpha = 0.30f), selectedLabelColor = TextPrimary)
                        )
                    }
                }
            }
        }

        if (compareIds.size >= 2) {
            val selectedVids = filtered.filter { it.id in compareIds }.take(2)
            if (selectedVids.size == 2) {
                item {
                    NeonGlassCard(accent = ChakraOrange) {
                        Text("SIDE-BY-SIDE COMPARISON", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            selectedVids.forEach { v ->
                                Column(modifier = Modifier.weight(1f)) {
                                    AsyncImage(
                                        model = v.thumbnailHighUrl.ifBlank { v.thumbnailUrl },
                                        contentDescription = stringResource(R.string.cd_video_thumbnail),
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(8.dp))
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(v.title, style = MaterialTheme.typography.bodySmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("${v.thumbnailWidth}x${v.thumbnailHeight} • ${ShinobiAnalytics.formatCompact(v.viewCount)}", style = MaterialTheme.typography.labelSmall, color = ChidoriCyan)
                                }
                            }
                        }
                    }
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.ImageSearch,
                    title = "Gallery Awaits Research Data",
                    message = "Fetch videos in YouTube Research, Trending, or Channel Research to inspect and compare high-resolution thumbnails here.",
                    accent = RinneganViolet,
                    actionLabel = "Go to Research",
                    onAction = onGoResearch
                )
            }
        } else {
            items(filtered, key = { it.id }) { v ->
                val isComparing = v.id in compareIds
                NeonGlassCard(accent = if (isComparing) ChakraOrange else RinneganViolet, contentPadding = PaddingValues(10.dp)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ObsidianElevated)
                            .clickable {
                                if (isComparing) compareIds.remove(v.id)
                                else {
                                    if (compareIds.size >= 2) compareIds.removeAt(0)
                                    compareIds.add(v.id)
                                }
                            }
                    ) {
                        AsyncImage(
                            model = v.thumbnailHighUrl.ifBlank { v.thumbnailUrl },
                            contentDescription = stringResource(R.string.cd_video_thumbnail),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Surface(
                            modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                            shape = RoundedCornerShape(6.dp),
                            color = ObsidianVoid.copy(alpha = 0.82f),
                            border = BorderStroke(1.dp, if (isComparing) ChakraOrange else RinneganViolet)
                        ) {
                            Text(
                                text = if (v.thumbnailWidth > 0) "${v.thumbnailWidth}x${v.thumbnailHeight}px" else "Standard",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isComparing) ChakraAmber else TextPrimary,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(v.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${v.channelTitle} • ${ShinobiAnalytics.formatCompact(v.viewCount)} views", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                        }
                        IconButton(onClick = {
                            if (isComparing) compareIds.remove(v.id)
                            else {
                                if (compareIds.size >= 2) compareIds.removeAt(0)
                                compareIds.add(v.id)
                            }
                        }) {
                            Icon(Icons.Rounded.Compare, contentDescription = "Compare thumbnail", tint = if (isComparing) ChakraOrange else TextSecondary)
                        }
                        IconButton(onClick = { onSaveReference(v) }) {
                            Icon(Icons.Rounded.Bookmark, contentDescription = "Save reference", tint = SharinganRed)
                        }
                        IconButton(onClick = { onOpenUrl(v.watchUrl) }) {
                            Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open source video", tint = ChidoriCyan)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
