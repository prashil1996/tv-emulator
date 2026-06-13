package com.prashil.tvstreamer.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val TvColorScheme = darkColorScheme(
    primary = Accent,
    onPrimary = Background,
    primaryContainer = AccentVariant,
    onPrimaryContainer = Background,
    secondary = SurfaceVariant,
    onSecondary = TextPrimary,
    secondaryContainer = Surface,
    onSecondaryContainer = TextPrimary,
    tertiary = AccentVariant,
    onTertiary = Background,
    tertiaryContainer = SurfaceVariant,
    onTertiaryContainer = TextPrimary,
    background = Background,
    onBackground = TextPrimary,
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,
    error = androidx.compose.ui.graphics.Color(0xFFFF6B6B),
    onError = Background,
    errorContainer = androidx.compose.ui.graphics.Color(0xFF5B1D1D),
    onErrorContainer = TextPrimary,
)

@Composable
fun TvStreamerTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TvColorScheme,
        content = content,
    )
}
