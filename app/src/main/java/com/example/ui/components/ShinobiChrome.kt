package com.example.ui.components

import android.os.Build
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Whatsapp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.model.AccentRole
import com.example.model.BackgroundMode
import com.example.model.VideoItem
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraGold
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TextTertiary
import com.example.ui.theme.WhatsAppGreen
import com.example.util.ShinobiAnalytics
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

fun accentColorFor(role: AccentRole): Color = when (role) {
    AccentRole.ORANGE -> ChakraOrange
    AccentRole.BLUE -> ChidoriBlue
    AccentRole.RED -> SharinganRed
    AccentRole.PURPLE -> RinneganViolet
}

@Composable
fun ShinobiDynamicBackground(
    mode: BackgroundMode,
    isWelcome: Boolean,
    innerOpacity: Float,
    blurEnabled: Boolean,
    lowAnimation: Boolean,
    modifier: Modifier = Modifier
) {
    val targetAlpha = if (isWelcome) 0.92f else innerOpacity.coerceIn(0.08f, 0.18f)
    val shouldBlur = !isWelcome && blurEnabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val previewMode = LocalInspectionMode.current

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ObsidianVoid)
    ) {
        Crossfade(
            targetState = mode,
            animationSpec = tween(durationMillis = if (lowAnimation) 150 else 550),
            label = "bg_mode_crossfade"
        ) { activeMode ->
            val resId = when (activeMode) {
                BackgroundMode.DUO -> R.drawable.img_bg_duo
                BackgroundMode.KURAMA -> R.drawable.img_bg_kurama
                BackgroundMode.THUNDER -> R.drawable.img_bg_thunder
                BackgroundMode.DARK_NINJA -> null
            }
            if (resId != null) {
                val previewPainter = if (previewMode) painterResource(resId) else null
                AsyncImage(
                    model = resId,
                    contentDescription = stringResource(R.string.cd_background_art),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(targetAlpha)
                        .then(if (shouldBlur) Modifier.blur(12.dp) else Modifier)
                )
            }
        }

        // Translucent dark obsidian overlay to keep typography crisp inside menus
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = if (isWelcome) listOf(
                            ObsidianVoid.copy(alpha = 0.78f),
                            ObsidianVoid.copy(alpha = 0.22f),
                            ObsidianVoid.copy(alpha = 0.35f),
                            ObsidianVoid.copy(alpha = 0.92f)
                        ) else listOf(
                            ObsidianVoid.copy(alpha = 0.88f),
                            ObsidianVoid.copy(alpha = 0.76f),
                            ObsidianVoid.copy(alpha = 0.88f)
                        )
                    )
                )
        )

        // Subtle animated ninja energy particles & lightning arcs
        if (!lowAnimation) {
            ShinobiChakraCanvas(
                isWelcome = isWelcome,
                mode = mode,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun ShinobiChakraCanvas(
    isWelcome: Boolean,
    mode: BackgroundMode,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "chakra_anim")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Restart),
        label = "phase"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    val seeds = remember {
        List(20) { idx ->
            Triple((idx * 0.173f) % 1f, (idx * 0.319f) % 1f, 1.5f + (idx % 4) * 1.1f)
        }
    }

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val baseAlpha = if (isWelcome) 0.58f else 0.18f

        // Subtle dual ambient glows
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ChakraOrange.copy(alpha = baseAlpha * 0.25f * pulse), Color.Transparent),
                center = Offset(w * 0.15f, h * 0.45f),
                radius = w * 0.6f
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ChidoriBlue.copy(alpha = baseAlpha * 0.25f * pulse), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.40f),
                radius = w * 0.6f
            )
        )

        // Floating orange chakra embers & blue/violet sparks
        seeds.forEachIndexed { idx, (sx, sy, rad) ->
            val y = ((sy - phase * (0.4f + (idx % 3) * 0.25f)) % 1f + 1f) % 1f * h
            val x = sx * w + sin((phase * 2 * PI + idx).toDouble()).toFloat() * 14f
            val color = when {
                mode == BackgroundMode.KURAMA -> if (idx % 2 == 0) ChakraOrange else ChakraGold
                mode == BackgroundMode.THUNDER -> if (idx % 2 == 0) ChidoriCyan else RinneganViolet
                idx % 3 == 0 -> ChakraOrange
                idx % 3 == 1 -> ChidoriCyan
                else -> RinneganViolet
            }
            drawCircle(
                color = color.copy(alpha = baseAlpha * (0.5f + 0.5f * pulse)),
                radius = rad.dp.toPx(),
                center = Offset(x, y)
            )
        }

        // Welcome screen geometric arcane energy ring
        if (isWelcome) {
            val center = Offset(w / 2f, h * 0.42f)
            val radius = (w * 0.36f)
            drawCircle(
                color = SharinganRed.copy(alpha = 0.14f * pulse),
                radius = radius,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )
            val arcAngle = phase * 360f
            for (i in 0 until 3) {
                val radAngle = Math.toRadians((arcAngle + i * 120f).toDouble())
                val px = center.x + (cos(radAngle) * radius).toFloat()
                val py = center.y + (sin(radAngle) * radius).toFloat()
                drawCircle(
                    color = (if (i == 0) ChakraOrange else if (i == 1) ChidoriCyan else SharinganRed).copy(alpha = 0.55f),
                    radius = 4.dp.toPx(),
                    center = Offset(px, py)
                )
            }
            // Faint diagonal lightning strand
            val bolt = Path().apply {
                moveTo(w * 0.88f, h * 0.12f)
                lineTo(w * 0.78f, h * 0.24f)
                lineTo(w * 0.84f, h * 0.28f)
                lineTo(w * 0.72f, h * 0.42f)
            }
            drawPath(
                path = bolt,
                color = ChidoriCyan.copy(alpha = (0.08f + 0.22f * pulse) * if (mode == BackgroundMode.KURAMA) 0.2f else 1f),
                style = Stroke(width = 1.4.dp.toPx())
            )
        }
    }
}

@Composable
fun ShinobiTopHeader(
    onOpenMenu: () -> Unit,
    onWhatsAppClick: () -> Unit,
    soundEnabled: Boolean,
    onToggleSound: () -> Unit,
    screenLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val previewMode = LocalInspectionMode.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ObsidianVoid.copy(alpha = 0.88f))
    ) {
        // Top glowing horizontal chakra/lightning line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(2.5.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ChakraOrange, SharinganRed, RinneganViolet, ChidoriBlue)
                    )
                )
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onOpenMenu,
                modifier = Modifier.testTag("open_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = stringResource(R.string.cd_menu_button),
                    tint = TextPrimary
                )
            }

            // Ninja Emblem Logo
            val previewPainter = if (previewMode) painterResource(R.drawable.img_emblem_ninja) else null
            AsyncImage(
                model = R.drawable.img_emblem_ninja,
                contentDescription = stringResource(R.string.cd_app_logo),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .border(
                        width = 1.2.dp,
                        brush = Brush.linearGradient(listOf(ChakraOrange, ChidoriBlue)),
                        shape = CircleShape
                    )
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.brand_title),
                    style = MaterialTheme.typography.displayMedium.copy(fontSize = 15.sp, letterSpacing = 1.2.sp),
                    color = TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = screenLabel ?: stringResource(R.string.brand_subtitle),
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.1.sp),
                    color = ChakraAmber,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            IconButton(
                onClick = onToggleSound,
                modifier = Modifier.testTag("sound_toggle_button")
            ) {
                Icon(
                    imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = stringResource(R.string.cd_sound_toggle),
                    tint = if (soundEnabled) ChidoriCyan else TextTertiary,
                    modifier = Modifier.size(21.dp)
                )
            }

            IconButton(
                onClick = onWhatsAppClick,
                modifier = Modifier.testTag("whatsapp_header_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Whatsapp,
                    contentDescription = stringResource(R.string.cd_whatsapp_button),
                    tint = WhatsAppGreen,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Bottom subtle horizontal separator line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            ChakraOrange.copy(alpha = 0.7f),
                            ChidoriBlue.copy(alpha = 0.7f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

@Composable
fun NeonGlassCard(
    modifier: Modifier = Modifier,
    accent: Color = ChakraOrange,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(14.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(16.dp)
    val borderBrush = Brush.linearGradient(
        colors = listOf(accent.copy(alpha = 0.65f), accent.copy(alpha = 0.16f), ChidoriBlue.copy(alpha = 0.25f))
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = ObsidianCard,
        border = BorderStroke(1.dp, borderBrush)
    ) {
        Column(modifier = Modifier.padding(contentPadding), content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    accent: Color = ChakraOrange,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title.uppercase(),
                    style = MaterialTheme.typography.labelLarge,
                    color = TextPrimary
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun ShinobiShimmerList(count: Int = 4) {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val shift by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(tween(1150, easing = LinearEasing), RepeatMode.Restart),
        label = "shift"
    )
    val brush = Brush.linearGradient(
        colors = listOf(
            ObsidianElevated.copy(alpha = 0.65f),
            ChakraOrange.copy(alpha = 0.16f),
            ChidoriBlue.copy(alpha = 0.18f),
            ObsidianElevated.copy(alpha = 0.65f)
        ),
        start = Offset(shift - 300f, 0f),
        end = Offset(shift + 300f, 0f)
    )
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        repeat(count) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(92.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(brush)
            )
        }
    }
}

@Composable
fun ShinobiEmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    accent: Color = ChidoriBlue,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    NeonGlassCard(accent = accent) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f))
                    .border(1.dp, accent.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(28.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(text = title, style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = ObsidianVoid),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(actionLabel, style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}

@Composable
fun ShinobiErrorCard(
    message: String,
    isApiKeyIssue: Boolean,
    onRetry: (() -> Unit)? = null,
    onOpenSettings: (() -> Unit)? = null
) {
    NeonGlassCard(accent = SharinganRed) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Rounded.ErrorOutline,
                contentDescription = "Error",
                tint = SharinganRed,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isApiKeyIssue) "API KEY REQUIRED" else "REQUEST FAILED",
                    style = MaterialTheme.typography.labelLarge,
                    color = SharinganRed
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (isApiKeyIssue && onOpenSettings != null) {
                        Button(
                            onClick = onOpenSettings,
                            colors = ButtonDefaults.buttonColors(containerColor = ChakraOrange, contentColor = ObsidianVoid),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Configure API")
                        }
                    }
                    if (onRetry != null) {
                        OutlinedButton(
                            onClick = onRetry,
                            border = BorderStroke(1.dp, ChidoriBlue.copy(alpha = 0.6f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text("Retry", color = ChidoriCyan)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MetricChip(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(0.8.dp, accent.copy(alpha = 0.4f))
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
            Text(value, style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold), color = TextPrimary, maxLines = 1)
            Text(label, style = MaterialTheme.typography.labelSmall, color = accent, maxLines = 1)
        }
    }
}

@Composable
fun VideoResultCard(
    video: VideoItem,
    isSaved: Boolean,
    onToggleSave: () -> Unit,
    onAnalyze: () -> Unit,
    onSeoAudit: () -> Unit,
    onOpenUrl: () -> Unit
) {
    NeonGlassCard(accent = ChakraOrange, contentPadding = PaddingValues(12.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .clip(RoundedCornerShape(12.dp))
                .background(ObsidianElevated)
                .clickable(onClick = onAnalyze)
        ) {
            AsyncImage(
                model = video.thumbnailHighUrl.ifBlank { video.thumbnailUrl },
                contentDescription = stringResource(R.string.cd_video_thumbnail),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp),
                shape = RoundedCornerShape(6.dp),
                color = ObsidianVoid.copy(alpha = 0.86f)
            ) {
                Text(
                    text = ShinobiAnalytics.formatDuration(video.durationSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                )
            }
            if (video.thumbnailWidth > 0) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp),
                    shape = RoundedCornerShape(6.dp),
                    color = ChidoriBlue.copy(alpha = 0.82f)
                ) {
                    Text(
                        text = "${video.thumbnailWidth}x${video.thumbnailHeight}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextPrimary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = video.title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = "${video.channelTitle}  •  ${ShinobiAnalytics.formatPublishedDate(video.publishedAt)}",
            style = MaterialTheme.typography.bodySmall,
            color = ChakraAmber,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InlineStat(Icons.Outlined.Visibility, ShinobiAnalytics.formatCompact(video.viewCount), TextPrimary)
            InlineStat(Icons.Outlined.ThumbUp, video.likeCount?.let { ShinobiAnalytics.formatCompact(it) } ?: "N/A", ChidoriCyan)
            InlineStat(Icons.Outlined.ChatBubbleOutline, video.commentCount?.let { ShinobiAnalytics.formatCompact(it) } ?: "N/A", RinneganViolet)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = onAnalyze,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, ChakraOrange.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Analytics, contentDescription = null, tint = ChakraOrange, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Analyze", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }
                OutlinedButton(
                    onClick = onSeoAudit,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, RinneganViolet.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = RinneganViolet, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("SEO", style = MaterialTheme.typography.labelSmall, color = TextPrimary)
                }
            }
            Row {
                IconButton(onClick = onToggleSave) {
                    Icon(
                        imageVector = if (isSaved) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = if (isSaved) "Remove bookmark" else "Save video",
                        tint = if (isSaved) SharinganRed else TextSecondary
                    )
                }
                IconButton(onClick = onOpenUrl) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                        contentDescription = "Open video on YouTube",
                        tint = ChidoriCyan
                    )
                }
            }
        }
    }
}

@Composable
private fun InlineStat(icon: ImageVector, text: String, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
    }
}
