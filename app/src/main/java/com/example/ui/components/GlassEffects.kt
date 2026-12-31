package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassFxSettings
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureFrostWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class AmbientParticle(
    val xFraction: Float,
    val yFraction: Float,
    val radiusDp: Float,
    val speed: Float,
    val phase: Float,
    val alpha: Float
)

@Composable
fun AmbientGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val fx = LocalGlassFxSettings.current
    val palette = LocalGlassPalette.current
    val isPreview = LocalInspectionMode.current

    val transition = rememberInfiniteTransition(label = "ambient_backdrop")
    val drift by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_drift"
    )
    val particlePhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    val particles = remember {
        List(26) { i ->
            val seed = (i * 9301 + 49297) % 233280
            val r1 = seed / 233280f
            val r2 = ((seed * 31 + i * 17) % 233280) / 233280f
            AmbientParticle(
                xFraction = r1,
                yFraction = r2,
                radiusDp = 1.2f + (i % 3) * 0.9f,
                speed = 0.6f + (i % 4) * 0.25f,
                phase = (i * 0.37f) % 1f,
                alpha = 0.14f + (i % 5) * 0.06f
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // Subtle pre-rendered mesh art backdrop
        val previewPainter = if (isPreview) painterResource(R.drawable.img_ambient_mesh_1798713284532) else null
        AsyncImage(
            model = R.drawable.img_ambient_mesh_1798713284532,
            contentDescription = null,
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            alpha = 0.36f + fx.glowIntensity * 0.32f,
            modifier = Modifier.fillMaxSize()
        )

        // Live animated aurora glow orbs + floating particles + vignette
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val glow = fx.glowIntensity.coerceIn(0f, 1f)

            if (glow > 0.02f) {
                val orb1Center = Offset(
                    x = w * (0.18f + 0.14f * cos(drift)),
                    y = h * (0.14f + 0.08f * sin(drift))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbA.copy(alpha = 0.30f * glow),
                            Color.Transparent
                        ),
                        center = orb1Center,
                        radius = w * 0.72f
                    ),
                    center = orb1Center,
                    radius = w * 0.72f
                )

                val orb2Center = Offset(
                    x = w * (0.86f - 0.16f * sin(drift * 0.8f)),
                    y = h * (0.34f + 0.12f * cos(drift * 0.7f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbB.copy(alpha = 0.28f * glow),
                            Color.Transparent
                        ),
                        center = orb2Center,
                        radius = w * 0.68f
                    ),
                    center = orb2Center,
                    radius = w * 0.68f
                )

                val orb3Center = Offset(
                    x = w * (0.42f + 0.18f * cos(drift * 0.6f + 1.8f)),
                    y = h * (0.84f - 0.08f * sin(drift * 0.9f))
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            palette.orbC.copy(alpha = 0.26f * glow),
                            Color.Transparent
                        ),
                        center = orb3Center,
                        radius = w * 0.78f
                    ),
                    center = orb3Center,
                    radius = w * 0.78f
                )
            }

            if (fx.floatingParticles) {
                for (p in particles) {
                    val yProgress = (p.yFraction - particlePhase * p.speed + p.phase) % 1f
                    val yNorm = if (yProgress < 0f) yProgress + 1f else yProgress
                    val xWobble = sin((particlePhase + p.phase) * 2f * PI).toFloat() * 14.dp.toPx()
                    val pos = Offset(
                        x = (p.xFraction * w + xWobble).coerceIn(0f, w),
                        y = yNorm * h
                    )
                    drawCircle(
                        color = palette.primary.copy(alpha = p.alpha * (0.5f + 0.5f * glow)),
                        radius = p.radiusDp.dp.toPx(),
                        center = pos
                    )
                }
            }

            if (fx.cinemaVignette) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.42f)
                        ),
                        center = Offset(w * 0.5f, h * 0.45f),
                        radius = maxOf(w, h) * 0.76f
                    )
                )
            }
        }

        content()
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    highlighted: Boolean = false,
    accentColor: Color? = null,
    elevationAlpha: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val fx = LocalGlassFxSettings.current
    val palette = LocalGlassPalette.current
    val accent = accentColor ?: palette.primary

    val fillAlpha = (0.28f + fx.frostOpacity * 0.46f) * elevationAlpha
    val sheenAlpha = 0.08f + fx.frostOpacity * 0.08f

    val bgBrush = Brush.linearGradient(
        colors = listOf(
            PureFrostWhite.copy(alpha = if (highlighted) sheenAlpha + 0.05f else sheenAlpha),
            palette.surface.copy(alpha = fillAlpha),
            palette.background.copy(alpha = (fillAlpha + 0.10f).coerceAtMost(0.92f))
        )
    )

    val borderBrush = if (highlighted) {
        Brush.linearGradient(
            colors = listOf(
                accent.copy(alpha = 0.85f),
                palette.secondary.copy(alpha = 0.55f),
                PureFrostWhite.copy(alpha = 0.25f)
            )
        )
    } else if (fx.prismShimmer) {
        Brush.linearGradient(
            colors = listOf(
                PureFrostWhite.copy(alpha = 0.26f),
                palette.primary.copy(alpha = 0.16f),
                palette.secondary.copy(alpha = 0.14f),
                PureFrostWhite.copy(alpha = 0.06f)
            )
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                PureFrostWhite.copy(alpha = 0.18f),
                PureFrostWhite.copy(alpha = 0.05f)
            )
        )
    }

    val glowModifier = if (highlighted && fx.glowIntensity > 0.05f) {
        Modifier.drawBehind {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(accent.copy(alpha = 0.22f * fx.glowIntensity), Color.Transparent),
                    center = center,
                    radius = maxOf(size.width, size.height) * 0.72f
                ),
                radius = maxOf(size.width, size.height) * 0.72f
            )
        }
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .then(glowModifier)
            .clip(shape)
            .background(bgBrush, shape)
            .border(width = if (highlighted) 1.3.dp else 1.dp, brush = borderBrush, shape = shape),
        content = content
    )
}

@Composable
fun GlassBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = LocalGlassPalette.current.primary,
    showPulseDot: Boolean = false
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(color.copy(alpha = 0.18f))
            .border(0.8.dp, color.copy(alpha = 0.55f), RoundedCornerShape(50))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        if (showPulseDot) {
            PulsingLiveDot(color = color, size = 6.dp)
            Spacer(Modifier.width(5.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color.copy(alpha = 1f),
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PulsingLiveDot(
    color: Color = LiveCrimson,
    size: Dp = 7.dp
) {
    val transition = rememberInfiniteTransition(label = "live_dot")
    val alpha by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(color.copy(alpha = alpha))
    )
}

@Composable
fun BrandWordmark(modifier: Modifier = Modifier) {
    val palette = LocalGlassPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(
                    Brush.linearGradient(
                        listOf(palette.primary, palette.secondary)
                    )
                )
                .border(
                    1.dp,
                    PureFrostWhite.copy(alpha = 0.45f),
                    RoundedCornerShape(11.dp)
                )
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                tint = palette.background,
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(Modifier.width(10.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = "akshx",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 23.sp,
                letterSpacing = (-0.8).sp,
                color = PureFrostWhite
            )
            Text(
                text = "tv",
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 23.sp,
                letterSpacing = (-0.6).sp,
                color = palette.primary
            )
        }
    }
}
