package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.FavoriteEntity
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShinobiEmptyState
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FavoritesScreen(
    favorites: List<FavoriteEntity>,
    onDelete: (String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenKeyword: (String) -> Unit,
    onExport: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    var filter by remember { mutableStateOf("ALL") }

    val filtered = remember(favorites, search, filter) {
        favorites.filter { item ->
            (filter == "ALL" || item.type == filter) &&
                (search.isBlank() || item.title.contains(search, ignoreCase = true) || item.subtitle.contains(search, ignoreCase = true))
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader(
                "Favorites",
                "${favorites.size} saved locally in Room DB",
                SharinganRed,
                trailing = {
                    if (favorites.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onExport,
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
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                placeholder = { Text("Filter saved items...", color = TextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = SharinganRed) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SharinganRed,
                    unfocusedBorderColor = ObsidianOutline,
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = ObsidianElevated.copy(alpha = 0.7f),
                    unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("ALL", "VIDEO", "CHANNEL", "KEYWORD").forEach { t ->
                    FilterChip(
                        selected = filter == t,
                        onClick = { filter = t },
                        label = { Text(t, style = MaterialTheme.typography.labelSmall) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SharinganRed.copy(alpha = 0.3f), selectedLabelColor = TextPrimary)
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.Bookmark,
                    title = "No Favorites Saved",
                    message = "Bookmark videos, channels, keywords, or thumbnail references from any research screen to keep them offline.",
                    accent = SharinganRed
                )
            }
        } else {
            items(filtered, key = { it.id }) { fav ->
                val accent = when (fav.type) {
                    "CHANNEL" -> ChidoriBlue
                    "KEYWORD" -> RinneganViolet
                    else -> ChakraOrange
                }
                NeonGlassCard(
                    accent = accent,
                    contentPadding = PaddingValues(12.dp),
                    onClick = {
                        when {
                            fav.type == "KEYWORD" -> onOpenKeyword(fav.title)
                            fav.url.isNotBlank() -> onOpenUrl(fav.url)
                        }
                    }
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (fav.thumbnailUrl.isNotBlank()) {
                            AsyncImage(
                                model = fav.thumbnailUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)).background(ObsidianElevated)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(fav.type, style = MaterialTheme.typography.labelSmall, color = accent)
                            Text(fav.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${fav.subtitle} • ${fav.metricText}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                        }
                        if (fav.url.isNotBlank()) {
                            IconButton(onClick = { onOpenUrl(fav.url) }) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = "Open link", tint = ChidoriCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                        IconButton(onClick = { onDelete(fav.id) }) {
                            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete favorite", tint = ChakraAmber, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
