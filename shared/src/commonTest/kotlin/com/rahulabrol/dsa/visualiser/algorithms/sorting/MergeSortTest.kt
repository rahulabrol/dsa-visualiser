package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MergeSortTest : SortingContract(MergeSort) {

    @Test
    fun takingFromTheRightMovesItInFrontOfTheLeftHalf() {
        val trace = MergeSort.trace(listOf(2, 1))
        val move = trace.steps.single { it.action is ArrayAction.Move }
        assertEquals(ArrayAction.Move(1, 0, mapOf("i" to 1, "j" to 2)), move.action)
        assertEquals(8, move.line)
    }

    @Test
    fun eachMergeLeavesItsRangeSorted() {
        val input = listOf(5, 2, 7, 1, 6, 3, 8, 4)
        val trace = MergeSort.trace(input)
        trace.steps.forEachIndexed { index, step ->
            if (step.explanation.key == "step_merge_rest") {
                // The merge that just ended started at the last step_merge_start.
                val start = trace.steps.subList(0, index).indexOfLast { it.explanation.key == "step_merge_start" }
                val (lo, _, _, hi) = trace.steps[start].explanation.args.map { it as Int }
                val values = trace.stateAt(index + 1).values.subList(lo, hi + 1)
                assertEquals(values.sorted(), values, "range $lo..$hi after merge")
            }
        }
    }

    @Test
    fun comparesStayWithinNLogN() {
        val n = 64
        val compares = MergeSort.trace((n - 1 downTo 0).toList()).steps.count { it.action is ArrayAction.Compare }
        assertTrue(compares <= n * 6, "$compares compares")
    }
}
