package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.BrandWordmark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PlusJakartaFontFamily
import com.example.ui.theme.PureFrostWhite
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val HoloVoid = Color(0xFF03060E)
private val HoloElectricBlue = Color(0xFF2563EB)
private val HoloDeepBlue = Color(0xFF1D4ED8)
private val HoloCyan = Color(0xFF22D3EE)
private val HoloIceCyan = Color(0xFFA5F3FC)

private data class HoloParticle(
    val x: Float,
    val y: Float,
    val sizeDp: Float,
    val speed: Float,
    val phase: Float,
    val isCyan: Boolean
)

@Composable
fun DeveloperSplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isPreview = LocalInspectionMode.current

    // Reveal timeline animatables
    val portraitAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val portraitScale = remember { Animatable(if (isPreview) 1f else 1.08f) }
    val scanProgress = remember { Animatable(if (isPreview) 1f else 0f) }
    val haloAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val eyebrowAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val nameAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val nameOffsetY = remember { Animatable(if (isPreview) 0f else 34f) }
    val roleAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val dividerScale = remember { Animatable(if (isPreview) 1f else 0f) }
    val appMarkAlpha = remember { Animatable(if (isPreview) 1f else 0f) }
    val exitAlpha = remember { Animatable(1f) }

    val infiniteTransition = rememberInfiniteTransition(label = "holo_idle")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_drift"
    )

    val particles = remember {
        List(32) { i ->
            val seed = (i * 7919 + 104729) % 100000
            val r1 = seed / 100000f
            val r2 = ((seed * 37 + i * 29) % 100000) / 100000f
            HoloParticle(
                x = r1,
                y = r2,
                sizeDp = 1.2f + (i % 3) * 0.85f,
                speed = 0.45f + (i % 4) * 0.2f,
                phase = (i * 0.29f) % 1f,
                isCyan = i % 2 == 0
            )
        }
    }

    LaunchedEffect(Unit) {
        if (isPreview) return@LaunchedEffect

        // Stage 1: Halo rings & electric blue atmosphere ignite
        launch {
            haloAlpha.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }
        // Stage 2: Holographic vertical scanline reveals the real photograph
        delay(220)
        launch {
            portraitAlpha.animateTo(1f, tween(1150, easing = FastOutSlowInEasing))
        }
        launch {
            portraitScale.animateTo(1f, tween(1600, easing = FastOutSlowInEasing))
        }
        launch {
            scanProgress.animateTo(1f, tween(1450, easing = FastOutSlowInEasing))
        }

        // Stage 3: Developer branding typography glides into view
        delay(780)
        launch {
            eyebrowAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }
        delay(180)
        launch {
            nameAlpha.animateTo(1f, tween(680, easing = FastOutSlowInEasing))
        }
        launch {
            nameOffsetY.animateTo(0f, tween(720, easing = FastOutSlowInEasing))
        }
        delay(240)
        launch {
            dividerScale.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
        }
        launch {
            roleAlpha.animateTo(1f, tween(580, easing = FastOutSlowInEasing))
        }
        delay(260)
        launch {
            appMarkAlpha.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
        }

        // Hold for a majestic beat, then transition smoothly into AkshxTV
        delay(2150)
        exitAlpha.animateTo(0f, tween(480, easing = FastOutSlowInEasing))
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer { alpha = exitAlpha.value }
            .background(HoloVoid)
            .testTag("developer_splash_screen")
    ) {
        // 1. Deep electric-blue & cyan atmospheric energy behind portrait
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = haloAlpha.value }
        ) {
            val w = size.width
            val h = size.height
            val focalCenter = Offset(w * 0.5f, h * 0.34f)

            // Wide electric-blue backdrop aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        HoloElectricBlue.copy(alpha = 0.42f * glowPulse),
                        HoloDeepBlue.copy(alpha = 0.22f * glowPulse),
                        Color.Transparent
                    ),
                    center = focalCenter,
                    radius = w * 0.92f
                ),
                center = focalCenter,
                radius = w * 0.92f
            )

            // Cyan inner halo right around head & shoulders
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        HoloCyan.copy(alpha = 0.34f * glowPulse),
                        Color.Transparent
                    ),
                    center = focalCenter,
                    radius = w * 0.54f
                ),
                center = focalCenter,
                radius = w * 0.54f
            )

            // Subtle horizon energy strip behind lower branding
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        HoloCyan.copy(alpha = 0.14f * glowPulse),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.78f),
                    radius = w * 0.70f
                )
            )
        }

        // 2. Original uploaded developer photograph seamlessly integrated full-bleed
        val previewPainter = if (isPreview) painterResource(R.drawable.img_developer_akash) else null
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    alpha = portraitAlpha.value
                    scaleX = portraitScale.value
                    scaleY = portraitScale.value
                }
        ) {
            AsyncImage(
                model = R.drawable.img_developer_akash,
                contentDescription = stringResource(R.string.splash_developer_name),
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                alignment = BiasAlignment(horizontalBias = 0f, verticalBias = -0.18f),
                modifier = Modifier.fillMaxSize()
            )

            // Subtle edge feathering (keeps face, glasses, hair 100% clear and natural!)
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                // Very subtle electric-blue/cyan edge rim wash strictly on far borders
                drawRect(
                    brush = Brush.horizontalGradient(
                        0.0f to HoloCyan.copy(alpha = 0.24f * glowPulse),
                        0.16f to Color.Transparent,
                        0.84f to Color.Transparent,
                        1.0f to HoloElectricBlue.copy(alpha = 0.26f * glowPulse)
                    ),
                    blendMode = BlendMode.Screen
                )

                // Soft dark top fade blending night sky smoothly into void
                drawRect(
                    brush = Brush.verticalGradient(
                        0.0f to HoloVoid.copy(alpha = 0.88f),
                        0.16f to HoloVoid.copy(alpha = 0.18f),
                        0.45f to Color.Transparent,
                        0.62f to HoloVoid.copy(alpha = 0.42f),
                        0.76f to HoloVoid.copy(alpha = 0.88f),
                        0.90f to HoloVoid.copy(alpha = 0.97f),
                        1.0f to HoloVoid
                    )
                )

                // Radial outer vignette so portrait floats natively in the splash space
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Transparent,
                            HoloVoid.copy(alpha = 0.68f)
                        ),
                        center = Offset(w * 0.5f, h * 0.36f),
                        radius = maxOf(w, h) * 0.56f
                    )
                )
            }
        }

        // 3. Holographic HUD rings, precision corner ticks, scanline reveal & particles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.35f)
            val baseRadius = minOf(w, h) * 0.39f
            val hAlpha = haloAlpha.value

            // Concentric holographic dashed arcs rotating slowly around the portrait
            if (hAlpha > 0.01f) {
                val outerR = baseRadius * 1.15f
                drawCircle(
                    color = HoloCyan.copy(alpha = 0.16f * hAlpha * glowPulse),
                    radius = outerR,
                    center = center,
                    style = Stroke(width = 1.dp.toPx())
                )

                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            HoloCyan.copy(alpha = 0.85f * hAlpha),
                            HoloElectricBlue.copy(alpha = 0.65f * hAlpha),
                            Color.Transparent
                        ),
                        center = center
                    ),
                    startAngle = ringRotation,
                    sweepAngle = 115f,
                    useCenter = false,
                    topLeft = Offset(center.x - outerR, center.y - outerR),
                    size = Size(outerR * 2f, outerR * 2f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )

                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            HoloElectricBlue.copy(alpha = 0.8f * hAlpha),
                            HoloIceCyan.copy(alpha = 0.55f * hAlpha),
                            Color.Transparent
                        ),
                        center = center
                    ),
                    startAngle = -ringRotation * 1.25f + 160f,
                    sweepAngle = 95f,
                    useCenter = false,
                    topLeft = Offset(center.x - baseRadius, center.y - baseRadius),
                    size = Size(baseRadius * 2f, baseRadius * 2f),
                    style = Stroke(width = 1.4.dp.toPx(), cap = StrokeCap.Round)
                )

                // Outer faint telemetry dots
                for (i in 0 until 8) {
                    val angle = ((ringRotation * 0.35f + i * 45f) * PI / 180.0)
                    val px = center.x + (outerR + 10.dp.toPx()) * cos(angle).toFloat()
                    val py = center.y + (outerR + 10.dp.toPx()) * sin(angle).toFloat()
                    drawCircle(
                        color = (if (i % 2 == 0) HoloCyan else HoloElectricBlue).copy(
                            alpha = 0.55f * hAlpha * glowPulse
                        ),
                        radius = if (i % 2 == 0) 2.2.dp.toPx() else 1.5.dp.toPx(),
                        center = Offset(px, py)
                    )
                }

                // Subtle holographic scanlines band across dark bottom area
                val scanStep = 6.dp.toPx()
                var sy = h * 0.62f
                while (sy < h) {
                    drawLine(
                        color = HoloCyan.copy(alpha = 0.028f * hAlpha),
                        start = Offset(0f, sy),
                        end = Offset(w, sy),
                        strokeWidth = 1f
                    )
                    sy += scanStep
                }
            }

            // Sweeping cyan holographic portrait reveal laser
            val sp = scanProgress.value
            if (sp > 0.01f && sp < 0.99f) {
                val scanY = h * sp
                val beamHeight = 84.dp.toPx()

                // Trailing glowing veil
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            HoloElectricBlue.copy(alpha = 0.16f),
                            HoloCyan.copy(alpha = 0.32f)
                        ),
                        startY = scanY - beamHeight,
                        endY = scanY
                    ),
                    topLeft = Offset(0f, scanY - beamHeight),
                    size = Size(w, beamHeight)
                )

                // Crisp core cyan laser line
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            HoloCyan,
                            HoloIceCyan,
                            HoloCyan,
                            Color.Transparent
                        )
                    ),
                    start = Offset(0f, scanY),
                    end = Offset(w, scanY),
                    strokeWidth = 2.5.dp.toPx()
                )

                // Unrevealed dark mask below laser line
                drawRect(
                    color = HoloVoid.copy(alpha = 0.94f),
                    topLeft = Offset(0f, scanY),
                    size = Size(w, h - scanY)
                )
            }

            // Floating electric-blue & cyan micro particles
            for (p in particles) {
                val progress = (p.y - particlePhase * p.speed + p.phase) % 1f
                val yNorm = if (progress < 0f) progress + 1f else progress
                val xDrift = sin((particlePhase + p.phase) * 2.0 * PI).toFloat() * 12.dp.toPx()
                drawCircle(
                    color = (if (p.isCyan) HoloCyan else HoloElectricBlue).copy(
                        alpha = 0.32f * hAlpha * glowPulse
                    ),
                    radius = p.sizeDp.dp.toPx(),
                    center = Offset((p.x * w + xDrift).coerceIn(0f, w), yNorm * h)
                )
            }
        }

        // 4. Subtle top Skip pill so users can enter immediately if desired
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .align(Alignment.TopCenter)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(haloAlpha.value * 0.85f)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(RoundedCornerShape(50))
                        .background(HoloCyan)
                )
                Spacer(Modifier.width(7.dp))
                Text(
                    text = "AKSHTV",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    letterSpacing = 2.6.sp,
                    color = HoloIceCyan.copy(alpha = 0.85f)
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .background(HoloVoid.copy(alpha = 0.45f))
                    .border(
                        0.8.dp,
                        HoloCyan.copy(alpha = 0.35f),
                        RoundedCornerShape(50)
                    )
                    .clickable(onClick = onFinished)
                    .padding(horizontal = 14.dp, vertical = 7.dp)
                    .testTag("splash_skip_button")
            ) {
                Text(
                    text = stringResource(R.string.splash_skip),
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = PureFrostWhite.copy(alpha = 0.88f)
                )
            }
        }

        // 5. Exact On-Screen Developer Branding seamlessly anchored over bottom fade
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp)
                .padding(bottom = 34.dp)
        ) {
            // Eyebrow
            Text(
                text = stringResource(R.string.splash_developed_by),
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 12.sp,
                letterSpacing = 4.2.sp,
                color = HoloCyan,
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = eyebrowAlpha.value }
            )

            Spacer(Modifier.height(10.dp))

            // Main highlighted developer name with luminous electric-blue/cyan glow
            Text(
                text = stringResource(R.string.splash_developer_name),
                style = TextStyle(
                    fontFamily = OutfitFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 38.sp,
                    lineHeight = 42.sp,
                    letterSpacing = 3.sp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            HoloIceCyan,
                            PureFrostWhite,
                            HoloCyan,
                            Color(0xFF60A5FA)
                        )
                    ),
                    shadow = Shadow(
                        color = HoloCyan.copy(alpha = 0.65f * glowPulse),
                        offset = Offset(0f, 0f),
                        blurRadius = 28f
                    )
                ),
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.graphicsLayer {
                    alpha = nameAlpha.value
                    translationY = nameOffsetY.value
                }
            )

            Spacer(Modifier.height(12.dp))

            // Expanding electric cyan beam divider
            Box(
                modifier = Modifier
                    .width(190.dp)
                    .height(1.5.dp)
                    .graphicsLayer {
                        scaleX = dividerScale.value
                        alpha = dividerScale.value
                    }
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                HoloElectricBlue,
                                HoloIceCyan,
                                HoloElectricBlue,
                                Color.Transparent
                            )
                        )
                    )
            )

            Spacer(Modifier.height(12.dp))

            // Exact role subtitle
            Text(
                text = stringResource(R.string.splash_developer_role),
                fontFamily = PlusJakartaFontFamily,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                letterSpacing = 0.8.sp,
                color = PureFrostWhite.copy(alpha = 0.88f),
                textAlign = TextAlign.Center,
                modifier = Modifier.graphicsLayer { alpha = roleAlpha.value }
            )

            Spacer(Modifier.height(26.dp))

            // Integrated app brand mark flowing directly into startup
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = appMarkAlpha.value * 0.94f }
            ) {
                BrandWordmark()
                Spacer(Modifier.height(6.dp))
                Text(
                    text = stringResource(R.string.splash_universe),
                    fontFamily = PlusJakartaFontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    letterSpacing = 1.4.sp,
                    color = HoloIceCyan.copy(alpha = 0.78f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
