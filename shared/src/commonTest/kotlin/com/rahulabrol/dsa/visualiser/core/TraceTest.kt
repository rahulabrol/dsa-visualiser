package com.rahulabrol.dsa.visualiser.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class TraceTest {

    private data class Add(val n: Int) : Action<Int> {
        override fun applyTo(state: Int) = state + n
    }

    private fun traceOf(count: Int): Trace<Int> {
        val t = TraceBuilder(0)
        repeat(count) { t.step(Add(it), line = 0, "k") }
        return t.build()
    }

    @Test
    fun emptyTrace() {
        val trace = traceOf(0)
        assertEquals(0, trace.final)
        assertEquals(0, trace.stateAt(0))
    }

    @Test
    fun stateAtEveryIndexAcrossCheckpoints() {
        val count = Trace.CHECKPOINT_INTERVAL * 3 + 5
        val trace = traceOf(count)
        for (c in 0..count) assertEquals(c * (c - 1) / 2, trace.stateAt(c), "stateAt($c)")
        assertEquals(trace.stateAt(count), trace.final)
    }

    @Test
    fun stateAtOutOfRangeFails() {
        val trace = traceOf(3)
        assertFailsWith<IllegalArgumentException> { trace.stateAt(-1) }
        assertFailsWith<IllegalArgumentException> { trace.stateAt(4) }
    }

    @Test
    fun builderEnforcesStepCap() {
        val t = TraceBuilder(0)
        repeat(Trace.MAX_STEPS) { t.step(Add(0), line = 0, "k") }
        assertFailsWith<IllegalStateException> { t.step(Add(0), line = 0, "k") }
    }

    @Test
    fun explanationCarriesArgs() {
        val t = TraceBuilder(0)
        t.step(Add(1), line = 2, "step_compare", 5, 3)
        val step = t.build().steps.single()
        assertEquals(Explanation("step_compare", listOf(5, 3)), step.explanation)
        assertEquals(2, step.line)
    }
}
