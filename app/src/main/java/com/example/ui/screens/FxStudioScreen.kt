package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.DataSaverOn
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Vignette
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GlassFxPreset
import com.example.data.GlassFxSettings
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.paletteForPreset

@Composable
fun FxStudioScreen(
    settings: GlassFxSettings,
    onUpdateSettings: (GlassFxSettings) -> Unit,
    onReplaySplash: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 98.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "studio_header") {
            Column {
                Text(
                    text = stringResource(R.string.studio_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureFrostWhite
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.studio_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSecondary
                )
            }
        }

        // Live optical preview card
        item(key = "live_preview") {
            GlassCard(
                shape = RoundedCornerShape(26.dp),
                highlighted = true,
                accentColor = palette.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GlassBadge(
                            text = "LIVE PREVIEW",
                            color = LiveCrimson,
                            showPulseDot = true
                        )
                        GlassBadge(
                            text = settings.preset.label.uppercase(),
                            color = palette.primary
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "AkshxTV Optical Glass",
                        style = MaterialTheme.typography.headlineMedium,
                        color = PureFrostWhite
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Frost ${(settings.frostOpacity * 100).toInt()}% • Glow ${(settings.glowIntensity * 100).toInt()}% • " +
                            if (settings.prismShimmer) "Prism ON" else "Prism OFF",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primary
                    )
                }
            }
        }

        // Theme Preset Grid
        item(key = "preset_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "OPTICAL GLASS THEME",
                    style = MaterialTheme.typography.labelMedium,
                    color = MistSecondary
                )
                GlassFxPreset.entries.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEach { preset ->
                            val selected = preset == settings.preset
                            val presetPalette = paletteForPreset(preset)
                            GlassCard(
                                shape = RoundedCornerShape(20.dp),
                                highlighted = selected,
                                accentColor = presetPalette.primary,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        onUpdateSettings(settings.copy(preset = preset))
                                    }
                                    .testTag("fx_preset_${preset.id}")
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(presetPalette.primary, presetPalette.secondary)
                                                    )
                                                )
                                                .border(
                                                    1.dp,
                                                    PureFrostWhite.copy(alpha = 0.5f),
                                                    CircleShape
                                                )
                                        )
                                        if (selected) {
                                            GlassBadge(text = "ACTIVE", color = presetPalette.primary)
                                        }
                                    }
                                    Spacer(Modifier.height(10.dp))
                                    Text(
                                        text = preset.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureFrostWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = preset.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MistSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sliders Card
        item(key = "fx_sliders") {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxWidth().padding(18.dp)
                ) {
                    SliderRow(
                        icon = Icons.Rounded.BlurOn,
                        title = stringResource(R.string.fx_blur_label),
                        value = settings.frostOpacity,
                        onValueChange = { onUpdateSettings(settings.copy(frostOpacity = it)) },
                        testTag = "fx_frost_slider"
                    )
                    SliderRow(
                        icon = Icons.Rounded.LightMode,
                        title = stringResource(R.string.fx_glow_label),
                        value = settings.glowIntensity,
                        onValueChange = { onUpdateSettings(settings.copy(glowIntensity = it)) },
                        testTag = "fx_glow_slider"
                    )
                }
            }
        }

        // Toggles Card
        item(key = "fx_toggles") {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    FxToggleRow(
                        icon = Icons.Rounded.AutoAwesome,
                        title = stringResource(R.string.fx_shimmer_label),
                        subtitle = "Iridescent borders on frosted cards",
                        checked = settings.prismShimmer,
                        onCheckedChange = { onUpdateSettings(settings.copy(prismShimmer = it)) },
                        testTag = "fx_shimmer_toggle"
                    )
                    FxToggleRow(
                        icon = Icons.Rounded.Grain,
                        title = stringResource(R.string.fx_particles_label),
                        subtitle = "Drifting ambient micro-dust orbs",
                        checked = settings.floatingParticles,
                        onCheckedChange = { onUpdateSettings(settings.copy(floatingParticles = it)) },
                        testTag = "fx_particles_toggle"
                    )
                    FxToggleRow(
                        icon = Icons.Rounded.Vignette,
                        title = stringResource(R.string.fx_scanlines_label),
                        subtitle = "Theater edge darkening for depth",
                        checked = settings.cinemaVignette,
                        onCheckedChange = { onUpdateSettings(settings.copy(cinemaVignette = it)) },
                        testTag = "fx_vignette_toggle"
                    )
                    FxToggleRow(
                        icon = Icons.Rounded.PlayCircleOutline,
                        title = stringResource(R.string.fx_autoplay_label),
                        subtitle = "Start stream immediately when tapped",
                        checked = settings.autoPlayOnSelect,
                        onCheckedChange = { onUpdateSettings(settings.copy(autoPlayOnSelect = it)) },
                        testTag = "fx_autoplay_toggle"
                    )
                    FxToggleRow(
                        icon = Icons.Rounded.DataSaverOn,
                        title = stringResource(R.string.fx_datasaver_label),
                        subtitle = "Cap video at 480p on slow networks",
                        checked = settings.compactDataMode,
                        onCheckedChange = { onUpdateSettings(settings.copy(compactDataMode = it)) },
                        testTag = "fx_datasaver_toggle"
                    )
                }
            }
        }

        // Replay Developer Holographic Intro card
        item(key = "replay_intro") {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                highlighted = true,
                accentColor = palette.primary,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onReplaySplash)
                    .testTag("fx_replay_splash_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth().padding(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(palette.primary.copy(alpha = 0.2f))
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayCircleOutline,
                                contentDescription = null,
                                tint = palette.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.fx_replay_splash_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = PureFrostWhite,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = stringResource(R.string.fx_replay_splash_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSecondary
                            )
                        }
                    }
                    GlassBadge(text = "PLAY", color = palette.primary)
                }
            }
        }
    }
}

@Composable
private fun SliderRow(
    icon: ImageVector,
    title: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    testTag: String
) {
    val palette = LocalGlassPalette.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureFrostWhite
                )
            }
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = palette.primary
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0.05f..1f,
            colors = SliderDefaults.colors(
                thumbColor = palette.primary,
                activeTrackColor = palette.primary,
                inactiveTrackColor = PureFrostWhite.copy(alpha = 0.14f)
            ),
            modifier = Modifier.fillMaxWidth().testTag(testTag)
        )
    }
}

@Composable
private fun FxToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val palette = LocalGlassPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f).padding(end = 12.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(palette.primary.copy(alpha = if (checked) 0.2f else 0.08f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (checked) palette.primary else MistSecondary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = PureFrostWhite
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSecondary
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = palette.background,
                checkedTrackColor = palette.primary,
                uncheckedThumbColor = MistSecondary,
                uncheckedTrackColor = PureFrostWhite.copy(alpha = 0.1f)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
