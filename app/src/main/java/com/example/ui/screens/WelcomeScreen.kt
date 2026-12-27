package com.example.ui.screens

import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Whatsapp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.ChakraAmber
import com.example.ui.theme.ChakraOrange
import com.example.ui.theme.ChidoriBlue
import com.example.ui.theme.ChidoriCyan
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RinneganViolet
import com.example.ui.theme.SharinganRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WhatsAppGreen

@Composable
fun WelcomeScreen(
    lowAnimation: Boolean,
    onEnter: () -> Unit,
    onWhatsAppClick: () -> Unit
) {
    val previewMode = LocalInspectionMode.current
    val pulseTransition = rememberInfiniteTransition(label = "welcome_pulse")
    val glowScale by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (lowAnimation) 1f else 1.045f,
        animationSpec = infiniteRepeatable(tween(1900, easing = EaseInOutSine), RepeatMode.Reverse),
        label = "glow_scale"
    )
    val logoScale by pulseTransition.animateFloat(
        initialValue = 0.98f,
        targetValue = if (lowAnimation) 0.98f else 1.02f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "logo_scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top Brand Identity
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.5.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, ChakraOrange, SharinganRed, ChidoriBlue, Color.Transparent)
                        )
                    )
            )
            Spacer(modifier = Modifier.height(16.dp))

            val previewPainter = if (previewMode) painterResource(R.drawable.img_emblem_ninja) else null
            Box(
                modifier = Modifier
                    .scale(logoScale)
                    .size(78.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.sweepGradient(
                            listOf(ChakraOrange, SharinganRed, RinneganViolet, ChidoriBlue, ChakraOrange)
                        ),
                        shape = CircleShape
                    )
                    .padding(3.dp)
            ) {
                AsyncImage(
                    model = R.drawable.img_emblem_ninja,
                    contentDescription = stringResource(R.string.cd_app_logo),
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = stringResource(R.string.brand_title),
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 24.sp,
                    letterSpacing = 2.2.sp
                ),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.brand_subtitle),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 14.sp,
                    letterSpacing = 3.2.sp
                ),
                color = ChakraAmber,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(listOf(ChakraOrange, RinneganViolet, ChidoriCyan))
                    )
            )
        }

        // Open Center revealing the cinematic Naruto & Sasuke inspired dual ninja artwork!
        Spacer(modifier = Modifier.weight(1f))

        // Bottom CTA & WhatsApp Contact
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.brand_powered),
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.6.sp),
                color = ChidoriCyan.copy(alpha = 0.9f),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Glowing ENTER Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(glowScale)
                    .shadow(18.dp, RoundedCornerShape(16.dp), spotColor = ChakraOrange, ambientColor = ChidoriBlue)
                    .clip(RoundedCornerShape(16.dp))
                    .clickable(onClick = onEnter)
                    .testTag("enter_app_button"),
                shape = RoundedCornerShape(16.dp),
                color = Color.Transparent,
                border = BorderStroke(
                    width = 1.5.dp,
                    brush = Brush.horizontalGradient(listOf(ChakraAmber, SharinganRed, ChidoriCyan))
                )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ChakraOrange.copy(alpha = 0.95f),
                                    SharinganRed.copy(alpha = 0.92f),
                                    ChidoriBlue.copy(alpha = 0.95f)
                                )
                            )
                        )
                        .padding(vertical = 15.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = stringResource(R.string.enter_button),
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = 18.sp,
                                letterSpacing = 4.sp,
                                fontWeight = FontWeight.ExtraBold
                            ),
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = TextPrimary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Official WhatsApp Contact Pill
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onWhatsAppClick)
                    .testTag("welcome_whatsapp_button"),
                shape = RoundedCornerShape(50),
                color = ObsidianVoid.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, WhatsAppGreen.copy(alpha = 0.6f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Whatsapp,
                        contentDescription = stringResource(R.string.cd_whatsapp_button),
                        tint = WhatsAppGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "WhatsApp: ${stringResource(R.string.whatsapp_display)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
