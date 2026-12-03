package com.rahulabrol.dsa.visualiser.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.jetbrains_mono_bold
import visualiser.composeapp.generated.resources.jetbrains_mono_regular

/**
 * Colours for element states. Idle elements are a quiet neutral so the elements the algorithm is
 * working on stand out. Highlights come from the Okabe–Ito colour-blind-safe palette, and colour
 * is never the only signal: pointers name the compared elements and sorted ones carry a tick.
 * Each fill has a matching text colour with readable contrast.
 */
@Immutable
data class VisualPalette(
    val idle: Color,
    val onIdle: Color,
    val compare: Color,
    val onCompare: Color,
    val swap: Color,
    val onSwap: Color,
    val sorted: Color,
    val onSorted: Color,
    val pointer: Color,
    val label: Color,
    val baseline: Color,
)

private val LightPalette = VisualPalette(
    idle = Color(0xFFDDE3EC),
    onIdle = Color(0xFF263040),
    compare = Color(0xFFE69F00), // orange
    onCompare = Color(0xFF1F1A10),
    swap = Color(0xFFD55E00), // vermillion
    onSwap = Color(0xFFFFFFFF),
    sorted = Color(0xFF009E73), // bluish green
    onSorted = Color(0xFFFFFFFF),
    pointer = Color(0xFF1F5FAF),
    label = Color(0xFF5B6575),
    baseline = Color(0xFFC9D1DC),
)

private val DarkPalette = LightPalette.copy(
    idle = Color(0xFF3A4352),
    onIdle = Color(0xFFE6EAF0),
    pointer = Color(0xFF8DBDFF),
    label = Color(0xFFA9B2C0),
    baseline = Color(0xFF465061),
)

val LocalVisualPalette = staticCompositionLocalOf { LightPalette }

private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5FAF),
    primaryContainer = Color(0xFFDCEBFF),
    background = Color(0xFFFFFFFF),
    surface = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF5F7FA),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DBDFF),
    primaryContainer = Color(0xFF203A5C),
    background = Color(0xFF14171C),
    surface = Color(0xFF14171C),
    surfaceContainerLow = Color(0xFF1B1F26),
)

/** JetBrains Mono (OFL-1.1, subset to Latin, ligatures removed so code reads as typed). */
@Composable
fun codeFontFamily(): FontFamily = FontFamily(
    Font(Res.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(Res.font.jetbrains_mono_bold, FontWeight.Bold),
)

@Composable
fun AppTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalVisualPalette provides if (dark) DarkPalette else LightPalette) {
        MaterialTheme(colorScheme = if (dark) DarkColors else LightColors, content = content)
    }
}
