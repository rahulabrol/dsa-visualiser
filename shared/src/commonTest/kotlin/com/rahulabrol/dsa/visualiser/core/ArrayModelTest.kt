package com.rahulabrol.dsa.visualiser.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ArrayModelTest {

    private val start = ArrayState(listOf(5, 1, 5))

    @Test
    fun swapMovesValuesAndIdentities() {
        val after = ArrayAction.Swap(0, 1).applyTo(start)
        assertEquals(listOf(1, 5, 5), after.values)
        assertEquals(listOf(1, 0, 2), after.ids)
    }

    @Test
    fun setKeepsIdentity() {
        val after = ArrayAction.Set(2, 9).applyTo(start)
        assertEquals(listOf(5, 1, 9), after.values)
        assertEquals(start.ids, after.ids)
    }

    @Test
    fun moveShiftsTheElementsInBetween() {
        val state = ArrayState(listOf(1, 4, 6, 2))
        val after = ArrayAction.Move(3, 1).applyTo(state)
        assertEquals(listOf(1, 2, 4, 6), after.values)
        assertEquals(listOf(0, 3, 1, 2), after.ids)
        val back = ArrayAction.Move(1, 3).applyTo(after)
        assertEquals(state, back)
    }

    @Test
    fun pointOnlyMovesPointers() {
        val after = ArrayAction.Point(mapOf("min" to 2)).applyTo(start)
        assertEquals(start.copy(pointers = mapOf("min" to 2)), after)
    }

    @Test
    fun compareChangesNothing() = assertEquals(start, ArrayAction.Compare(0, 2).applyTo(start))

    @Test
    fun markSortedAccumulates() {
        val after = ArrayAction.MarkSorted(setOf(1)).applyTo(ArrayAction.MarkSorted(setOf(2)).applyTo(start))
        assertEquals(setOf(1, 2), after.sorted)
    }

    @Test
    fun pointersMoveWithTheActionOrStay() {
        val moved = ArrayAction.Compare(0, 1, mapOf("j" to 0)).applyTo(start)
        assertEquals(mapOf("j" to 0), moved.pointers)
        assertEquals(moved.pointers, ArrayAction.Swap(0, 1).applyTo(moved).pointers)
        assertEquals(emptyMap(), ArrayAction.MarkSorted(setOf(0), emptyMap()).applyTo(moved).pointers)
    }

    @Test
    fun limits() {
        assertNull(ArrayLimits.validate(emptyList()))
        assertNull(ArrayLimits.validate(listOf(ArrayLimits.MIN_VALUE, ArrayLimits.MAX_VALUE)))
    }

    @Test
    fun countsAreCountedAndPlacedFrom() {
        val state = ArrayAction.ShowCounts(3).applyTo(ArrayState(listOf(2, 0)))
        val counted = ArrayAction.Count(1, 0).applyTo(ArrayAction.Count(0, 2).applyTo(state))
        assertEquals(listOf(1, 0, 1), counted.counts)
        val placed = ArrayAction.Place(1, 0, 0).applyTo(counted)
        assertEquals(listOf(0, 2), placed.values)
        assertEquals(listOf(1, 0), placed.ids)
        assertEquals(listOf(0, 0, 1), placed.counts)
        assertEquals(setOf(0), placed.sorted)
    }
}
