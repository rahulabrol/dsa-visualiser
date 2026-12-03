package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import kotlin.test.Test
import kotlin.test.assertEquals

class BubbleSortTest : SortingContract(BubbleSort) {

    @Test
    fun sortedInputExitsAfterOnePass() {
        val trace = BubbleSort.trace(listOf(1, 2, 3, 4))
        val compares = trace.steps.count { it.action is ArrayAction.Compare }
        assertEquals(3, compares)
        assertEquals("step_no_swaps", trace.steps.last().explanation.key)
    }

    @Test
    fun pointersAreClearedWhenDone() {
        val trace = BubbleSort.trace(BubbleSort.sampleInput())
        assertEquals(emptyMap(), trace.final.pointers)
        val compare = trace.steps.indexOfFirst { it.action is ArrayAction.Compare }
        assertEquals(mapOf("j" to 0, "j+1" to 1), trace.stateAt(compare + 1).pointers)
    }

    @Test
    fun firstStepsOfSample() {
        val steps = BubbleSort.trace(listOf(5, 1, 4)).steps.take(3)
        val p01 = mapOf("j" to 0, "j+1" to 1)
        assertEquals(ArrayAction.Compare(0, 1, p01), steps[0].action)
        assertEquals(listOf<Any>(5, 1), steps[0].explanation.args)
        assertEquals(ArrayAction.Swap(0, 1, p01), steps[1].action)
        assertEquals(4, steps[1].line)
        assertEquals(ArrayAction.Compare(1, 2, mapOf("j" to 1, "j+1" to 2)), steps[2].action)
    }
}
