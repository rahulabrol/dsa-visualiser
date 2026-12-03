package com.rahulabrol.dsa.visualiser.core

/** Limits for array inputs, so traces stay small on cheap devices. */
object ArrayLimits {
    const val MAX_SIZE = 64
    const val MIN_VALUE = 0
    const val MAX_VALUE = 999

    fun validate(input: List<Int>): InputError? = when {
        input.size > MAX_SIZE -> InputError.TooLarge(MAX_SIZE)
        input.any { it !in MIN_VALUE..MAX_VALUE } -> InputError.ValueOutOfRange(MIN_VALUE, MAX_VALUE)
        else -> null
    }
}

/**
 * State of an array algorithm.
 *
 * @property sorted indices known to be in their final position (rendered with a distinct
 *   pattern and label, not colour alone).
 */
data class ArrayState(
    val values: List<Int>,
    val sorted: Set<Int> = emptySet(),
)

/** Actions on an [ArrayState]. Highlighting comes from the current action, not from the state. */
sealed interface ArrayAction : Action<ArrayState> {

    /** Look at two indices; no change. */
    data class Compare(val i: Int, val j: Int) : ArrayAction {
        override fun applyTo(state: ArrayState) = state
    }

    data class Swap(val i: Int, val j: Int) : ArrayAction {
        override fun applyTo(state: ArrayState): ArrayState {
            val values = state.values.toMutableList()
            values[i] = values[j].also { values[j] = values[i] }
            return state.copy(values = values)
        }
    }

    data class Set(val index: Int, val value: Int) : ArrayAction {
        override fun applyTo(state: ArrayState): ArrayState {
            val values = state.values.toMutableList()
            values[index] = value
            return state.copy(values = values)
        }
    }

    data class MarkSorted(val indices: kotlin.collections.Set<Int>) : ArrayAction {
        override fun applyTo(state: ArrayState) = state.copy(sorted = state.sorted + indices)
    }
}
