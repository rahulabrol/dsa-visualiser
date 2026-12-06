package com.rahulabrol.dsa.visualiser.core

enum class Category {
    SORTING, SEARCHING, LINKED_LIST, STACK, QUEUE, TREE, HEAP, GRAPH, DP, STRING,
}

/** Big-O notation strings such as "O(n log n)". Notation is language-neutral, so not translated. */
data class Complexity(val best: String, val average: String, val worst: String)

/**
 * Static facts about an algorithm, shown next to the visualiser.
 *
 * @property id stable identifier, used for navigation and saved progress. Never change it.
 * @property nameKey string resource name of the display name.
 * @property pseudocode one entry per pseudocode line. [Step.line] indexes into this list, so it
 *   must match the implementation line for line.
 * @property stable whether equal elements keep their order; `null` where it does not apply.
 * @property values the values an input may hold (counting sort needs a small range).
 */
data class AlgorithmInfo(
    val id: String,
    val nameKey: String,
    val category: Category,
    val time: Complexity,
    val space: String,
    val stable: Boolean?,
    val pseudocode: List<CodeLine>,
    val values: IntRange = ArrayLimits.VALUES,
)

/**
 * One pseudocode line: [key] is the string resource with the code text, [indent] its nesting
 * level (kept out of the text so translations and XML whitespace rules can't break it).
 */
data class CodeLine(val key: String, val indent: Int = 0)

sealed interface InputError {
    /** Nothing was typed. */
    data object Empty : InputError

    /** [token] is not a whole number. */
    data class NotANumber(val token: String) : InputError
    data class TooLarge(val max: Int) : InputError
    data class ValueOutOfRange(val min: Int, val max: Int) : InputError
}

/**
 * An algorithm as a pure function from input [I] to a [Trace] over state [S].
 * The UI never runs algorithm logic itself; it only replays the trace.
 */
interface Algorithm<I, S> {
    val info: AlgorithmInfo

    /** A small input that shows the algorithm's interesting behaviour. */
    fun sampleInput(): I

    /** `null` if [input] can be traced, otherwise why not. [trace] requires a valid input. */
    fun validate(input: I): InputError?

    fun trace(input: I): Trace<S>
}
