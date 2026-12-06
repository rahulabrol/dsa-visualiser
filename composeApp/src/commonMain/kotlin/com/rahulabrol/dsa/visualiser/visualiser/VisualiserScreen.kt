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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.core.AlgorithmInfo
import com.rahulabrol.dsa.visualiser.core.ArrayInput
import com.rahulabrol.dsa.visualiser.player.PlayerActions
import com.rahulabrol.dsa.visualiser.player.PlayerControls
import com.rahulabrol.dsa.visualiser.player.Speed
import com.rahulabrol.dsa.visualiser.player.PlayerUiState
import com.rahulabrol.dsa.visualiser.player.PlayerViewModel
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledTonalButton
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import visualiser.composeapp.generated.resources.action_edit_input_short
import visualiser.composeapp.generated.resources.action_randomise_short
import visualiser.composeapp.generated.resources.ic_edit
import visualiser.composeapp.generated.resources.ic_shuffle
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.Badge
import com.rahulabrol.dsa.visualiser.ui.Space
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.navigationBarsPadding
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.bars_description
import visualiser.composeapp.generated.resources.info_not_stable
import visualiser.composeapp.generated.resources.info_space
import visualiser.composeapp.generated.resources.info_stable
import visualiser.composeapp.generated.resources.info_average
import visualiser.composeapp.generated.resources.info_best
import visualiser.composeapp.generated.resources.info_title
import visualiser.composeapp.generated.resources.info_worst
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
            setInput = viewModel::setInput,
        )
    }
    VisualiserContent(viewModel.algorithm.info, state, actions, onBack, parseInput = viewModel::parseInput)
}

/**
 * Stateless screen: draws one [PlayerUiState] and reports user actions.
 *
 * @param parseInput reads a typed array with the algorithm's rules.
 */
@Composable
fun VisualiserContent(
    info: AlgorithmInfo,
    state: PlayerUiState,
    actions: PlayerActions,
    onBack: (() -> Unit)? = null,
    parseInput: (String) -> ArrayInput.Result = { ArrayInput.parse(it) },
) {
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    var editing by remember { mutableStateOf(false) }
    fun closeEditor() {
        editing = false
        // Give keyboard shortcuts back to the player (the dialog had focus).
        runCatching { focus.requestFocus() }
    }
    if (editing) {
        InputDialog(
            initial = state.trace.initial.values,
            values = info.values,
            parse = parseInput,
            onRun = { values ->
                actions.setInput(values)
                closeEditor()
            },
            onDismiss = ::closeEditor,
        )
    }

    BoxWithConstraints(
        Modifier
            .fillMaxSize()
            .focusRequester(focus)
            .focusable()
            .onKeyEvent { event -> event.type == KeyEventType.KeyDown && handleKey(event.key, state, actions) },
    ) {
        val wide = maxWidth >= WideLayoutMinWidth
        AppScaffold(
            title = textOf(info.nameKey),
            onBack = onBack,
            // Phones: the player is pinned to the bottom so it is always within thumb reach.
            bottomBar = { if (!wide) ControlsBar(state, actions) },
        ) { padding ->
            if (wide) {
                Row(
                    Modifier.fillMaxSize().padding(padding).padding(horizontal = Space.edge, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(Space.section),
                ) {
                    Column(Modifier.weight(1.4f).fillMaxSize(), verticalArrangement = Arrangement.spacedBy(Space.gap)) {
                        Stage(state, Modifier.weight(1f).fillMaxWidth(), onEdit = { editing = true }, onRandom = actions.randomise, fill = true)
                        Controls(state, actions)
                    }
                    Column(
                        Modifier.weight(1f).fillMaxSize().verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(Space.gap),
                    ) {
                        PseudocodePanel(info.pseudocode, state.currentStep?.line, Modifier.fillMaxWidth())
                        Facts(info)
                    }
                }
            } else {
                // Bars, explanation and the highlighted code line fit on screen together.
                Column(
                    Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = Space.edge),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Stage(state, Modifier.fillMaxWidth(), onEdit = { editing = true }, onRandom = actions.randomise)
                    PseudocodePanel(info.pseudocode, state.currentStep?.line, Modifier.fillMaxWidth())
                    Facts(info)
                    Spacer(Modifier.height(Space.edge))
                }
            }
        }
    }
}

/**
 * The "stage" the algorithm plays on, as one panel: labelled input buttons, the bars and their
 * legend, then the current step in words, right under the bars it describes.
 *
 * @param fill wide layout: the bars take the panel's spare height. Phones (in a scrolling
 *   column, where there is no spare height) use a fixed bar height instead.
 */
@Composable
private fun Stage(state: PlayerUiState, modifier: Modifier, onEdit: () -> Unit, onRandom: () -> Unit, fill: Boolean = false) {
    AppCard(modifier, padding = PaddingValues(start = 12.dp, end = 12.dp, top = 8.dp, bottom = 12.dp)) {
        // Visible words, not bare icons, so new learners find custom input.
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            InputButton(Res.string.action_edit_input_short, Res.drawable.ic_edit, onEdit)
            InputButton(Res.string.action_randomise_short, Res.drawable.ic_shuffle, onRandom)
            Spacer(Modifier.weight(1f))
            StepCounter(state)
        }
        if (fill) {
            Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Bars(state, Modifier.fillMaxWidth().heightIn(max = 420.dp).fillMaxSize())
            }
        } else {
            Bars(state, Modifier.fillMaxWidth().height(176.dp + if (state.hasCounts) CountsRowHeight else 0.dp))
        }
        Spacer(Modifier.height(6.dp))
        Legend()
        HorizontalDivider(Modifier.padding(vertical = 8.dp), color = MaterialTheme.colorScheme.outlineVariant)
        Column(Modifier.padding(horizontal = 4.dp)) { Explanation(state, counter = false) }
    }
}

/** A small tonal button with an icon and a short word, for the stage's input actions. */
@Composable
private fun InputButton(label: StringResource, icon: DrawableResource, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier.height(36.dp),
        shape = MaterialTheme.shapes.small,
        contentPadding = PaddingValues(start = 10.dp, end = 12.dp),
    ) {
        AppIcon(icon, null, size = 18.dp)
        Spacer(Modifier.width(6.dp))
        Text(stringResource(label), style = MaterialTheme.typography.labelLarge, maxLines = 1)
    }
}

@Composable
private fun ControlsBar(state: PlayerUiState, actions: PlayerActions) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Controls(state, actions)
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
private fun Bars(state: PlayerUiState, modifier: Modifier) {
    ArrayBars(
        array = state.array,
        highlight = state.highlight,
        animationMs = state.animationMs,
        description = stringResource(Res.string.bars_description, state.array.values.joinToString()),
        modifier = modifier.heightIn(min = 160.dp),
        reserveCounts = state.hasCounts,
    )
}

@Composable
internal fun ExplanationCard(state: PlayerUiState, modifier: Modifier = Modifier, framed: Boolean = true) {
    if (framed) {
        AppCard(modifier.fillMaxWidth(), padding = PaddingValues(horizontal = Space.edge, vertical = 12.dp)) { Explanation(state) }
    } else {
        Column(modifier.fillMaxWidth()) { Explanation(state) }
    }
}

@Composable
private fun StepCounter(state: PlayerUiState) {
    Text(
        stringResource(Res.string.step_counter, state.position, state.trace.size),
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 1,
    )
}

/** The current step's sentence, after the step counter unless [counter] is false (shown elsewhere). */
@Composable
private fun Explanation(state: PlayerUiState, counter: Boolean = true) {
    if (counter) StepCounter(state)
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

@Composable
private fun Controls(state: PlayerUiState, actions: PlayerActions) {
    PlayerControls(
        position = state.position,
        total = state.trace.size,
        isPlaying = state.isPlaying,
        speed = state.speed,
        actions = actions,
        modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).padding(horizontal = 8.dp),
    )
}

/** Complexity and stability as labelled chips: Best / Average / Worst, Space, Stable. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Facts(info: AlgorithmInfo) {
    val scheme = MaterialTheme.colorScheme
    AppCard(Modifier.fillMaxWidth()) {
        Text(stringResource(Res.string.info_title), style = MaterialTheme.typography.titleSmall)
        Spacer(Modifier.height(10.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Badge(stringResource(Res.string.info_best, info.time.best), AppTheme.colors.easyContainer, AppTheme.colors.easy)
            Badge(stringResource(Res.string.info_average, info.time.average), AppTheme.colors.mediumContainer, AppTheme.colors.medium)
            Badge(stringResource(Res.string.info_worst, info.time.worst), AppTheme.colors.hardContainer, AppTheme.colors.hard)
            Badge(stringResource(Res.string.info_space, info.space), scheme.surfaceContainerHigh, scheme.onSurface)
            when (info.stable) {
                true -> Badge(stringResource(Res.string.info_stable), scheme.surfaceContainerHigh, scheme.onSurface)
                false -> Badge(stringResource(Res.string.info_not_stable), scheme.surfaceContainerHigh, scheme.onSurface)
                null -> Unit
            }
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
