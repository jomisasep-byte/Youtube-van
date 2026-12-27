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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.Speed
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.UiStatus
import com.example.model.VideoItem
import com.example.ui.ShinobiMainState
import com.example.ui.components.MetricChip
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShinobiEmptyState
import com.example.ui.components.ShinobiErrorCard
import com.example.ui.components.ShinobiShimmerList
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
import com.example.util.ShinobiAnalytics

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoAnalyzerScreen(
    state: ShinobiMainState,
    onInputChange: (String) -> Unit,
    onAnalyze: () -> Unit,
    onSaveVideo: (VideoItem) -> Unit,
    onLoadIntoSeo: (VideoItem) -> Unit,
    onOpenUrl: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Video Analyzer", "Paste any YouTube URL, Shorts link, or Video ID", SharinganRed)
            Spacer(modifier = Modifier.height(10.dp))
            NeonGlassCard(accent = SharinganRed) {
                OutlinedTextField(
                    value = state.videoUrlOrId,
                    onValueChange = onInputChange,
                    placeholder = { Text("https://youtu.be/... or 11-char ID", color = TextSecondary) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null, tint = SharinganRed) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboard?.hide()
                        onAnalyze()
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = SharinganRed,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianElevated.copy(alpha = 0.7f),
                        unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("video_analyzer_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        keyboard?.hide()
                        onAnalyze()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SharinganRed, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("video_analyzer_button")
                ) {
                    Icon(Icons.Rounded.Analytics, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Run Video Audit", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        when (val res = state.videoAnalysisResult) {
            is UiStatus.Idle -> item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.Analytics,
                    title = "Analyze Any YouTube Video",
                    message = "Paste a video URL or ID above — or tap Analyze on any video card in Research, Channel, or Trending.",
                    accent = SharinganRed
                )
            }
            is UiStatus.Loading -> item { ShinobiShimmerList(3) }
            is UiStatus.Error -> item {
                ShinobiErrorCard(res.message, res.isApiKeyIssue, onAnalyze, onOpenSettings)
            }
            is UiStatus.Success -> {
                val v = res.data
                val titleLen = v.title.length
                val titleRating = when {
                    titleLen in 45..70 -> "Strong (${titleLen} chars)"
                    titleLen in 30..85 -> "Good (${titleLen} chars)"
                    else -> "Review (${titleLen} chars)"
                }
                val thumbRating = if (v.thumbnailWidth >= 1280) "HD Ready (${v.thumbnailWidth}x${v.thumbnailHeight})"
                else if (v.thumbnailWidth > 0) "Standard (${v.thumbnailWidth}x${v.thumbnailHeight})"
                else "Unavailable"
                val hashtags = ShinobiAnalytics.extractHashtags(v.description)

                item {
                    NeonGlassCard(accent = ChakraOrange) {
                        AsyncImage(
                            model = v.thumbnailHighUrl.ifBlank { v.thumbnailUrl },
                            contentDescription = stringResource(R.string.cd_video_thumbnail),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxWidth().aspectRatio(16f / 9f).clip(RoundedCornerShape(12.dp)).background(ObsidianElevated)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(v.title, style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                        Text("${v.channelTitle}  •  ${ShinobiAnalytics.formatPublishedDate(v.publishedAt)}  •  ${ShinobiAnalytics.formatDuration(v.durationSeconds)}", style = MaterialTheme.typography.bodySmall, color = ChakraAmber)

                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip("Views", ShinobiAnalytics.formatCompact(v.viewCount), ChakraOrange, Modifier.weight(1f))
                            MetricChip("Likes", v.likeCount?.let { ShinobiAnalytics.formatCompact(it) } ?: "Hidden", ChidoriCyan, Modifier.weight(1f))
                            MetricChip("Comments", v.commentCount?.let { ShinobiAnalytics.formatCompact(it) } ?: "Off", RinneganViolet, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip("Engagement", String.format("%.2f%%", v.engagementRate), SharinganRed, Modifier.weight(1f))
                            MetricChip("Category ID", v.categoryId.ifBlank { "-" }, ChidoriBlue, Modifier.weight(1f))
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onLoadIntoSeo(v) },
                                colors = ButtonDefaults.buttonColors(containerColor = RinneganViolet, contentColor = TextPrimary),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Full SEO Score")
                            }
                            OutlinedButton(onClick = { onSaveVideo(v) }, border = BorderStroke(1.dp, SharinganRed), shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.Rounded.Bookmark, contentDescription = null, tint = SharinganRed, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Save", color = TextPrimary)
                            }
                            OutlinedButton(onClick = { onOpenUrl(v.watchUrl) }, border = BorderStroke(1.dp, ChidoriBlue), shape = RoundedCornerShape(10.dp)) {
                                Icon(Icons.AutoMirrored.Rounded.OpenInNew, contentDescription = null, tint = ChidoriCyan, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Open", color = ChidoriCyan)
                            }
                        }
                    }
                }

                item {
                    NeonGlassCard(accent = ChidoriBlue) {
                        Text("DIAGNOSTIC AUDIT", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChidoriCyan)
                        Spacer(modifier = Modifier.height(8.dp))
                        AuditLine("Title Strength", titleRating)
                        AuditLine("Thumbnail Appeal / Spec", thumbRating)
                        AuditLine("Description Length", "${v.description.length} characters • ${hashtags.size} hashtags")
                        AuditLine("Chapters Detected", if (Regex("\\d{1,2}:\\d{2}").containsMatchIn(v.description)) "Yes" else "No — consider adding timestamps")
                        AuditLine("Tags Exposed", "${v.tags.size} public tags")
                    }
                }

                if (v.tags.isNotEmpty()) {
                    item {
                        NeonGlassCard(accent = RinneganViolet) {
                            Text("PUBLIC VIDEO TAGS (${v.tags.size})", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = RinneganViolet)
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                v.tags.take(24).forEach { tag ->
                                    Surface(shape = RoundedCornerShape(50), color = RinneganViolet.copy(alpha = 0.16f), border = BorderStroke(1.dp, RinneganViolet.copy(alpha = 0.45f))) {
                                        Text(tag, style = MaterialTheme.typography.labelSmall, color = TextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                if (v.description.isNotBlank()) {
                    item {
                        NeonGlassCard(accent = ChakraAmber) {
                            Text("DESCRIPTION PREVIEW", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(v.description.take(900), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun AuditLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        Spacer(modifier = Modifier.width(8.dp))
        Text(value, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
    }
}
