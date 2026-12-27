package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CompareArrows
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.ChannelProfile
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShinobiEmptyState
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ShinobiAnalytics

private val chartPalette = listOf(ChakraOrange, ChidoriBlue, SharinganRed, RinneganViolet, JadeSuccess)

@Composable
fun CompetitorAnalysisScreen(
    state: ShinobiMainState,
    onQueryChange: (String) -> Unit,
    onAddChannel: () -> Unit,
    onRemoveChannel: (String) -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val channels = state.competitorChannels

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Competitor Analysis", "Compare up to 5 YouTube channels (${channels.size}/5)", ChidoriBlue)
            Spacer(modifier = Modifier.height(10.dp))
            NeonGlassCard(accent = ChidoriBlue) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = state.competitorQuery,
                        onValueChange = onQueryChange,
                        placeholder = { Text("Add @handle, name, or UC ID", color = TextSecondary) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = {
                            keyboard?.hide()
                            onAddChannel()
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
                        modifier = Modifier.weight(1f).testTag("competitor_input")
                    )
                    Button(
                        onClick = {
                            keyboard?.hide()
                            onAddChannel()
                        },
                        enabled = !state.competitorLoading && channels.size < 5,
                        colors = ButtonDefaults.buttonColors(containerColor = ChidoriBlue, contentColor = TextPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("competitor_add_button")
                    ) {
                        if (state.competitorLoading) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), color = TextPrimary, strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.Add, contentDescription = "Add competitor", modifier = Modifier.size(20.dp))
                        }
                    }
                }
                if (!state.competitorError.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(state.competitorError, style = MaterialTheme.typography.bodySmall, color = SharinganRed)
                }
            }
        }

        if (channels.isEmpty()) {
            item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.CompareArrows,
                    title = "No Competitors Added",
                    message = "Add 2 to 5 channels by @handle, name, or ID (or tap Compare from Channel Research) to unlock side-by-side comparison charts.",
                    accent = ChidoriBlue
                )
            }
        } else {
            items(channels, key = { it.id }) { ch ->
                val idx = channels.indexOf(ch)
                val color = chartPalette.getOrElse(idx) { ChakraOrange }
                NeonGlassCard(accent = color, contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
                        Spacer(modifier = Modifier.width(8.dp))
                        AsyncImage(
                            model = ch.avatarUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(ObsidianElevated)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ch.title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                "${ShinobiAnalytics.formatCompact(ch.subscriberCount)} subs • ${ShinobiAnalytics.formatCompact(ch.viewCount)} views • ${ShinobiAnalytics.formatNumber(ch.videoCount)} vids",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1
                            )
                        }
                        IconButton(onClick = { onRemoveChannel(ch.id) }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Remove channel", tint = TextSecondary, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            item {
                ComparisonChartCard(
                    title = "SUBSCRIBER COMPARISON",
                    accent = ChakraOrange,
                    channels = channels,
                    valueSelector = { it.subscriberCount }
                )
            }
            item {
                ComparisonChartCard(
                    title = "TOTAL VIEWS COMPARISON",
                    accent = ChidoriBlue,
                    channels = channels,
                    valueSelector = { it.viewCount }
                )
            }
            item {
                ComparisonChartCard(
                    title = "AVERAGE VIEWS PER VIDEO (RECENT)",
                    accent = RinneganViolet,
                    channels = channels,
                    valueSelector = { it.averageViewsRecent }
                )
            }
            item {
                val summary = ShinobiAnalytics.compareCompetitorSummary(channels)
                NeonGlassCard(accent = ChakraAmber) {
                    Text("DATA-DRIVEN CONCLUSION", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                    Spacer(modifier = Modifier.height(8.dp))
                    summary.forEach { line ->
                        Text("• $line", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun ComparisonChartCard(
    title: String,
    accent: Color,
    channels: List<ChannelProfile>,
    valueSelector: (ChannelProfile) -> Long
) {
    val maxVal = channels.maxOfOrNull { valueSelector(it) }?.coerceAtLeast(1L) ?: 1L
    NeonGlassCard(accent = accent) {
        Text(title, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = accent)
        Spacer(modifier = Modifier.height(12.dp))
        channels.forEachIndexed { idx, ch ->
            val v = valueSelector(ch)
            val ratio = (v.toFloat() / maxVal.toFloat()).coerceIn(0.03f, 1f)
            val barColor = chartPalette.getOrElse(idx) { accent }
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(ch.title, style = MaterialTheme.typography.bodySmall, color = TextPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(ShinobiAnalytics.formatCompact(v), style = MaterialTheme.typography.labelMedium, color = barColor)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Canvas(modifier = Modifier.fillMaxWidth().height(12.dp)) {
                    drawRoundRect(
                        color = ObsidianElevated,
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset.Zero,
                        size = Size(size.width * ratio, size.height),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
    }
}
