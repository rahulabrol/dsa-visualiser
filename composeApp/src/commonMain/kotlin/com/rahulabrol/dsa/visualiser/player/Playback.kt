package com.rahulabrol.dsa.visualiser.player

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.core.Step
import kotlin.math.min
import kotlin.math.roundToInt

/** Playback speeds. 1× is one step per second: slow enough to read each explanation. */
enum class Speed(val factor: Float, val label: String) {
    QUARTER(0.25f, "0.25"),
    HALF(0.5f, "0.5"),
    NORMAL(1f, "1"),
    DOUBLE(2f, "2"),
    QUADRUPLE(4f, "4"),
}

object Timing {
    const val BASE_INTERVAL_MS = 1000

    /** Animation used when jumping several steps (scrub, reset, jump to end). */
    const val JUMP_ANIMATION_MS = 280

    private const val MAX_STEP_ANIMATION_MS = 1100
    private const val MOTION_SHARE = 0.7f

    /** Time between automatic steps while playing. */
    fun intervalMs(speed: Speed): Long = (BASE_INTERVAL_MS / speed.factor).roundToInt().toLong()

    /**
     * Duration of one step's motion. Always shorter than [intervalMs], so every animation finishes
     * and the result rests on screen briefly before the next step begins.
     */
    fun stepAnimationMs(speed: Speed): Int =
        min(intervalMs(speed) * MOTION_SHARE, MAX_STEP_ANIMATION_MS.toFloat()).roundToInt()
}

/**
 * What the current step points at, by index. Drives colours, markers and arrows.
 *
 * @property swapping indices whose elements travel with the lift–slide–settle motion.
 * @property lifted for a move, the index (after the move) of the one element that lifts out of the
 *   row; `null` for a swap, where the element moving right lifts.
 * @property bucket the helper-array box this step reads or changes (counting sort).
 */
data class Highlight(
    val comparing: Set<Int> = emptySet(),
    val swapping: Set<Int> = emptySet(),
    val changed: Set<Int> = emptySet(),
    val justSorted: Set<Int> = emptySet(),
    val lifted: Int? = null,
    val bucket: Int? = null,
) {
    companion object {
        val None = Highlight()

        fun of(step: Step<ArrayState>?): Highlight = when (val action = step?.action) {
            is ArrayAction.Compare -> Highlight(comparing = setOf(action.i, action.j))
            is ArrayAction.Swap -> Highlight(swapping = setOf(action.i, action.j))
            is ArrayAction.Move -> Highlight(swapping = setOf(action.to), lifted = action.to)
            is ArrayAction.Count -> Highlight(comparing = setOf(action.index), bucket = action.bucket)
            is ArrayAction.Place -> Highlight(swapping = setOf(action.to), lifted = action.to, bucket = action.bucket)
            is ArrayAction.Set -> Highlight(changed = setOf(action.index))
            is ArrayAction.MarkSorted -> Highlight(justSorted = action.indices)
            else -> None
        }
    }
}
