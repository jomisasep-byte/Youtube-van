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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.Whatsapp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ApiKeySource
import com.example.model.AppSettings
import com.example.model.BackgroundMode
import com.example.model.ExportFormat
import com.example.model.SoundCategory
import com.example.ui.ShinobiMainState
import com.example.ui.components.NeonGlassCard
import com.example.ui.components.SectionHeader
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
import com.example.ui.theme.WhatsAppGreen

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    state: ShinobiMainState,
    settings: AppSettings,
    cacheCount: Int,
    onSaveApiKey: (String) -> Unit,
    onTestConnection: () -> Unit,
    onBackgroundMode: (BackgroundMode) -> Unit,
    onOpacityChange: (Float) -> Unit,
    onBlurToggle: (Boolean) -> Unit,
    onLowAnimationToggle: (Boolean) -> Unit,
    onSoundEnabled: (Boolean) -> Unit,
    onSilentMode: (Boolean) -> Unit,
    onSoundVolume: (Float) -> Unit,
    onToggleSoundCategory: (SoundCategory, Boolean) -> Unit,
    onPreviewSound: (SoundCategory) -> Unit,
    onDefaultRegion: (String) -> Unit,
    onDefaultExport: (ExportFormat) -> Unit,
    onClearCache: () -> Unit,
    onClearHistory: () -> Unit,
    onClearFavorites: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    var apiInput by remember(settings.userApiKeyOverride) { mutableStateOf(settings.userApiKeyOverride) }
    var showKey by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            SectionHeader("Settings", "API, visual aura, ninja sound & storage", ChidoriBlue)
        }

        // YouTube Data API v3 Configuration
        item {
            NeonGlassCard(accent = ChakraOrange) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Key, contentDescription = null, tint = ChakraOrange, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("YOUTUBE DATA API V3 CONFIGURATION", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = when (state.apiKeySource) {
                        ApiKeySource.BUILD_CONFIG -> "Active source: BuildConfig Secret (YOUTUBE_API_KEY). You can leave local override blank."
                        ApiKeySource.USER_OVERRIDE -> "Active source: Local Device API Key Override."
                        ApiKeySource.MISSING -> "No API key detected. Configure YOUTUBE_API_KEY in AI Studio Secrets or enter your existing key below."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = apiInput,
                    onValueChange = { apiInput = it },
                    label = { Text("Local API Key Override (Optional)", color = TextSecondary) },
                    singleLine = true,
                    visualTransformation = if (showKey) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(onClick = { showKey = !showKey }) {
                            Icon(if (showKey) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, contentDescription = "Toggle key visibility", tint = TextSecondary)
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ChakraOrange,
                        unfocusedBorderColor = ObsidianOutline,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedContainerColor = ObsidianElevated.copy(alpha = 0.7f),
                        unfocusedContainerColor = ObsidianElevated.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_api_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onSaveApiKey(apiInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = ChakraOrange, contentColor = ObsidianVoid),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("settings_save_api_button")
                    ) {
                        Text("Save Key")
                    }
                    OutlinedButton(
                        onClick = onTestConnection,
                        border = BorderStroke(1.dp, ChidoriBlue),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.weight(1f).testTag("settings_test_api_button")
                    ) {
                        Text(if (state.isTestingConnection) "Testing..." else "Test API", color = ChidoriCyan)
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    state.connectionStatusText,
                    style = MaterialTheme.typography.labelSmall,
                    color = when (state.connectionStatusOk) {
                        true -> JadeSuccess
                        false -> SharinganRed
                        null -> TextSecondary
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Security note: Client-side API keys in Android APKs can be extracted via decompilation. Restrict your key by package name/API scope in Google Cloud Console or use a backend proxy for public distribution.",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
        }

        // Background & Visual Effects
        item {
            NeonGlassCard(accent = ChidoriBlue) {
                Text("THEME & DYNAMIC BACKGROUND", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChidoriCyan)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BackgroundMode.entries.forEach { mode ->
                        FilterChip(
                            selected = settings.backgroundMode == mode,
                            onClick = { onBackgroundMode(mode) },
                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = ChidoriBlue.copy(alpha = 0.35f), selectedLabelColor = TextPrimary)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Menu Background Transparency: ${(settings.backgroundOpacity * 100).toInt()}% (8%–18%)", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Slider(
                    value = settings.backgroundOpacity,
                    onValueChange = onOpacityChange,
                    valueRange = 0.08f..0.18f,
                    colors = SliderDefaults.colors(thumbColor = ChakraOrange, activeTrackColor = ChakraOrange)
                )
                SettingsToggleRow("Blur Background Inside Menus", settings.blurEnabled, onBlurToggle)
                SettingsToggleRow("Low Animation Mode (Battery Saver)", settings.lowAnimationMode, onLowAnimationToggle)
            }
        }

        // Ninja Sound System
        item {
            NeonGlassCard(accent = RinneganViolet) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = RinneganViolet, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("NINJA SOUND SYSTEM (ORIGINAL SYNTH)", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = RinneganViolet)
                }
                Spacer(modifier = Modifier.height(6.dp))
                SettingsToggleRow("Sound Effects Master ON/OFF", settings.sound.enabled, onSoundEnabled)
                SettingsToggleRow("Silent Mode (Mute All)", settings.sound.silentMode, onSilentMode)
                Text("Volume: ${(settings.sound.volume * 100).toInt()}%", style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                Slider(
                    value = settings.sound.volume,
                    onValueChange = onSoundVolume,
                    valueRange = 0f..1f,
                    colors = SliderDefaults.colors(thumbColor = RinneganViolet, activeTrackColor = RinneganViolet)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("SOUND CATEGORIES (TAP CHIP TO PREVIEW)", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                Spacer(modifier = Modifier.height(4.dp))
                SoundCategory.entries.forEach { cat ->
                    val enabled = cat in settings.sound.enabledCategories
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(
                            onClick = { onPreviewSound(cat) },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                            border = BorderStroke(1.dp, RinneganViolet.copy(alpha = 0.45f)),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(cat.label, style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                        }
                        Switch(
                            checked = enabled,
                            onCheckedChange = { onToggleSoundCategory(cat, it) },
                            colors = SwitchDefaults.colors(checkedThumbColor = RinneganViolet, checkedTrackColor = RinneganViolet.copy(alpha = 0.4f))
                        )
                    }
                }
            }
        }

        // Defaults & Data Management
        item {
            NeonGlassCard(accent = ChakraAmber) {
                Text("DEFAULTS & STORAGE MANAGEMENT", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = ChakraAmber)
                Spacer(modifier = Modifier.height(6.dp))
                Text("Default Region", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("ID", "US", "JP", "GB", "SG").forEach { r ->
                        FilterChip(selected = settings.defaultRegion == r, onClick = { onDefaultRegion(r) }, label = { Text(r, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text("Default Export Format", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ExportFormat.entries.forEach { f ->
                        FilterChip(selected = settings.defaultExportFormat == f, onClick = { onDefaultExport(f) }, label = { Text(f.name, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = onClearCache, border = BorderStroke(1.dp, ChidoriBlue), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Text("Cache ($cacheCount)", style = MaterialTheme.typography.labelSmall, color = ChidoriCyan)
                    }
                    OutlinedButton(onClick = onClearHistory, border = BorderStroke(1.dp, ChakraOrange), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.DeleteSweep, contentDescription = null, tint = ChakraOrange, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("History", style = MaterialTheme.typography.labelSmall, color = ChakraOrange)
                    }
                    OutlinedButton(onClick = onClearFavorites, border = BorderStroke(1.dp, SharinganRed), shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                        Text("Saved", style = MaterialTheme.typography.labelSmall, color = SharinganRed)
                    }
                }
            }
        }

        // About & Official WhatsApp Contact
        item {
            NeonGlassCard(accent = WhatsAppGreen) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = WhatsAppGreen, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("ABOUT APPLICATION", style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp), color = WhatsAppGreen)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(stringResource(R.string.brand_title), style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
                Text(stringResource(R.string.brand_subtitle), style = MaterialTheme.typography.labelSmall, color = ChakraAmber)
                Text(stringResource(R.string.brand_powered), style = MaterialTheme.typography.labelSmall, color = ChidoriCyan)
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onWhatsAppClick,
                    colors = ButtonDefaults.buttonColors(containerColor = WhatsAppGreen, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_whatsapp_button")
                ) {
                    Icon(Icons.Rounded.Whatsapp, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("WhatsApp Official: ${stringResource(R.string.whatsapp_display)}", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        item { Spacer(modifier = Modifier.height(16.dp)) }
    }
}

@Composable
private fun SettingsToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = ChakraOrange, checkedTrackColor = ChakraOrange.copy(alpha = 0.4f))
        )
    }
}
