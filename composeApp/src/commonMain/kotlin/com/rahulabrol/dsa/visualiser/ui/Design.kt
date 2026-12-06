package com.rahulabrol.dsa.visualiser.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.content.Difficulty
import com.rahulabrol.dsa.visualiser.study.Tier
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.action_back
import visualiser.composeapp.generated.resources.difficulty_easy
import visualiser.composeapp.generated.resources.difficulty_hard
import visualiser.composeapp.generated.resources.difficulty_medium
import visualiser.composeapp.generated.resources.ic_arrow_back
import visualiser.composeapp.generated.resources.ic_check
import visualiser.composeapp.generated.resources.ic_check_circle_fill1
import visualiser.composeapp.generated.resources.ic_radio_button_unchecked

// The app's design kit. Screens build from these pieces so the look stays the same everywhere:
// cards with a hairline outline instead of shadows, 12dp buttons, small word badges, one icon set.

/** Standard spacing. Screen edges use [Space.edge]; gaps between cards [Space.gap]. */
object Space {
    val edge = 16.dp
    val gap = 12.dp
    val section = 24.dp
}

/** A Material Symbols Rounded icon from `composeResources/drawable`. */
@Composable
fun AppIcon(
    icon: DrawableResource,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
    tint: Color = LocalContentColor.current,
) {
    Icon(painterResource(icon), contentDescription, modifier.size(size), tint)
}

/**
 * The frame of every screen: a top bar and the content below it.
 *
 * @param title shown big and bold on top-level screens ([largeTitle]), level with the actions.
 * @param collapsedTitle on detail screens, a title that fades into the bar once the page scrolls
 *   under it (the page itself shows the big heading).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    largeTitle: Boolean = false,
    collapsedTitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.background,
        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    )
    val navigation: @Composable () -> Unit = { if (onBack != null) BackButton(onBack) }
    if (largeTitle) {
        // One row: a bold title level with the actions. Material's two-row "medium" bar left an
        // empty row (about 56dp) above the title on every tab, wasted space on a small phone.
        val scroll = TopAppBarDefaults.pinnedScrollBehavior()
        Scaffold(
            modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            title.orEmpty(),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.semantics { heading() },
                        )
                    },
                    navigationIcon = navigation,
                    actions = actions,
                    colors = colors,
                    scrollBehavior = scroll,
                )
            },
            bottomBar = bottomBar,
            content = content,
        )
    } else {
        val scroll = TopAppBarDefaults.pinnedScrollBehavior()
        Scaffold(
            modifier = Modifier.nestedScroll(scroll.nestedScrollConnection),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        val shown = title ?: collapsedTitle.takeIf { scroll.state.overlappedFraction > 0.01f }
                        val alpha by animateFloatAsState(if (shown != null) 1f else 0f)
                        Text(
                            title ?: collapsedTitle.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.alpha(alpha),
                        )
                    },
                    navigationIcon = navigation,
                    actions = actions,
                    colors = colors,
                    scrollBehavior = scroll,
                )
            },
            bottomBar = bottomBar,
            content = content,
        )
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    val description = stringResource(Res.string.action_back)
    IconButton(onClick) { AppIcon(Res.drawable.ic_arrow_back, description) }
}

/** A card: a white (light) or raised-grey (dark) panel with a hairline outline. */
@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    color: Color = MaterialTheme.colorScheme.surfaceContainerLow,
    padding: PaddingValues = PaddingValues(Space.edge),
    outline: Color? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    // [outline] emphasises one card (e.g. "you're here"); always pair it with a word, not colour alone.
    val border = if (outline != null) BorderStroke(2.dp, outline) else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    val inner: @Composable () -> Unit = { Column(Modifier.padding(padding), content = content) }
    if (onClick != null) {
        Surface(onClick = onClick, modifier = modifier, shape = MaterialTheme.shapes.large, color = color, border = border, content = inner)
    } else {
        Surface(modifier = modifier, shape = MaterialTheme.shapes.large, color = color, border = border, content = inner)
    }
}

/** A heading above a group of cards, with an optional trailing piece such as a count. */
@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier, trailing: @Composable () -> Unit = {}) {
    Row(modifier.fillMaxWidth().padding(top = 4.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f).semantics { heading() })
        trailing()
    }
}

/** A small word label on a tinted background. The word carries the meaning; colour only adds to it. */
@Composable
fun Badge(text: String, container: Color, content: Color, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.extraSmall, color = container, contentColor = content) {
        Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
    }
}

@Composable
fun DifficultyBadge(difficulty: Difficulty, modifier: Modifier = Modifier) {
    val colors = AppTheme.colors
    when (difficulty) {
        Difficulty.EASY -> Badge(stringResource(Res.string.difficulty_easy), colors.easyContainer, colors.easy, modifier)
        Difficulty.MEDIUM -> Badge(stringResource(Res.string.difficulty_medium), colors.mediumContainer, colors.medium, modifier)
        Difficulty.HARD -> Badge(stringResource(Res.string.difficulty_hard), colors.hardContainer, colors.hard, modifier)
    }
}

/** Which plans include the topic, as words: never colour alone. */
@Composable
fun TierPill(tier: Tier, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    if (tier == Tier.CORE) {
        Badge(tierLabel(tier), scheme.primaryContainer, scheme.onPrimaryContainer, modifier)
    } else {
        Badge(tierLabel(tier), scheme.surfaceContainerHigh, scheme.onSurfaceVariant, modifier)
    }
}

private val ButtonShape @Composable get() = MaterialTheme.shapes.medium
private val ButtonPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)

@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: DrawableResource? = null) {
    val haptics = rememberHaptics()
    Button({ haptics.confirm(); onClick() }, modifier.heightIn(min = 48.dp), enabled = enabled, shape = ButtonShape, contentPadding = ButtonPadding) {
        ButtonContent(text, icon)
    }
}

@Composable
fun TonalButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: DrawableResource? = null) {
    FilledTonalButton(onClick, modifier.heightIn(min = 48.dp), enabled = enabled, shape = ButtonShape, contentPadding = ButtonPadding) {
        ButtonContent(text, icon)
    }
}

@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, icon: DrawableResource? = null) {
    OutlinedButton(
        onClick,
        modifier.heightIn(min = 48.dp),
        enabled = enabled,
        shape = ButtonShape,
        contentPadding = ButtonPadding,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        ButtonContent(text, icon)
    }
}

@Composable
private fun ButtonContent(text: String, icon: DrawableResource?) {
    if (icon != null) {
        AppIcon(icon, null, size = 18.dp)
        Spacer(Modifier.width(8.dp))
    }
    Text(text, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
}

/** A single-choice chip. The selected one shows a tick, so selection never relies on colour. */
@Composable
fun ChoiceChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    val haptics = rememberHaptics()
    FilterChip(
        selected = selected,
        onClick = { haptics.tick(); onClick() },
        enabled = enabled,
        label = { Text(label, style = MaterialTheme.typography.labelLarge) },
        leadingIcon = if (selected) ({ AppIcon(Res.drawable.ic_check, null, size = 18.dp) }) else null,
        shape = MaterialTheme.shapes.small,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
            selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = enabled,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = MaterialTheme.colorScheme.primary,
            selectedBorderWidth = 1.dp,
        ),
        modifier = modifier.heightIn(min = 48.dp),
    )
}

/** A rounded progress bar. Pair it with a text such as "3 of 10" (not colour alone). */
@Composable
fun ProgressBar(fraction: Float, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary, height: Dp = 8.dp) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f))
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Canvas(modifier.fillMaxWidth().height(height)) {
        val r = androidx.compose.ui.geometry.CornerRadius(size.height / 2)
        drawRoundRect(track, cornerRadius = r)
        if (animated > 0f) drawRoundRect(color, size = Size(size.width * animated, size.height), cornerRadius = r)
    }
}

/** A progress ring with any content (usually a percentage) in the middle. */
@Composable
fun ProgressRing(
    fraction: Float,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    stroke: Dp = 6.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    content: @Composable () -> Unit = {},
) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f))
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val w = stroke.toPx()
            val arc = Size(this.size.width - w, this.size.height - w)
            val topLeft = Offset(w / 2, w / 2)
            drawArc(track, 0f, 360f, false, topLeft, arc, style = Stroke(w))
            if (animated > 0f) drawArc(color, -90f, 360f * animated, false, topLeft, arc, style = Stroke(w, cap = StrokeCap.Round))
        }
        content()
    }
}

/** A friendly placeholder for an empty screen, with one clear next step. */
@Composable
fun EmptyState(
    icon: DrawableResource,
    title: String,
    body: String,
    modifier: Modifier = Modifier,
    action: @Composable () -> Unit = {},
) {
    Column(modifier.fillMaxWidth().padding(vertical = 32.dp, horizontal = Space.edge), horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
            AppIcon(icon, null, Modifier.padding(16.dp), size = 32.dp)
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(8.dp))
        Text(
            body,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
        Spacer(Modifier.height(20.dp))
        action()
    }
}

/** Light physical feedback on choices. Mapped to the platform's own haptics (Android and iOS). */
@Immutable
class Haptics(private val feedback: HapticFeedback) {
    /** A selection changed (chips, tabs). */
    fun tick() = feedback.performHapticFeedback(HapticFeedbackType.SegmentTick)

    /** Something was committed (primary buttons, ratings). */
    fun confirm() = feedback.performHapticFeedback(HapticFeedbackType.Confirm)

    fun toggle(on: Boolean) = feedback.performHapticFeedback(if (on) HapticFeedbackType.ToggleOn else HapticFeedbackType.ToggleOff)
}

@Composable
fun rememberHaptics(): Haptics {
    val feedback = LocalHapticFeedback.current
    return remember(feedback) { Haptics(feedback) }
}

/** Row helper for "icon + text" lines such as "20 min" with a clock. */
@Composable
fun IconText(icon: DrawableResource, text: String, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.onSurfaceVariant) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        AppIcon(icon, null, size = 16.dp, tint = color)
        Text(text, style = MaterialTheme.typography.bodySmall, color = color)
    }
}

/**
 * A round done toggle (a circle that fills with a tick), with a 48dp touch target. The tick
 * shape, not just the colour, shows the state.
 */
@Composable
fun DoneToggle(checked: Boolean, onToggle: () -> Unit, contentDescription: String, modifier: Modifier = Modifier) {
    val haptics = rememberHaptics()
    androidx.compose.material3.IconToggleButton(
        checked = checked,
        onCheckedChange = {
            haptics.toggle(it)
            onToggle()
        },
        modifier = modifier.semantics { this.contentDescription = contentDescription },
    ) {
        androidx.compose.animation.Crossfade(checked) { done ->
            if (done) {
                AppIcon(Res.drawable.ic_check_circle_fill1, null, size = 26.dp, tint = AppTheme.colors.success)
            } else {
                AppIcon(Res.drawable.ic_radio_button_unchecked, null, size = 26.dp, tint = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

/** A thin line between rows inside a card. */
@Composable
fun RowDivider(modifier: Modifier = Modifier, inset: Dp = 0.dp) {
    androidx.compose.material3.HorizontalDivider(modifier.padding(start = inset), color = MaterialTheme.colorScheme.outlineVariant)
}
