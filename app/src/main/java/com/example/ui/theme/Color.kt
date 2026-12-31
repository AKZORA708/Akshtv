package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.GlassFxPreset

val VoidObsidian = Color(0xFF060911)
val DeepMidnight = Color(0xFF0A101E)
val SlateGlassBase = Color(0xFF10192D)
val PureFrostWhite = Color(0xFFF6F9FF)
val MistSecondary = Color(0xFFA7B5CE)
val MistTertiary = Color(0xFF6B7B99)
val LiveCrimson = Color(0xFFFF3B6B)
val SignalEmerald = Color(0xFF2EE6A6)

// Preset accent palettes
data class GlassPalette(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color,
    val background: Color,
    val surface: Color
)

fun paletteForPreset(preset: GlassFxPreset): GlassPalette = when (preset) {
    GlassFxPreset.AURORA -> GlassPalette(
        primary = Color(0xFF22D3EE),
        secondary = Color(0xFF8B5CF6),
        tertiary = Color(0xFF38BDF8),
        orbA = Color(0xFF06B6D4),
        orbB = Color(0xFF7C3AED),
        orbC = Color(0xFF2563EB),
        background = Color(0xFF050912),
        surface = Color(0xFF0E1729)
    )
    GlassFxPreset.PRISM -> GlassPalette(
        primary = Color(0xFFF472B6),
        secondary = Color(0xFF22D3EE),
        tertiary = Color(0xFFA78BFA),
        orbA = Color(0xFFEC4899),
        orbB = Color(0xFF06B6D4),
        orbC = Color(0xFF8B5CF6),
        background = Color(0xFF080614),
        surface = Color(0xFF151029)
    )
    GlassFxPreset.OBSIDIAN -> GlassPalette(
        primary = Color(0xFFBAE6FD),
        secondary = Color(0xFF94A3B8),
        tertiary = Color(0xFF38BDF8),
        orbA = Color(0xFF64748B),
        orbB = Color(0xFF38BDF8),
        orbC = Color(0xFF475569),
        background = Color(0xFF07090D),
        surface = Color(0xFF111620)
    )
    GlassFxPreset.EMBER -> GlassPalette(
        primary = Color(0xFFFBBF24),
        secondary = Color(0xFFFB7185),
        tertiary = Color(0xFFF97316),
        orbA = Color(0xFFF59E0B),
        orbB = Color(0xFFE11D48),
        orbC = Color(0xFFEA580C),
        background = Color(0xFF0D0708),
        surface = Color(0xFF1F1215)
    )
}

val ChannelAccentColors = listOf(
    Color(0xFF22D3EE),
    Color(0xFF8B5CF6),
    Color(0xFF38BDF8),
    Color(0xFFF472B6),
    Color(0xFFFBBF24),
    Color(0xFF34D399)
)
