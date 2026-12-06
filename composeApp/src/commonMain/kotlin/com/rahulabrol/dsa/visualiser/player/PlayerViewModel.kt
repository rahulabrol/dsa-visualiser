package com.rahulabrol.dsa.visualiser.player

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rahulabrol.dsa.visualiser.algorithms.ArrayAlgorithm
import com.rahulabrol.dsa.visualiser.core.ArrayInput
import com.rahulabrol.dsa.visualiser.core.ArrayLimits
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.core.Step
import com.rahulabrol.dsa.visualiser.core.Trace
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random


/**
 * Everything the visualiser screen needs to draw one moment of playback.
 *
 * @property position number of steps applied, `0..trace.size`.
 * @property animationMs how long the move into this position should take.
 */
data class PlayerUiState(
    val trace: Trace<ArrayState>,
    val position: Int = 0,
    val array: ArrayState = trace.initial,
    val isPlaying: Boolean = false,
    val speed: Speed = Speed.NORMAL,
    val animationMs: Int = Timing.stepAnimationMs(Speed.NORMAL),
) {
    /** The step that produced the current state, or `null` before the first step. */
    val currentStep: Step<ArrayState>? get() = if (position > 0) trace.steps[position - 1] else null
    val highlight: Highlight get() = Highlight.of(currentStep)
    val atStart: Boolean get() = position == 0
    val atEnd: Boolean get() = position == trace.size

    /** Whether this run shows a helper array (counting sort); space is kept for it from the start. */
    val hasCounts: Boolean get() = trace.final.counts != null
}

/** Plays back a precomputed trace. Never runs algorithm logic itself, only moves the position. */
/**
 * @param input the array to start with, e.g. a lesson's example; the algorithm's sample when
 *   `null` or invalid.
 */
class PlayerViewModel(
    val algorithm: ArrayAlgorithm,
    private val random: Random = Random.Default,
    input: List<Int>? = null,
) : ViewModel() {

    private val start = input?.takeIf { algorithm.validate(it) == null } ?: algorithm.sampleInput()
    private val _state = MutableStateFlow(PlayerUiState(algorithm.trace(start)))
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private var playJob: Job? = null

    fun togglePlay() = if (_state.value.isPlaying) pause() else play()

    fun play() {
        if (_state.value.isPlaying) return
        val restarting = _state.value.atEnd
        if (restarting) moveTo(0, Timing.JUMP_ANIMATION_MS)
        _state.update { it.copy(isPlaying = true) }
        playJob = viewModelScope.launch {
            // Let the glide back to the start finish before step 1 moves anything.
            if (restarting) delay(Timing.JUMP_ANIMATION_MS + RESTART_PAUSE_MS)
            while (isActive && !_state.value.atEnd) {
                val speed = _state.value.speed
                moveTo(_state.value.position + 1, Timing.stepAnimationMs(speed))
                delay(Timing.intervalMs(speed))
            }
            _state.update { it.copy(isPlaying = false) }
        }
    }

    fun pause() {
        playJob?.cancel()
        playJob = null
        _state.update { it.copy(isPlaying = false) }
    }

    fun stepForward() {
        pause()
        val s = _state.value
        if (!s.atEnd) moveTo(s.position + 1, Timing.stepAnimationMs(s.speed))
    }

    fun stepBack() {
        pause()
        val s = _state.value
        if (!s.atStart) moveTo(s.position - 1, Timing.stepAnimationMs(s.speed))
    }

    /** Scrubbing: no step-by-step motion, just a short glide to the new state. */
    fun seek(position: Int) {
        pause()
        val target = position.coerceIn(0, _state.value.trace.size)
        if (target == _state.value.position) return
        val single = kotlin.math.abs(target - _state.value.position) == 1
        moveTo(target, if (single) Timing.stepAnimationMs(_state.value.speed) else Timing.JUMP_ANIMATION_MS)
    }

    fun reset() = seek(0)

    fun jumpToEnd() = seek(_state.value.trace.size)

    fun setSpeed(speed: Speed) = _state.update { it.copy(speed = speed) }

    /** New random input of the sample's size; replaces the trace and starts from the beginning. */
    fun randomise() {
        pause()
        val size = algorithm.sampleInput().size.coerceAtLeast(MIN_RANDOM_SIZE)
        // Values from 5 to 99 read well as bars; algorithms with a small range use all of it.
        val allowed = algorithm.info.values
        val range = if (allowed.last < RANDOM_MAX) allowed else maxOf(RANDOM_MIN, allowed.first)..RANDOM_MAX
        val input = List(size) { random.nextInt(range.first, range.last + 1) }
        check(algorithm.validate(input) == null)
        val speed = _state.value.speed
        _state.value = PlayerUiState(algorithm.trace(input), speed = speed)
    }

    /** Reads typed text with this algorithm's rules; a [ArrayInput.Result.Valid] can be passed to [setInput]. */
    fun parseInput(text: String): ArrayInput.Result = ArrayInput.parse(text, algorithm.info.values, algorithm::validate)

    /** The learner's own array; replaces the trace and starts from the beginning. Ignores invalid input. */
    fun setInput(values: List<Int>) {
        if (algorithm.validate(values) != null) return
        pause()
        _state.value = PlayerUiState(algorithm.trace(values), speed = _state.value.speed)
    }

    private fun moveTo(position: Int, animationMs: Int) = _state.update {
        it.copy(position = position, array = it.trace.stateAt(position), animationMs = animationMs)
    }

    override fun onCleared() = pause()

    private companion object {
        const val RESTART_PAUSE_MS = 300L
        const val MIN_RANDOM_SIZE = 6
        const val RANDOM_MIN = 5
        val RANDOM_MAX = minOf(99, ArrayLimits.MAX_VALUE)
    }
}
