package com.rahulabrol.dsa.visualiser.visualiser

import kotlin.test.Test
import kotlin.test.assertEquals

class PointerLabelsTest {

    @Test
    fun pointersAtTheSamePlaceShareOneLabel() {
        val groups = groupPointers(mapOf("i" to 0f, "min" to 2f, "j" to 2f))
        assertEquals(listOf(listOf("i") to 0f, listOf("min", "j") to 2f), groups)
    }

    @Test
    fun separatePointersKeepTheirOwnLabels() {
        val groups = groupPointers(mapOf("j" to 1f, "j+1" to 2f))
        assertEquals(listOf(listOf("j") to 1f, listOf("j+1") to 2f), groups)
    }

    @Test
    fun pointersPassingEachOtherMergeOnlyWhenClose() {
        assertEquals(1, groupPointers(mapOf("a" to 1.0f, "b" to 1.2f)).size)
        assertEquals(2, groupPointers(mapOf("a" to 1.0f, "b" to 1.5f)).size)
    }
}
