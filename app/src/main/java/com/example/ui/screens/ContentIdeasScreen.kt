package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.ShinobiEmptyState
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ContentIdeasScreen(
    state: ShinobiMainState,
    onSeedChange: (String) -> Unit,
    onGenerate: () -> Unit
) {
    val context = LocalContext.current
    val keyboard = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Content Ideas", "Data-grounded titles, concepts, scripts & series", ChakraOrange)
            Spacer(modifier = Modifier.height(10.dp))
            NeonGlassCard(accent = ChakraOrange) {
                OutlinedTextField(
                    value = state.ideasSeedInput,
                    onValueChange = onSeedChange,
                    placeholder = { Text("Topic or keyword (e.g. Islamic motivation)", color = TextSecondary) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = {
                        keyboard?.hide()
                        onGenerate()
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
                    modifier = Modifier.fillMaxWidth().testTag("ideas_seed_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = {
                        keyboard?.hide()
                        onGenerate()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ChakraOrange, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("ideas_generate_button")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Generate Content Blueprint", style = MaterialTheme.typography.labelLarge)
                }
            }
        }

        item {
            NeonGlassCard(accent = ChidoriBlue, contentPadding = PaddingValues(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = ChidoriCyan, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Structured locally from your fetched YouTube keywords and channel data. No idea is guaranteed to go viral.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }

        val bundle = state.contentIdeas
        if (bundle == null) {
            item {
                ShinobiEmptyState(
                    icon = Icons.Rounded.AutoAwesome,
                    title = "Build Your Next Upload Plan",
                    message = "Enter any topic or pull from a researched keyword/channel to produce title frameworks, concepts, description templates, hashtags, and a 4-part series.",
                    accent = ChakraOrange
                )
            }
        } else {
            item {
                NeonGlassCard(accent = ChakraAmber) {
                    Text("TITLE IDEAS", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                    Spacer(modifier = Modifier.height(8.dp))
                    bundle.titleIdeas.forEachIndexed { idx, t ->
                        Text("${idx + 1}. $t", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(5.dp))
                    }
                }
            }
            item {
                NeonGlassCard(accent = ChidoriBlue) {
                    Text("VIDEO CONCEPTS", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChidoriCyan)
                    Spacer(modifier = Modifier.height(8.dp))
                    bundle.videoConcepts.forEach { c ->
                        Text("• $c", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
            item {
                NeonGlassCard(accent = RinneganViolet) {
                    Text("HASHTAGS & KEYWORDS", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = RinneganViolet)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        bundle.hashtags.forEach { tag ->
                            Surface(shape = RoundedCornerShape(50), color = RinneganViolet.copy(alpha = 0.2f), border = BorderStroke(1.dp, RinneganViolet.copy(alpha = 0.5f))) {
                                Text(tag, style = MaterialTheme.typography.labelSmall, color = TextPrimary, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                            }
                        }
                    }
                }
            }
            item {
                NeonGlassCard(accent = SharinganRed) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("DESCRIPTION TEMPLATE", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = SharinganRed)
                        OutlinedButton(
                            onClick = {
                                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                cm.setPrimaryClip(ClipData.newPlainText("Description", bundle.descriptionTemplate))
                                Toast.makeText(context, "Description template copied!", Toast.LENGTH_SHORT).show()
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, SharinganRed.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = SharinganRed, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Copy", style = MaterialTheme.typography.labelSmall, color = SharinganRed)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(bundle.descriptionTemplate, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            item {
                NeonGlassCard(accent = ChakraOrange) {
                    Text("4-PART CONTENT SERIES PLAN", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraOrange)
                    Spacer(modifier = Modifier.height(8.dp))
                    bundle.seriesPlan.forEach { ep ->
                        Text("• $ep", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                        Spacer(modifier = Modifier.height(5.dp))
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}
