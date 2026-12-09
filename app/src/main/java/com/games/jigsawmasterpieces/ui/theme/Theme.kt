package com.games.jigsawmasterpieces.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private fun JigsawPalette.toScheme() = if (isDark) {
    darkColorScheme(
        primary = gold, onPrimary = onGold, secondary = goldDeep, onSecondary = onGold,
        background = background, onBackground = onBackground,
        surface = surface, onSurface = onBackground,
        surfaceVariant = surfaceHigh, onSurfaceVariant = muted,
        surfaceContainerHigh = surface, surfaceContainerHighest = surfaceHigh,
        outline = outline,
    )
} else {
    lightColorScheme(
        primary = gold, onPrimary = onGold, secondary = goldDeep, onSecondary = onGold,
        background = background, onBackground = onBackground,
        surface = surface, onSurface = onBackground,
        surfaceVariant = surfaceHigh, onSurfaceVariant = muted,
        surfaceContainerHigh = surface, surfaceContainerHighest = surfaceHigh,
        outline = outline,
    )
}

/** Tema claro por padrão; o escuro pode ser ligado nas configurações. */
@Composable
fun JigsawMasterpiecesTheme(dark: Boolean = false, content: @Composable () -> Unit) {
    val palette = if (dark) DarkPalette else LightPalette
    CompositionLocalProvider(LocalPalette provides palette) {
        MaterialTheme(colorScheme = palette.toScheme(), typography = Typography, content = content)
    }
}
