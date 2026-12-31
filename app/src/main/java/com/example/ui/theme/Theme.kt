package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp
import com.example.data.GlassFxSettings

val LocalGlassFxSettings = staticCompositionLocalOf { GlassFxSettings() }
val LocalGlassPalette = staticCompositionLocalOf { paletteForPreset(GlassFxSettings().preset) }

private val AkshxShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun AkshxTvTheme(
    fxSettings: GlassFxSettings = GlassFxSettings(),
    content: @Composable () -> Unit
) {
    val palette = paletteForPreset(fxSettings.preset)
    val colorScheme = darkColorScheme(
        primary = palette.primary,
        onPrimary = palette.background,
        secondary = palette.secondary,
        onSecondary = PureFrostWhite,
        tertiary = palette.tertiary,
        background = palette.background,
        onBackground = PureFrostWhite,
        surface = palette.surface,
        onSurface = PureFrostWhite,
        surfaceVariant = palette.surface.copy(alpha = 0.72f),
        onSurfaceVariant = MistSecondary,
        outline = PureFrostWhite.copy(alpha = 0.16f),
        error = LiveCrimson,
        onError = PureFrostWhite
    )

    CompositionLocalProvider(
        LocalGlassFxSettings provides fxSettings,
        LocalGlassPalette provides palette
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AkshxTypography,
            shapes = AkshxShapes,
            content = content
        )
    }
}
