package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShinobiDarkColorScheme = darkColorScheme(
    primary = ChakraOrange,
    onPrimary = ObsidianVoid,
    primaryContainer = ChakraOrangeContainer,
    onPrimaryContainer = ChakraGold,
    secondary = ChidoriBlue,
    onSecondary = TextPrimary,
    secondaryContainer = ChidoriBlueContainer,
    onSecondaryContainer = ChidoriCyan,
    tertiary = RinneganViolet,
    onTertiary = TextPrimary,
    tertiaryContainer = RinneganContainer,
    onTertiaryContainer = RinneganLavender,
    error = SharinganRed,
    onError = TextPrimary,
    errorContainer = SharinganContainer,
    onErrorContainer = SharinganCrimson,
    background = ObsidianVoid,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianElevated,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle
)

val ShinobiShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun YouTubeRivankhandTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShinobiDarkColorScheme,
        typography = ShinobiTypography,
        shapes = ShinobiShapes,
        content = content
    )
}
