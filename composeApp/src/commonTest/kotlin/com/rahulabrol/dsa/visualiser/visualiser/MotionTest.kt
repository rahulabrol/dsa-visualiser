package com.rahulabrol.dsa.visualiser.visualiser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MotionTest {

    private val samples = (0..100).map { it / 100f }

    @Test
    fun everyCurveStartsAtRestAndLands() {
        assertEquals(0f, Motion.ease(0f))
        assertEquals(1f, Motion.ease(1f), 1e-4f)
        assertEquals(0f, Motion.slide(0f))
        assertEquals(1f, Motion.slide(1f), 1e-4f)
        assertEquals(0f, Motion.lift(0f))
        assertEquals(0f, Motion.lift(1f))
        assertEquals(0f, Motion.settlePulse(0f))
        assertEquals(1f, Motion.color(1f), 1e-4f)
    }

    @Test
    fun swapLiftsBeforeSlidingAndSettlesAfter() {
        // While lifting, the element has barely moved sideways.
        assertTrue(Motion.lift(0.2f) > 0.8f)
        assertTrue(Motion.slide(0.2f) < 0.01f)
        // Fully lifted for the middle of the slide.
        assertEquals(1f, Motion.lift(0.5f))
        // Sideways motion is finished before it settles.
        assertTrue(Motion.slide(0.8f) > 0.99f)
        assertTrue(Motion.lift(0.9f) < 0.5f)
    }

    @Test
    fun motionNeverReversesOrOvershoots() {
        for (curve in listOf(Motion::ease, Motion::slide, Motion::color)) {
            samples.zipWithNext().forEach { (a, b) -> assertTrue(curve(b) >= curve(a) - 1e-5f) }
            samples.forEach { assertTrue(curve(it) in -1e-5f..1.00001f) }
        }
        samples.forEach { assertTrue(Motion.lift(it) in 0f..1f) }
    }

    @Test
    fun colourLandsBeforeMotion() {
        assertTrue(Motion.color(0.3f) > 0.99f)
        assertTrue(Motion.slide(0.3f) < 0.3f)
    }
}
