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
}
