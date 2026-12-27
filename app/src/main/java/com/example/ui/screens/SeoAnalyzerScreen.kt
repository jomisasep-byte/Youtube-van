package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.JadeSuccess
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianOutline
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SeoAnalyzerScreen(
    state: ShinobiMainState,
    onUpdateFields: (String?, String?, String?, String?, String?) -> Unit,
    onCalculate: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("SEO Analyzer", "Transparent weighted 0–100 YouTube rubric", RinneganViolet)
            Spacer(modifier = Modifier.height(10.dp))
            NeonGlassCard(accent = RinneganViolet) {
                SeoTextField("Video Title", state.seoTitleInput, "e.g. Tutorial Android Studio Pemula 2026") {
                    onUpdateFields(it, null, null, null, null)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SeoTextField("Primary Keyword", state.seoPrimaryKeyword, "e.g. Tutorial Android Studio") {
                    onUpdateFields(null, it, null, null, null)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SeoTextField("Supporting Keywords (comma separated)", state.seoSecondaryKeywords, "kotlin, compose, apk") {
                    onUpdateFields(null, null, it, null, null)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SeoTextField("Video Description", state.seoDescriptionInput, "Include summary, timestamps (0:00), and #hashtags", singleLine = false) {
                    onUpdateFields(null, null, null, it, null)
                }
                Spacer(modifier = Modifier.height(8.dp))
                SeoTextField("Tags (comma separated)", state.seoTagsInput, "android, kotlin, jetpack compose") {
                    onUpdateFields(null, null, null, null, it)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onCalculate,
                    colors = ButtonDefaults.buttonColors(containerColor = RinneganViolet, contentColor = TextPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("seo_calculate_button")
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Calculate SEO Score", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        state.seoAuditResult?.let { audit ->
            val scoreColor = when {
                audit.totalScore >= 80 -> JadeSuccess
                audit.totalScore >= 60 -> ChakraAmber
                else -> SharinganRed
            }
            item {
                NeonGlassCard(accent = scoreColor) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Box(modifier = Modifier.size(104.dp), contentAlignment = Alignment.Center) {
                            Canvas(modifier = Modifier.size(96.dp)) {
                                val stroke = 10.dp.toPx()
                                drawArc(
                                    color = ObsidianElevated,
                                    startAngle = -90f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(stroke, cap = StrokeCap.Round),
                                    topLeft = Offset(stroke / 2, stroke / 2),
                                    size = Size(size.width - stroke, size.height - stroke)
                                )
                                drawArc(
                                    color = scoreColor,
                                    startAngle = -90f,
                                    sweepAngle = (audit.totalScore / 100f) * 360f,
                                    useCenter = false,
                                    style = Stroke(stroke, cap = StrokeCap.Round),
                                    topLeft = Offset(stroke / 2, stroke / 2),
                                    size = Size(size.width - stroke, size.height - stroke)
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${audit.totalScore}", style = MaterialTheme.typography.displayMedium.copy(fontSize = 24.sp), color = scoreColor)
                                Text("/100", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text("SEO SCORE: ${audit.totalScore}/100", style = MaterialTheme.typography.labelLarge, color = scoreColor)
                            Text(audit.grade, style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold), color = TextPrimary)
                            Text(audit.targetTitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 2)
                        }
                    }
                }
            }

            items(audit.criteria, key = { it.label }) { c ->
                val ratio = if (c.maxScore > 0) c.score.toFloat() / c.maxScore else 0f
                val color = when (c.status) {
                    "Strong" -> JadeSuccess
                    "Fair" -> ChakraAmber
                    else -> SharinganRed
                }
                NeonGlassCard(accent = color, contentPadding = PaddingValues(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(c.label, style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text("${c.score}/${c.maxScore}", style = MaterialTheme.typography.labelMedium, color = color)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)),
                        color = color,
                        trackColor = ObsidianElevated
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(c.detail, style = MaterialTheme.typography.labelSmall, color = ChidoriCyan)
                    Text(c.recommendation, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }

            item {
                NeonGlassCard(accent = ChakraOrange) {
                    Text("ACTIONABLE FIXES", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                    Spacer(modifier = Modifier.height(8.dp))
                    audit.topFixes.forEach { fix ->
                        Text("• $fix", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SeoTextField(
    label: String,
    value: String,
    placeholder: String,
    singleLine: Boolean = true,
    onValueChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = TextSecondary) },
        placeholder = { Text(placeholder, color = TextSecondary.copy(alpha = 0.7f)) },
        singleLine = singleLine,
        minLines = if (singleLine) 1 else 3,
        maxLines = if (singleLine) 1 else 5,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = RinneganViolet,
            unfocusedBorderColor = ObsidianOutline,
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = ObsidianElevated.copy(alpha = 0.7f),
            unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    )
}
