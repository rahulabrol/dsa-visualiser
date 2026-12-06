package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import kotlin.test.Test
import kotlin.test.assertEquals

class QuickSortTest : SortingContract(QuickSort) {

    @Test
    fun pivotIsTheLastElementAndLandsInPlace() {
        val trace = QuickSort.trace(listOf(3, 1, 4, 2))
        assertEquals(ArrayAction.Point(mapOf("pivot" to 3, "i" to 0)), trace.steps[0].action)
        val firstPlaced = trace.steps.first { it.action is ArrayAction.MarkSorted }
        assertEquals(ArrayAction.MarkSorted(setOf(1), emptyMap()), firstPlaced.action)
        assertEquals(listOf<Any>(2), firstPlaced.explanation.args)
    }

    @Test
    fun everyElementIsComparedWithThePivot() {
        val trace = QuickSort.trace(listOf(3, 1, 4, 2))
        val first = trace.steps.takeWhile { it.action !is ArrayAction.MarkSorted }
        assertEquals(3, first.count { it.action is ArrayAction.Compare })
        first.filter { it.action is ArrayAction.Compare }.forEach { assertEquals(3, (it.action as ArrayAction.Compare).j) }
    }

    @Test
    fun sortedInputIsTheWorstCase() {
        val n = 30
        val compares = QuickSort.trace((0 until n).toList()).steps.count { it.action is ArrayAction.Compare }
        assertEquals(n * (n - 1) / 2, compares)
    }
}
