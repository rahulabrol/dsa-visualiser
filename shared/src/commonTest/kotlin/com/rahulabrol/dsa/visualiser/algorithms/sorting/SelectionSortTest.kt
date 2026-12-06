package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import kotlin.test.Test
import kotlin.test.assertEquals

class SelectionSortTest : SortingContract(SelectionSort) {

    @Test
    fun alwaysComparesEveryPair() {
        val compares = SelectionSort.trace((0 until 10).toList()).steps.count { it.action is ArrayAction.Compare }
        assertEquals(45, compares)
    }

    @Test
    fun swapsAtMostOncePerPass() {
        val trace = SelectionSort.trace((20 downTo 0).toList())
        assertEquals(10, trace.steps.count { it.action is ArrayAction.Swap })
    }

    @Test
    fun findsTheMinimumThenSwapsItToTheFront() {
        val steps = SelectionSort.trace(listOf(3, 1, 2)).steps
        assertEquals(ArrayAction.Point(mapOf("i" to 0, "min" to 0)), steps[0].action)
        assertEquals(ArrayAction.Compare(1, 0, mapOf("i" to 0, "min" to 0, "j" to 1)), steps[1].action)
        assertEquals(ArrayAction.Point(mapOf("i" to 0, "min" to 1, "j" to 1)), steps[2].action)
        assertEquals(4, steps[2].line)
        val swap = steps.first { it.action is ArrayAction.Swap }
        assertEquals(ArrayAction.Swap(0, 1, mapOf("i" to 0, "min" to 1)), swap.action)
    }
}
