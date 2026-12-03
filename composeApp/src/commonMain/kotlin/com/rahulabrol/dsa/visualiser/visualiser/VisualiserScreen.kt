package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.tween
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.core.AlgorithmInfo
import com.rahulabrol.dsa.visualiser.ui.BackButton
import com.rahulabrol.dsa.visualiser.player.PlayerActions
import com.rahulabrol.dsa.visualiser.player.PlayerControls
import com.rahulabrol.dsa.visualiser.player.RandomiseButton
import com.rahulabrol.dsa.visualiser.player.Speed
import com.rahulabrol.dsa.visualiser.player.PlayerUiState
import com.rahulabrol.dsa.visualiser.player.PlayerViewModel
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.bars_description
import visualiser.composeapp.generated.resources.info_not_stable
import visualiser.composeapp.generated.resources.info_space
import visualiser.composeapp.generated.resources.info_stable
import visualiser.composeapp.generated.resources.info_time
import visualiser.composeapp.generated.resources.step_counter
import visualiser.composeapp.generated.resources.step_done
import visualiser.composeapp.generated.resources.step_start

private val WideLayoutMinWidth = 720.dp

@Composable
fun VisualiserScreen(viewModel: PlayerViewModel, onBack: (() -> Unit)? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val actions = remember(viewModel) {
        PlayerActions(
            togglePlay = viewModel::togglePlay,
            stepForward = viewModel::stepForward,
            stepBack = viewModel::stepBack,
            reset = viewModel::reset,
            jumpToEnd = viewModel::jumpToEnd,
            seek = viewModel::seek,
            setSpeed = viewModel::setSpeed,
            randomise = viewModel::randomise,
        )
    }
    VisualiserContent(viewModel.algorithm.info, state, actions, onBack)
}

/** Stateless screen: draws one [PlayerUiState] and reports user actions. */
@Composable
fun VisualiserContent(info: AlgorithmInfo, state: PlayerUiState, actions: PlayerActions, onBack: (() -> Unit)? = null) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { event -> event.type == KeyEventType.KeyDown && handleKey(event.key, state, actions) }
            .safeContentPadding()
            .padding(horizontal = 16.dp),
    ) {
        if (maxWidth >= WideLayoutMinWidth) {
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                Column(Modifier.weight(1.4f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Header(info, actions.randomise, onBack)
                    Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Bars(state, Modifier.fillMaxWidth().heightIn(max = 420.dp).fillMaxSize())
                    }
                    Legend()
                    ExplanationCard(state)
                    Controls(state, actions)
                }
                Column(
                    Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    PseudocodePanel(info.pseudocode, state.currentStep?.line, Modifier.fillMaxWidth())
                    Facts(info)
                }
            }
        } else {
            // Phones: bars, explanation and the highlighted code line fit on screen together;
            // the player is pinned to the bottom so it is always within thumb reach.
            Column(Modifier.fillMaxSize()) {
                Column(
                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Header(info, actions.randomise, onBack)
                    Bars(state, Modifier.fillMaxWidth().height(236.dp))
                    ExplanationCard(state)
                    PseudocodePanel(info.pseudocode, state.currentStep?.line, Modifier.fillMaxWidth())
                    Legend()
                    Facts(info)
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                Controls(state, actions)
            }
        }
    }
}

/** Space/K play-pause, arrows step, Home/End jump, +/- speed. For web and keyboard users. */
private fun handleKey(key: Key, state: PlayerUiState, actions: PlayerActions): Boolean {
    val speeds = Speed.entries
    when (key) {
        Key.Equals, Key.Plus, Key.NumPadAdd -> actions.setSpeed(speeds[minOf(state.speed.ordinal + 1, speeds.lastIndex)])
        Key.Minus, Key.NumPadSubtract -> actions.setSpeed(speeds[maxOf(state.speed.ordinal - 1, 0)])
        Key.Spacebar, Key.K -> actions.togglePlay()
        Key.DirectionRight, Key.L -> actions.stepForward()
        Key.DirectionLeft, Key.J -> actions.stepBack()
        Key.MoveHome -> actions.reset()
        Key.MoveEnd -> actions.jumpToEnd()
        else -> return false
    }
    return true
}

@Composable
private fun Header(info: AlgorithmInfo, onRandomise: () -> Unit, onBack: (() -> Unit)?) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) BackButton(onBack)
        Text(
            textOf(info.nameKey),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        RandomiseButton(onRandomise)
    }
}

@Composable
private fun Bars(state: PlayerUiState, modifier: Modifier) {
    ArrayBars(
        array = state.array,
        highlight = state.highlight,
        animationMs = state.animationMs,
        description = stringResource(Res.string.bars_description, state.array.values.joinToString()),
        modifier = modifier.heightIn(min = 160.dp),
    )
}

@Composable
internal fun ExplanationCard(state: PlayerUiState, modifier: Modifier = Modifier) {
    Surface(
        modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(
                stringResource(Res.string.step_counter, state.position, state.trace.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val text = when (val step = state.currentStep) {
                null -> stringResource(Res.string.step_start)
                else -> textOf(step.explanation)
            }
            val done = if (state.atEnd && state.position > 0) stringResource(Res.string.step_done, state.trace.size) else null
            // Reserve two lines so the layout below does not jump as text length changes.
            AnimatedContent(
                targetState = listOfNotNull(text, done).joinToString(" "),
                // Old text leaves first, then new text arrives: the two never overlap.
                transitionSpec = {
                    (fadeIn(tween(220, delayMillis = 90)) + slideInVertically(tween(220, delayMillis = 90)) { it / 5 }) togetherWith
                        fadeOut(tween(90))
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).semantics { liveRegion = LiveRegionMode.Polite },
                contentAlignment = Alignment.CenterStart,
            ) { message ->
                Text(message, style = MaterialTheme.typography.bodyLarge)
            }
        }
    }
}

@Composable
private fun Controls(state: PlayerUiState, actions: PlayerActions) {
    PlayerControls(
        position = state.position,
        total = state.trace.size,
        isPlaying = state.isPlaying,
        speed = state.speed,
        actions = actions,
        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp),
    )
}

@Composable
private fun Facts(info: AlgorithmInfo) {
    Column(Modifier.padding(bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val style = MaterialTheme.typography.bodyMedium
        Text(stringResource(Res.string.info_time, info.time.best, info.time.average, info.time.worst), style = style)
        Text(stringResource(Res.string.info_space, info.space), style = style)
        when (info.stable) {
            true -> Text(stringResource(Res.string.info_stable), style = style)
            false -> Text(stringResource(Res.string.info_not_stable), style = style)
            null -> Unit
        }
    }
}

@Preview
@Composable
private fun VisualiserContentPreview() = AppTheme {
    val trace = BubbleSort.trace(BubbleSort.sampleInput())
    Surface {
        VisualiserContent(
            BubbleSort.info,
            PlayerUiState(trace, position = 3, array = trace.stateAt(3)),
            PlayerActions(),
        )
    }
}
