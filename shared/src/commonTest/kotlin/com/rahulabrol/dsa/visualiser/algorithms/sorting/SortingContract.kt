package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.Algorithm
import com.rahulabrol.dsa.visualiser.core.ArrayLimits
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.core.InputError
import com.rahulabrol.dsa.visualiser.core.Trace
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** Tests every sorting algorithm must pass. Subclass it once per algorithm. */
abstract class SortingContract(private val algorithm: Algorithm<List<Int>, ArrayState>) {

    /**
     * [raw] scaled into the algorithm's allowed values, keeping order (sorted stays sorted,
     * equal stays equal). Unchanged for algorithms that accept the full range.
     */
    private fun fit(raw: List<Int>): List<Int> {
        val values = algorithm.info.values
        val top = raw.maxOrNull() ?: return raw
        if (top <= values.last) return raw
        return raw.map { values.first + (it.toLong() * (values.last - values.first) / top).toInt() }
    }

    private fun trace(raw: List<Int>) = algorithm.trace(fit(raw))

    private fun check(raw: List<Int>) {
        val input = fit(raw)
        val trace = algorithm.trace(input)
        val expected = input.sorted()
        assertEquals(input, trace.initial.values, "initial state must be the input")
        assertEquals(expected, trace.final.values, "trace must replay to the sorted result for $input")
        assertEquals(input.indices.toSet(), trace.final.sorted, "every index must end marked sorted")
        assertEquals(input.indices.toList(), trace.final.ids.sorted(), "ids must stay a permutation")
        trace.final.ids.forEachIndexed { index, id ->
            assertEquals(input[id], trace.final.values[index], "element $id must carry its value")
        }
        assertEquals(emptyMap(), trace.final.pointers, "pointers must be cleared at the end")
        if (algorithm.info.stable == true) {
            val idsByValue = trace.final.ids.groupBy { input[it] }
            idsByValue.forEach { (value, ids) ->
                assertEquals(ids.sorted(), ids, "stable sort must keep equal values ($value) in order")
            }
        }
        trace.steps.forEach { step ->
            assertTrue(step.line in algorithm.info.pseudocode.indices, "bad line ${step.line}")
        }
    }

    @Test fun empty() = check(emptyList())
    @Test fun single() = check(listOf(7))
    @Test fun two() { check(listOf(2, 1)); check(listOf(1, 2)) }
    @Test fun duplicates() = check(listOf(3, 1, 3, 3, 0, 1))
    @Test fun allEqual() = check(List(10) { 4 })
    @Test fun alreadySorted() = check((0 until 20).toList())
    @Test fun reverseSorted() = check((20 downTo 0).toList())
    @Test fun sample() = check(algorithm.sampleInput())

    @Test
    fun randomInputs() {
        val random = Random(42)
        repeat(200) {
            val size = random.nextInt(0, ArrayLimits.MAX_SIZE + 1)
            check(List(size) { random.nextInt(ArrayLimits.MIN_VALUE, ArrayLimits.MAX_VALUE + 1) })
        }
    }

    @Test
    fun replayFromAnyIndexMatchesSequentialReplay() {
        val trace = trace(List(40) { (it * 37) % 23 })
        var state = trace.initial
        for (count in 0..trace.size) {
            assertEquals(state, trace.stateAt(count), "stateAt($count)")
            if (count < trace.size) state = trace.steps[count].action.applyTo(state)
        }
    }

    @Test
    fun worstCaseStaysUnderStepCap() {
        val trace = trace((ArrayLimits.MAX_SIZE - 1 downTo 0).toList())
        assertTrue(trace.size <= Trace.MAX_STEPS, "worst case took ${trace.size} steps")
    }

    @Test
    fun validation() {
        assertNull(algorithm.validate(algorithm.sampleInput()))
        assertIs<InputError.TooLarge>(algorithm.validate(List(ArrayLimits.MAX_SIZE + 1) { 1 }))
        assertIs<InputError.ValueOutOfRange>(algorithm.validate(listOf(1, -1)))
        assertIs<InputError.ValueOutOfRange>(algorithm.validate(listOf(ArrayLimits.MAX_VALUE + 1)))
    }
}
