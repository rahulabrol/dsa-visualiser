package com.rahulabrol.dsa.visualiser.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.Font
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.inter_bold
import visualiser.composeapp.generated.resources.inter_medium
import visualiser.composeapp.generated.resources.inter_regular
import visualiser.composeapp.generated.resources.inter_semibold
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

/**
 * Brand colours. Every Material role is set, so nothing falls back to Material's default purple.
 * Light: a soft grey page with white cards. Dark: a deep blue-grey "editor" dark, cards one
 * step lighter, thin outlines instead of shadows (the look of coding-practice sites).
 */
private val LightColors = lightColorScheme(
    primary = Color(0xFF1F5FAF),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFD8E6FB),
    onPrimaryContainer = Color(0xFF0B2A52),
    inversePrimary = Color(0xFF8AB8FF),
    secondary = Color(0xFF4A5A73),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E8F0),
    onSecondaryContainer = Color(0xFF1B2638),
    tertiary = Color(0xFF00785A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFD5F2E7),
    onTertiaryContainer = Color(0xFF00382A),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
    background = Color(0xFFF5F6F8),
    onBackground = Color(0xFF151A21),
    surface = Color(0xFFF5F6F8),
    onSurface = Color(0xFF151A21),
    surfaceVariant = Color(0xFFE6E9EE),
    onSurfaceVariant = Color(0xFF4E5866),
    surfaceTint = Color(0xFF1F5FAF),
    inverseSurface = Color(0xFF2A3038),
    inverseOnSurface = Color(0xFFEFF1F4),
    outline = Color(0xFF8792A2),
    outlineVariant = Color(0xFFDCE0E6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFFFFFFF),
    surfaceDim = Color(0xFFDCE0E6),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFEEF0F3),
    surfaceContainerHigh = Color(0xFFE8EBEF),
    surfaceContainerHighest = Color(0xFFE1E5EA),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8AB8FF),
    onPrimary = Color(0xFF06274F),
    primaryContainer = Color(0xFF1C3A63),
    onPrimaryContainer = Color(0xFFD8E6FB),
    inversePrimary = Color(0xFF1F5FAF),
    secondary = Color(0xFFB7C3D6),
    onSecondary = Color(0xFF1B2638),
    secondaryContainer = Color(0xFF2A3342),
    onSecondaryContainer = Color(0xFFDDE4EF),
    tertiary = Color(0xFF5FD3A8),
    onTertiary = Color(0xFF00382A),
    tertiaryContainer = Color(0xFF0F4A39),
    onTertiaryContainer = Color(0xFFBFF2DE),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    background = Color(0xFF0E1116),
    onBackground = Color(0xFFE4E8EE),
    surface = Color(0xFF0E1116),
    onSurface = Color(0xFFE4E8EE),
    surfaceVariant = Color(0xFF232A35),
    onSurfaceVariant = Color(0xFF9AA5B4),
    surfaceTint = Color(0xFF8AB8FF),
    inverseSurface = Color(0xFFE4E8EE),
    inverseOnSurface = Color(0xFF1A2029),
    outline = Color(0xFF5C6676),
    outlineVariant = Color(0xFF2A313C),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF28303C),
    surfaceDim = Color(0xFF0E1116),
    surfaceContainerLowest = Color(0xFF0A0D11),
    surfaceContainerLow = Color(0xFF151A21),
    surfaceContainer = Color(0xFF1A2029),
    surfaceContainerHigh = Color(0xFF202733),
    surfaceContainerHighest = Color(0xFF28303C),
)

/**
 * Colours Material has no role for. Difficulty uses the Okabe–Ito hues (green, orange,
 * vermillion) so it stays distinguishable with colour blindness, and is always shown with its
 * word too ("Easy"), never by colour alone.
 */
@Immutable
data class AppColors(
    val easy: Color,
    val easyContainer: Color,
    val medium: Color,
    val mediumContainer: Color,
    val hard: Color,
    val hardContainer: Color,
    /** Done / correct. */
    val success: Color,
    val successContainer: Color,
)

private val LightAppColors = AppColors(
    easy = Color(0xFF00785A),
    easyContainer = Color(0xFFD5F2E7),
    medium = Color(0xFF8A5A00),
    mediumContainer = Color(0xFFFCEBC7),
    hard = Color(0xFFB24A00),
    hardContainer = Color(0xFFFCE0CF),
    success = Color(0xFF00785A),
    successContainer = Color(0xFFD5F2E7),
)

private val DarkAppColors = AppColors(
    easy = Color(0xFF5FD3A8),
    easyContainer = Color(0xFF12352B),
    medium = Color(0xFFF5B83D),
    mediumContainer = Color(0xFF3A2C10),
    hard = Color(0xFFFF9A5C),
    hardContainer = Color(0xFF3D2216),
    success = Color(0xFF5FD3A8),
    successContainer = Color(0xFF12352B),
)

val LocalAppColors = staticCompositionLocalOf { LightAppColors }

/** Shorthand: `AppTheme.colors.easy`. */
object AppTheme {
    val colors: AppColors
        @Composable @ReadOnlyComposable get() = LocalAppColors.current
}

/** JetBrains Mono (OFL-1.1, subset to Latin, ligatures removed so code reads as typed). */
@Composable
fun codeFontFamily(): FontFamily = FontFamily(
    Font(Res.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(Res.font.jetbrains_mono_bold, FontWeight.Bold),
)

/** Inter (OFL-1.1), bundled so text looks the same on Android, iOS and the web. */
@Composable
fun uiFontFamily(): FontFamily = FontFamily(
    Font(Res.font.inter_regular, FontWeight.Normal),
    Font(Res.font.inter_medium, FontWeight.Medium),
    Font(Res.font.inter_semibold, FontWeight.SemiBold),
    Font(Res.font.inter_bold, FontWeight.Bold),
)

private fun style(font: FontFamily, size: Int, line: Int, weight: FontWeight, tracking: Double = 0.0) = TextStyle(
    fontFamily = font,
    fontSize = size.sp,
    lineHeight = line.sp,
    fontWeight = weight,
    letterSpacing = tracking.sp,
)

/** One type scale for every platform. Tight, bold headings; calm, readable body text. */
@Composable
private fun appTypography(): Typography {
    val f = uiFontFamily()
    return Typography(
        displayLarge = style(f, 48, 56, FontWeight.Bold, -1.0),
        displayMedium = style(f, 40, 48, FontWeight.Bold, -0.8),
        displaySmall = style(f, 34, 40, FontWeight.Bold, -0.6),
        headlineLarge = style(f, 30, 36, FontWeight.Bold, -0.5),
        headlineMedium = style(f, 26, 32, FontWeight.Bold, -0.4),
        headlineSmall = style(f, 22, 28, FontWeight.SemiBold, -0.2),
        titleLarge = style(f, 20, 26, FontWeight.SemiBold, -0.1),
        titleMedium = style(f, 16, 22, FontWeight.SemiBold),
        titleSmall = style(f, 14, 20, FontWeight.SemiBold),
        bodyLarge = style(f, 16, 24, FontWeight.Normal),
        bodyMedium = style(f, 14, 20, FontWeight.Normal),
        bodySmall = style(f, 12, 16, FontWeight.Normal),
        labelLarge = style(f, 14, 20, FontWeight.SemiBold),
        labelMedium = style(f, 12, 16, FontWeight.Medium),
        labelSmall = style(f, 11, 14, FontWeight.Medium, 0.2),
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun AppTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalVisualPalette provides if (dark) DarkPalette else LightPalette,
        LocalAppColors provides if (dark) DarkAppColors else LightAppColors,
    ) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = appTypography(),
            shapes = AppShapes,
            content = content,
        )
    }
}
