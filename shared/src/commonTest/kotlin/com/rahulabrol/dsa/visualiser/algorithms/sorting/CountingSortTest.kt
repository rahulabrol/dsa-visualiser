package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import com.rahulabrol.dsa.visualiser.core.InputError
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CountingSortTest : SortingContract(CountingSort) {

    @Test
    fun neverComparesTwoElements() {
        val trace = CountingSort.trace(CountingSort.sampleInput())
        assertTrue(trace.steps.none { it.action is ArrayAction.Compare || it.action is ArrayAction.Swap })
    }

    @Test
    fun countsEveryValueThenEmptiesTheBuckets() {
        val input = listOf(2, 0, 2, 9)
        val trace = CountingSort.trace(input)
        val counted = trace.stateAt(1 + input.size).counts
        assertEquals(listOf(1, 0, 2, 0, 0, 0, 0, 0, 0, 1), counted)
        assertEquals(List(10) { 0 }, trace.final.counts)
    }

    @Test
    fun stepCountIsLinear() {
        val n = 64
        assertEquals(1 + n + n + 1, CountingSort.trace(List(n) { it % 10 }).size)
    }

    @Test
    fun onlySmallValuesAreAccepted() {
        assertEquals(InputError.ValueOutOfRange(0, 9), CountingSort.validate(listOf(3, 10)))
    }
}
