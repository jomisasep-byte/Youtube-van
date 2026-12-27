package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.FavoriteEntity
import com.example.data.local.HistoryEntity
import com.example.data.local.ReportLogEntity
import com.example.model.ExportFormat
import com.example.model.UiStatus
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShinobiEmptyState
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReportsScreen(
    state: ShinobiMainState,
    favorites: List<FavoriteEntity>,
    history: List<HistoryEntity>,
    reportLogs: List<ReportLogEntity>,
    defaultFormat: ExportFormat,
    onExportSearch: (ExportFormat) -> Unit,
    onExportTrending: (ExportFormat) -> Unit,
    onExportChannel: (ExportFormat) -> Unit,
    onExportFavorites: (ExportFormat) -> Unit,
    onExportHistory: (ExportFormat) -> Unit
) {
    var selectedFormat by remember(defaultFormat) { mutableStateOf(defaultFormat) }
    val fmt = remember { SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.US) }

    val searchCount = (state.searchResults as? UiStatus.Success)?.data?.size ?: 0
    val trendCount = (state.trendingResults as? UiStatus.Success)?.data?.size ?: 0
    val channelName = (state.channelResult as? UiStatus.Success)?.data?.title

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Reports & Export", "Branded PDF, CSV & JSON via Share Sheet", RinneganViolet)
            Spacer(modifier = Modifier.height(10.dp))
            NeonGlassCard(accent = RinneganViolet) {
                Text("SELECT OUTPUT FORMAT", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = RinneganViolet)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ExportFormat.entries.forEach { f ->
                        FilterChip(
                            selected = selectedFormat == f,
                            onClick = { selectedFormat = f },
                            label = { Text(f.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = RinneganViolet.copy(alpha = 0.35f), selectedLabelColor = TextPrimary)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "PDF reports include the YOUTUBE RIVANKHAND emblem logo, neon divider, stats summary, and WhatsApp contact footer.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        item {
            ExportDatasetCard("Keyword Research Results", "$searchCount videos ready", ChakraOrange, searchCount > 0) {
                onExportSearch(selectedFormat)
            }
        }
        item {
            ExportDatasetCard("Trending Feed Snapshot", "$trendCount videos ready (${state.trendingRegion})", SharinganRed, trendCount > 0) {
                onExportTrending(selectedFormat)
            }
        }
        item {
            ExportDatasetCard("Channel Profile Report", channelName ?: "No channel loaded yet", ChidoriBlue, channelName != null) {
                onExportChannel(selectedFormat)
            }
        }
        item {
            ExportDatasetCard("Saved Favorites Database", "${favorites.size} items saved", ChakraAmber, favorites.isNotEmpty()) {
                onExportFavorites(selectedFormat)
            }
        }
        item {
            ExportDatasetCard("Search History Log", "${history.size} recorded entries", ChidoriCyan, history.isNotEmpty()) {
                onExportHistory(selectedFormat)
            }
        }

        item {
            SectionHeader("Generated Report Log", "${reportLogs.size} exports", ChakraOrange)
        }
        if (reportLogs.isEmpty()) {
            item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.Description,
                    title = "No Exports Generated Yet",
                    message = "Tap any dataset button above to build and share a PDF, CSV, or JSON report.",
                    accent = RinneganViolet
                )
            }
        } else {
            items(reportLogs, key = { it.id }) { log ->
                NeonGlassCard(accent = RinneganViolet, contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(log.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text("${log.fileName} • ${log.itemCount} rows", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(log.format, style = MaterialTheme.typography.labelMedium, color = ChakraAmber)
                            Text(fmt.format(Date(log.createdAt)), style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ExportDatasetCard(
    title: String,
    subtitle: String,
    accent: androidx.compose.ui.graphics.Color,
    enabled: Boolean,
    onExport: () -> Unit
) {
    NeonGlassCard(accent = accent, contentPadding = PaddingValues(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (enabled) {
                Button(
                    onClick = onExport,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Export", style = MaterialTheme.typography.labelSmall)
                }
            } else {
                OutlinedButton(
                    onClick = onExport,
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("Empty", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
        }
    }
}
