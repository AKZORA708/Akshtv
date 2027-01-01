package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.GlassFxPreset

val VoidObsidian = Color(0xFF080A10)
val DeepMidnight = Color(0xFF111522)
val SlateGlassBase = Color(0xFF171C2A)
val PureFrostWhite = Color(0xFFFFFFFF)
val MistSecondary = Color(0xFF9AA4BF)
val MistTertiary = Color(0xFF6B7590)
val ElectricPurple = Color(0xFF8B5CF6)
val CyanBlue = Color(0xFF22D3EE)
val LiveCrimson = Color(0xFFFF3B6B)
val SignalEmerald = Color(0xFF22C55E)
val GoldRating = Color(0xFFFBBF24)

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
        primary = ElectricPurple,
        secondary = CyanBlue,
        tertiary = Color(0xFFA78BFA),
        orbA = Color(0xFF6D28D9),
        orbB = Color(0xFF0891B2),
        orbC = Color(0xFF1E3A8A),
        background = VoidObsidian,
        surface = SlateGlassBase
    )
    GlassFxPreset.PRISM -> GlassPalette(
        primary = Color(0xFF22D3EE),
        secondary = Color(0xFF8B5CF6),
        tertiary = Color(0xFFF472B6),
        orbA = Color(0xFF06B6D4),
        orbB = Color(0xFF7C3AED),
        orbC = Color(0xFFDB2777),
        background = Color(0xFF070910),
        surface = Color(0xFF141828)
    )
    GlassFxPreset.OBSIDIAN -> GlassPalette(
        primary = Color(0xFFCBD5E1),
        secondary = CyanBlue,
        tertiary = Color(0xFF94A3B8),
        orbA = Color(0xFF475569),
        orbB = Color(0xFF0EA5E9),
        orbC = Color(0xFF334155),
        background = Color(0xFF080A10),
        surface = Color(0xFF131722)
    )
    GlassFxPreset.EMBER -> GlassPalette(
        primary = Color(0xFFF59E0B),
        secondary = Color(0xFFEC4899),
        tertiary = Color(0xFFF97316),
        orbA = Color(0xFFB45309),
        orbB = Color(0xFFBE185D),
        orbC = Color(0xFF9A3412),
        background = Color(0xFF0C090D),
        surface = Color(0xFF1C1620)
    )
}

val ChannelAccentColors = listOf(
    Color(0xFF8B5CF6),
    Color(0xFF22D3EE),
    Color(0xFF60A5FA),
    Color(0xFFF472B6),
    Color(0xFFFBBF24),
    Color(0xFF34D399)
)
