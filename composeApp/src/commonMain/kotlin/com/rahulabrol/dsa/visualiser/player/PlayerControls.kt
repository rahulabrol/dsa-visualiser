package com.rahulabrol.dsa.visualiser.player

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.rememberHaptics
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.action_edit_input
import visualiser.composeapp.generated.resources.ic_edit
import visualiser.composeapp.generated.resources.ic_first_page
import visualiser.composeapp.generated.resources.ic_last_page
import visualiser.composeapp.generated.resources.ic_pause_fill1
import visualiser.composeapp.generated.resources.ic_play_arrow_fill1
import visualiser.composeapp.generated.resources.ic_shuffle
import visualiser.composeapp.generated.resources.ic_skip_next_fill1
import visualiser.composeapp.generated.resources.ic_skip_previous_fill1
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
    val setInput: (List<Int>) -> Unit = {},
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
            ControlButton(Res.string.action_reset, Res.drawable.ic_first_page, actions.reset, enabled = position > 0)
            ControlButton(Res.string.action_step_back, Res.drawable.ic_skip_previous_fill1, actions.stepBack, enabled = position > 0)
            val playLabel = stringResource(if (isPlaying) Res.string.action_pause else Res.string.action_play)
            val haptics = rememberHaptics()
            FilledIconButton(
                onClick = {
                    haptics.tick()
                    actions.togglePlay()
                },
                modifier = Modifier.size(56.dp).semantics { contentDescription = playLabel },
            ) {
                Crossfade(isPlaying) { playing ->
                    AppIcon(if (playing) Res.drawable.ic_pause_fill1 else Res.drawable.ic_play_arrow_fill1, null, size = 30.dp)
                }
            }
            ControlButton(Res.string.action_step_forward, Res.drawable.ic_skip_next_fill1, actions.stepForward, enabled = position < total)
            ControlButton(Res.string.action_end, Res.drawable.ic_last_page, actions.jumpToEnd, enabled = position < total)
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
    ControlButton(Res.string.action_randomise, Res.drawable.ic_shuffle, onClick)
}

/** Opens the box for typing your own array. Lives in the screen header. */
@Composable
fun EditInputButton(onClick: () -> Unit) {
    ControlButton(Res.string.action_edit_input, Res.drawable.ic_edit, onClick)
}

@Composable
private fun ControlButton(label: StringResource, icon: DrawableResource, onClick: () -> Unit, enabled: Boolean = true) {
    IconButton(onClick, enabled = enabled) { AppIcon(icon, stringResource(label)) }
}

@Preview
@Composable
private fun PlayerControlsPreview() = AppTheme {
    PlayerControls(position = 12, total = 40, isPlaying = false, speed = Speed.NORMAL, actions = PlayerActions())
}
