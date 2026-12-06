package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import kotlin.test.Test
import kotlin.test.assertEquals

class InsertionSortTest : SortingContract(InsertionSort) {

    @Test
    fun sortedInputNeedsOneComparePerElement() {
        val trace = InsertionSort.trace((0 until 10).toList())
        assertEquals(9, trace.steps.count { it.action is ArrayAction.Compare })
        assertEquals(0, trace.steps.count { it.action is ArrayAction.Swap })
    }

    @Test
    fun swapsEqualTheNumberOfInversions() {
        val input = listOf(4, 7, 2, 6, 1, 5)
        val inversions = input.indices.sumOf { i -> (i + 1 until input.size).count { input[i] > input[it] } }
        assertEquals(inversions, InsertionSort.trace(input).steps.count { it.action is ArrayAction.Swap })
    }

    @Test
    fun nothingIsMarkedSortedBeforeTheEnd() {
        val trace = InsertionSort.trace(InsertionSort.sampleInput())
        assertEquals(emptySet(), trace.stateAt(trace.size - 1).sorted)
        assertEquals("step_all_sorted", trace.steps.last().explanation.key)
    }
}
