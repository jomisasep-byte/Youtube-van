package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.UiStatus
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
import com.example.ui.theme.JadeSuccess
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
fun KeywordExplorerScreen(
    state: ShinobiMainState,
    onQueryChange: (String) -> Unit,
    onExplore: (String?) -> Unit,
    onSaveKeyword: (String, String) -> Unit,
    onGenerateIdeas: (String) -> Unit,
    onOpenSettings: () -> Unit
) {
    val keyboard = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Keyword Explorer", "Opportunity, long-tail & niche matrix", ChakraOrange)
            Spacer(modifier = Modifier.height(10.dp))
            NeonGlassCard(accent = ChakraOrange) {
                OutlinedTextField(
                    value = state.keywordQuery,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Enter seed keyword (e.g. AI technology)", color = TextSecondary) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ChakraOrange) },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        keyboard?.hide()
                        onExplore(null)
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
                    modifier = Modifier.fillMaxWidth().testTag("keyword_query_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        keyboard?.hide()
                        onExplore(null)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChakraOrange, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("keyword_explore_button")
                ) {
                    Icon(Icons.Rounded.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Explore Keyword Matrix", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            NeonGlassCard(accent = ChidoriBlue, contentPadding = PaddingValues(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = ChidoriCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.computed_indicator_note), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
        }

        when (val res = state.keywordResult) {
            is UiStatus.Idle -> item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.Key,
                    title = "Discover Keyword Opportunities",
                    message = "Analyze top ranking videos for any keyword to compute competition level, relevance, engagement, long-tail ideas, and title concepts.",
                    accent = ChakraOrange
                )
            }
            is UiStatus.Loading -> item { ShinobiShimmerList(4) }
            is UiStatus.Error -> item {
                ShinobiErrorCard(res.message, res.isApiKeyIssue, { onExplore(null) }, onOpenSettings)
            }
            is UiStatus.Success -> {
                val ins = res.data
                val compColor = when (ins.competitionLevel) {
                    "Low" -> JadeSuccess
                    "Medium" -> ChakraAmber
                    else -> SharinganRed
                }
                item {
                    NeonGlassCard(accent = ChakraOrange) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ins.query.uppercase(), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                                Text("Sample: ${ins.sampleSize} live YouTube videos", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onSaveKeyword(ins.query, "Opp ${ins.opportunityScore}/100 • ${ins.competitionLevel}") }, border = BorderStroke(1.dp, SharinganRed), shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Rounded.Bookmark, contentDescription = "Save keyword", tint = SharinganRed, modifier = Modifier.size(16.dp))
                                }
                                OutlinedButton(onClick = { onGenerateIdeas(ins.query) }, border = BorderStroke(1.dp, RinneganViolet), shape = RoundedCornerShape(10.dp)) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Ideas", tint = RinneganViolet, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip("Opportunity", "${ins.opportunityScore}/100", JadeSuccess, Modifier.weight(1f))
                            MetricChip("Competition", ins.competitionLevel, compColor, Modifier.weight(1f))
                            MetricChip("Relevance", "${ins.relevanceScore}/100", ChidoriCyan, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MetricChip("Avg Views", ShinobiAnalytics.formatCompact(ins.avgViews), ChakraOrange, Modifier.weight(1f))
                            MetricChip("Median Views", ShinobiAnalytics.formatCompact(ins.medianViews), ChakraAmber, Modifier.weight(1f))
                            MetricChip("Engagement", String.format("%.2f%%", ins.avgEngagementPct), RinneganViolet, Modifier.weight(1f))
                        }
                    }
                }

                item {
                    KeywordChipCard("RELATED KEYWORDS (EXTRACTED)", ins.relatedKeywords, ChidoriCyan) { onExplore(it) }
                }
                item {
                    KeywordChipCard("KEYWORD VARIATIONS", ins.variations, ChakraOrange) { onExplore(it) }
                }
                item {
                    BulletListCard("LONG-TAIL KEYWORDS", ins.longTailKeywords, RinneganViolet)
                }
                item {
                    BulletListCard("POPULAR QUESTIONS", ins.questions, ChidoriBlue)
                }
                item {
                    BulletListCard("SUGGESTED VIDEO TITLES", ins.titleIdeas, ChakraAmber)
                }
                item {
                    NeonGlassCard(accent = SharinganRed) {
                        Text("NICHE CLUSTERS", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = SharinganRed)
                        Spacer(modifier = Modifier.height(8.dp))
                        ins.nicheClusters.forEach { (cluster, terms) ->
                            Text(cluster, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                            Text(terms.joinToString("  •  "), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            Spacer(modifier = Modifier.height(6.dp))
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
private fun KeywordChipCard(title: String, items: List<String>, accent: Color, onClick: (String) -> Unit) {
    NeonGlassCard(accent = accent) {
        Text(title, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = accent)
        Spacer(modifier = Modifier.height(8.dp))
        if (items.isEmpty()) {
            Text("No extracted items available.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        } else {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { kw ->
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                        modifier = Modifier.clickable { onClick(kw) }
                    ) {
                        Text(kw, style = MaterialTheme.typography.labelSmall, color = TextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun BulletListCard(title: String, items: List<String>, accent: Color) {
    NeonGlassCard(accent = accent) {
        Text(title, style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = accent)
        Spacer(modifier = Modifier.height(8.dp))
        items.forEach { item ->
            Text("• $item", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
