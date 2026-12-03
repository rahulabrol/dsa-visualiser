package com.rahulabrol.dsa.visualiser.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * Colours for element states, from the Okabe–Ito colour-blind-safe palette. Colour is never the
 * only signal: every state also has a shape or pattern (outline + marker, arc arrow, stripes + tick).
 */
@Immutable
data class VisualPalette(
    val idle: Color,
    val compare: Color,
    val swap: Color,
    val sorted: Color,
    val outline: Color,
    val onBar: Color,
    val label: Color,
)

private val LightPalette = VisualPalette(
    idle = Color(0xFF56B4E9), // sky blue
    compare = Color(0xFFE69F00), // orange
    swap = Color(0xFFD55E00), // vermillion
    sorted = Color(0xFF009E73), // bluish green
    outline = Color(0xFF1B1B1F),
    onBar = Color(0xFFFFFFFF),
    label = Color(0xFF44474E),
)

private val DarkPalette = LightPalette.copy(
    idle = Color(0xFF4A9FD0),
    outline = Color(0xFFF2F0F4),
    label = Color(0xFFC4C6D0),
)

val LocalVisualPalette = staticCompositionLocalOf { LightPalette }

@Composable
fun AppTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    val colors = if (dark) {
        darkColorScheme(primary = Color(0xFF9ECAFF), primaryContainer = Color(0xFF00497D))
    } else {
        lightColorScheme(primary = Color(0xFF0061A4), primaryContainer = Color(0xFFD1E4FF))
    }
    androidx.compose.runtime.CompositionLocalProvider(
        LocalVisualPalette provides if (dark) DarkPalette else LightPalette,
    ) {
        MaterialTheme(colorScheme = colors, content = content)
    }
}
