package com.rahulabrol.dsa.visualiser.player

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.action_end
import visualiser.composeapp.generated.resources.action_pause
import visualiser.composeapp.generated.resources.action_play
import visualiser.composeapp.generated.resources.action_randomise
import visualiser.composeapp.generated.resources.action_reset
import visualiser.composeapp.generated.resources.action_step_back
import visualiser.composeapp.generated.resources.action_step_forward
import visualiser.composeapp.generated.resources.scrubber_description
import visualiser.composeapp.generated.resources.speed_option
import visualiser.composeapp.generated.resources.speed_description
import kotlin.math.roundToInt

/** Callbacks from the player controls; kept in one place so the controls stay stateless. */
data class PlayerActions(
    val togglePlay: () -> Unit = {},
    val stepForward: () -> Unit = {},
    val stepBack: () -> Unit = {},
    val reset: () -> Unit = {},
    val jumpToEnd: () -> Unit = {},
    val seek: (Int) -> Unit = {},
    val setSpeed: (Speed) -> Unit = {},
    val randomise: () -> Unit = {},
)

@Composable
fun PlayerControls(
    position: Int,
    total: Int,
    isPlaying: Boolean,
    speed: Speed,
    actions: PlayerActions,
    modifier: Modifier = Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        val scrubberDescription = stringResource(Res.string.scrubber_description)
        Slider(
            value = position.toFloat(),
            onValueChange = { actions.seek(it.roundToInt()) },
            valueRange = 0f..total.coerceAtLeast(1).toFloat(),
            enabled = total > 0,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = scrubberDescription },
        )
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            ControlButton(Res.string.action_reset, actions.reset, enabled = position > 0) { drawSkip(it, forward = false) }
            ControlButton(Res.string.action_step_back, actions.stepBack, enabled = position > 0) { drawStep(it, forward = false) }
            val playLabel = stringResource(if (isPlaying) Res.string.action_pause else Res.string.action_play)
            FilledIconButton(
                onClick = actions.togglePlay,
                modifier = Modifier.size(56.dp).semantics { contentDescription = playLabel },
            ) {
                val tint = LocalContentColor.current
                Crossfade(isPlaying) { playing ->
                    Canvas(Modifier.size(28.dp)) { if (playing) drawPause(tint) else drawPlay(tint) }
                }
            }
            ControlButton(Res.string.action_step_forward, actions.stepForward, enabled = position < total) { drawStep(it, forward = true) }
            ControlButton(Res.string.action_end, actions.jumpToEnd, enabled = position < total) { drawSkip(it, forward = true) }
            SpeedButton(speed, actions.setSpeed)
        }
    }
}

/** Tap to cycle 0.25× → 4×. One compact button keeps the player short enough to pin on phones. */
@Composable
private fun SpeedButton(speed: Speed, onSelect: (Speed) -> Unit) {
    val label = stringResource(Res.string.speed_option, speed.label)
    val description = stringResource(Res.string.speed_description, label)
    TextButton(
        onClick = { onSelect(Speed.entries[(speed.ordinal + 1) % Speed.entries.size]) },
        modifier = Modifier.widthIn(min = 56.dp).semantics { contentDescription = description },
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

/** Shuffle button for a new random input. Lives in the screen header. */
@Composable
fun RandomiseButton(onClick: () -> Unit) {
    ControlButton(Res.string.action_randomise, onClick) { drawShuffle(it) }
}

@Composable
private fun ControlButton(
    label: StringResource,
    onClick: () -> Unit,
    enabled: Boolean = true,
    icon: DrawScope.(Color) -> Unit,
) {
    val description = stringResource(label)
    IconButton(onClick, enabled = enabled, modifier = Modifier.semantics { contentDescription = description }) {
        val tint = LocalContentColor.current
        Canvas(Modifier.size(24.dp)) { icon(tint) }
    }
}

// Icons are drawn, not loaded: no icon library, smaller APK, crisp at any density.

private fun DrawScope.triangle(left: Float, right: Float, color: Color) {
    val h = size.height
    drawPath(Path().apply { moveTo(left, h * 0.18f); lineTo(right, h / 2); lineTo(left, h * 0.82f); close() }, color)
}

private fun DrawScope.drawPlay(color: Color) = triangle(size.width * 0.28f, size.width * 0.82f, color)

private fun DrawScope.drawPause(color: Color) {
    val w = size.width
    val barSize = Size(w * 0.18f, size.height * 0.64f)
    drawRect(color, Offset(w * 0.24f, size.height * 0.18f), barSize)
    drawRect(color, Offset(w * 0.58f, size.height * 0.18f), barSize)
}

/** One triangle plus a bar: a single step. */
private fun DrawScope.drawStep(color: Color, forward: Boolean) = mirrored(forward) {
    triangle(size.width * 0.25f, size.width * 0.68f, color)
    drawRect(color, Offset(size.width * 0.68f, size.height * 0.2f), Size(size.width * 0.1f, size.height * 0.6f))
}

/** Two triangles plus a bar: all the way to the start or end. */
private fun DrawScope.drawSkip(color: Color, forward: Boolean) = mirrored(forward) {
    triangle(size.width * 0.12f, size.width * 0.45f, color)
    triangle(size.width * 0.42f, size.width * 0.75f, color)
    drawRect(color, Offset(size.width * 0.75f, size.height * 0.2f), Size(size.width * 0.09f, size.height * 0.6f))
}

private fun DrawScope.drawShuffle(color: Color) {
    val w = size.width
    val h = size.height
    val stroke = androidx.compose.ui.graphics.drawscope.Stroke(w * 0.09f)
    drawPath(Path().apply { moveTo(w * 0.12f, h * 0.3f); cubicTo(w * 0.5f, h * 0.3f, w * 0.5f, h * 0.7f, w * 0.78f, h * 0.7f) }, color, style = stroke)
    drawPath(Path().apply { moveTo(w * 0.12f, h * 0.7f); cubicTo(w * 0.5f, h * 0.7f, w * 0.5f, h * 0.3f, w * 0.78f, h * 0.3f) }, color, style = stroke)
    for (y in listOf(0.3f, 0.7f)) {
        drawPath(Path().apply { moveTo(w * 0.72f, h * (y - 0.13f)); lineTo(w * 0.9f, h * y); lineTo(w * 0.72f, h * (y + 0.13f)); close() }, color)
    }
}

private inline fun DrawScope.mirrored(forward: Boolean, block: DrawScope.() -> Unit) {
    if (forward) {
        block()
    } else {
        drawContext.transform.scale(-1f, 1f, center)
        block()
        drawContext.transform.scale(-1f, 1f, center)
    }
}

@Preview
@Composable
private fun PlayerControlsPreview() = AppTheme {
    PlayerControls(position = 12, total = 40, isPlaying = false, speed = Speed.NORMAL, actions = PlayerActions())
}
