package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppSettings
import com.example.model.BackgroundMode
import com.example.model.ExportFormat
import com.example.model.SoundCategory
import com.example.model.SoundSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shinobiDataStore: DataStore<Preferences> by preferencesDataStore(name = "rivankhand_prefs")

class PreferencesManager(private val context: Context) {

    private object Keys {
        val API_KEY_OVERRIDE = stringPreferencesKey("youtube_api_key_override")
        val BG_MODE = stringPreferencesKey("background_mode")
        val BG_OPACITY = floatPreferencesKey("background_opacity")
        val BLUR_ENABLED = booleanPreferencesKey("blur_enabled")
        val LOW_ANIMATION = booleanPreferencesKey("low_animation_mode")
        val DEFAULT_REGION = stringPreferencesKey("default_region")
        val DEFAULT_EXPORT = stringPreferencesKey("default_export_format")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SOUND_SILENT = booleanPreferencesKey("sound_silent_mode")
        val SOUND_VOLUME = floatPreferencesKey("sound_volume")
        val SOUND_CATEGORIES = stringSetPreferencesKey("sound_categories")
    }

    val settingsFlow: Flow<AppSettings> = context.shinobiDataStore.data.map { prefs ->
        val bgMode = prefs[Keys.BG_MODE]?.let { runCatching { BackgroundMode.valueOf(it) }.getOrNull() }
            ?: BackgroundMode.DUO
        val exportFormat = prefs[Keys.DEFAULT_EXPORT]?.let { runCatching { ExportFormat.valueOf(it) }.getOrNull() }
            ?: ExportFormat.PDF
        val enabledCatSet = prefs[Keys.SOUND_CATEGORIES]
            ?.mapNotNull { runCatching { SoundCategory.valueOf(it) }.getOrNull() }
            ?.toSet()
            ?: SoundCategory.entries.toSet()

        AppSettings(
            userApiKeyOverride = prefs[Keys.API_KEY_OVERRIDE].orEmpty(),
            backgroundMode = bgMode,
            backgroundOpacity = (prefs[Keys.BG_OPACITY] ?: 0.14f).coerceIn(0.08f, 0.18f),
            blurEnabled = prefs[Keys.BLUR_ENABLED] ?: true,
            lowAnimationMode = prefs[Keys.LOW_ANIMATION] ?: false,
            defaultRegion = prefs[Keys.DEFAULT_REGION] ?: "ID",
            defaultExportFormat = exportFormat,
            sound = SoundSettings(
                enabled = prefs[Keys.SOUND_ENABLED] ?: true,
                silentMode = prefs[Keys.SOUND_SILENT] ?: false,
                volume = (prefs[Keys.SOUND_VOLUME] ?: 0.65f).coerceIn(0f, 1f),
                enabledCategories = enabledCatSet
            )
        )
    }

    suspend fun setApiKeyOverride(key: String) {
        context.shinobiDataStore.edit { it[Keys.API_KEY_OVERRIDE] = key.trim() }
    }

    suspend fun setBackgroundMode(mode: BackgroundMode) {
        context.shinobiDataStore.edit { it[Keys.BG_MODE] = mode.name }
    }

    suspend fun setBackgroundOpacity(opacity: Float) {
        context.shinobiDataStore.edit { it[Keys.BG_OPACITY] = opacity.coerceIn(0.08f, 0.18f) }
    }

    suspend fun setBlurEnabled(enabled: Boolean) {
        context.shinobiDataStore.edit { it[Keys.BLUR_ENABLED] = enabled }
    }

    suspend fun setLowAnimationMode(enabled: Boolean) {
        context.shinobiDataStore.edit { it[Keys.LOW_ANIMATION] = enabled }
    }

    suspend fun setDefaultRegion(region: String) {
        context.shinobiDataStore.edit { it[Keys.DEFAULT_REGION] = region }
    }

    suspend fun setDefaultExportFormat(format: ExportFormat) {
        context.shinobiDataStore.edit { it[Keys.DEFAULT_EXPORT] = format.name }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.shinobiDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setSilentMode(silent: Boolean) {
        context.shinobiDataStore.edit { it[Keys.SOUND_SILENT] = silent }
    }

    suspend fun setSoundVolume(volume: Float) {
        context.shinobiDataStore.edit { it[Keys.SOUND_VOLUME] = volume.coerceIn(0f, 1f) }
    }

    suspend fun toggleSoundCategory(category: SoundCategory, enabled: Boolean) {
        context.shinobiDataStore.edit { prefs ->
            val current = prefs[Keys.SOUND_CATEGORIES]?.toMutableSet()
                ?: SoundCategory.entries.map { it.name }.toMutableSet()
            if (enabled) current.add(category.name) else current.remove(category.name)
            prefs[Keys.SOUND_CATEGORIES] = current
        }
    }
}
