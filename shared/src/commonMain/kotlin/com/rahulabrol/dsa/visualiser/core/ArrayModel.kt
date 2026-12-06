package com.rahulabrol.dsa.visualiser.core

/** Limits for array inputs, so traces stay small on cheap devices. */
object ArrayLimits {
    const val MAX_SIZE = 64
    const val MIN_VALUE = 0
    const val MAX_VALUE = 999

    val VALUES = MIN_VALUE..MAX_VALUE

    /** @param values what this algorithm accepts; never wider than [VALUES]. */
    fun validate(input: List<Int>, values: IntRange = VALUES): InputError? = when {
        input.size > MAX_SIZE -> InputError.TooLarge(MAX_SIZE)
        input.any { it !in values } -> InputError.ValueOutOfRange(values.first, values.last)
        else -> null
    }
}

/**
 * State of an array algorithm.
 *
 * @property ids a stable identity for the element at each index. A [ArrayAction.Swap] moves ids
 *   with their values, so the UI can animate the same bar sliding to its new place (values alone
 *   cannot tell duplicates apart). Starts as `0, 1, 2, ...`.
 * @property sorted indices known to be in their final position (shown with a tick as well as
 *   colour).
 * @property pointers the algorithm's index variables, by the name used in its pseudocode
 *   (e.g. `j`, `j+1`). Names are code identifiers, so they are not translated.
 * @property counts a helper array shown under the bars (counting sort's `count`), or `null`.
 */
data class ArrayState(
    val values: List<Int>,
    val ids: List<Int> = values.indices.toList(),
    val sorted: Set<Int> = emptySet(),
    val pointers: Map<String, Int> = emptyMap(),
    val counts: List<Int>? = null,
) {
    init {
        require(ids.size == values.size) { "ids and values must have the same size" }
    }
}

/**
 * Actions on an [ArrayState]. Highlighting comes from the current action, not from the state.
 * Every action can also move the pointers in the same step: [pointers] replaces them, `null`
 * leaves them as they are.
 */
sealed class ArrayAction : Action<ArrayState> {
    abstract val pointers: Map<String, Int>?

    protected abstract fun change(state: ArrayState): ArrayState

    final override fun applyTo(state: ArrayState): ArrayState {
        val changed = change(state)
        return if (pointers == null) changed else changed.copy(pointers = pointers!!)
    }

    /** Look at two indices; values do not change. */
    data class Compare(val i: Int, val j: Int, override val pointers: Map<String, Int>? = null) : ArrayAction() {
        override fun change(state: ArrayState) = state
    }

    data class Swap(val i: Int, val j: Int, override val pointers: Map<String, Int>? = null) : ArrayAction() {
        override fun change(state: ArrayState): ArrayState {
            val values = state.values.toMutableList()
            values[i] = values[j].also { values[j] = values[i] }
            val ids = state.ids.toMutableList()
            ids[i] = ids[j].also { ids[j] = ids[i] }
            return state.copy(values = values, ids = ids)
        }
    }

    /** Only move the pointers (e.g. `min = j`); values do not change. */
    data class Point(override val pointers: Map<String, Int>) : ArrayAction() {
        override fun change(state: ArrayState) = state
    }

    /**
     * Take the element at [from] out and insert it at [to]; the elements in between shift by one
     * towards [from]. Ids travel with their values, so the UI can show one element moving.
     */
    data class Move(val from: Int, val to: Int, override val pointers: Map<String, Int>? = null) : ArrayAction() {
        override fun change(state: ArrayState): ArrayState {
            val values = state.values.toMutableList()
            val ids = state.ids.toMutableList()
            values.add(to, values.removeAt(from))
            ids.add(to, ids.removeAt(from))
            return state.copy(values = values, ids = ids)
        }
    }

    /** Show a helper array of [size] zeros under the bars. */
    data class ShowCounts(val size: Int, override val pointers: Map<String, Int>? = null) : ArrayAction() {
        override fun change(state: ArrayState) = state.copy(counts = List(size) { 0 })
    }

    /** Add one to `counts[bucket]` for the element at [index]. */
    data class Count(val index: Int, val bucket: Int, override val pointers: Map<String, Int>? = null) : ArrayAction() {
        override fun change(state: ArrayState): ArrayState {
            val counts = checkNotNull(state.counts) { "ShowCounts first" }.toMutableList()
            counts[bucket]++
            return state.copy(counts = counts)
        }
    }

    /**
     * A [Move] that also takes one from `counts[bucket]`: the element is placed from its bucket
     * into its final position [to], which is marked sorted. Only for algorithms that place left
     * to right, so positions before [to] never shift.
     */
    data class Place(val from: Int, val to: Int, val bucket: Int, override val pointers: Map<String, Int>? = null) : ArrayAction() {
        override fun change(state: ArrayState): ArrayState {
            val moved = Move(from, to).applyTo(state)
            val counts = checkNotNull(state.counts) { "ShowCounts first" }.toMutableList()
            counts[bucket]--
            return moved.copy(counts = counts, sorted = state.sorted + to)
        }
    }

    /** Overwrite one value; the element keeps its identity (the bar grows or shrinks in place). */
    data class Set(val index: Int, val value: Int, override val pointers: Map<String, Int>? = null) : ArrayAction() {
        override fun change(state: ArrayState): ArrayState {
            val values = state.values.toMutableList()
            values[index] = value
            return state.copy(values = values)
        }
    }

    data class MarkSorted(
        val indices: kotlin.collections.Set<Int>,
        override val pointers: Map<String, Int>? = null,
    ) : ArrayAction() {
        override fun change(state: ArrayState) = state.copy(sorted = state.sorted + indices)
    }
}
