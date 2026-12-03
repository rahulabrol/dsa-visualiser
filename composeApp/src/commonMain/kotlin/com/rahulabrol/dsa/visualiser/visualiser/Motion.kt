package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.animation.core.CubicBezierEasing
import kotlin.math.PI
import kotlin.math.sin

/**
 * Motion curves for the visualiser. All take the step's linear progress `t` in `0..1`.
 *
 * A swap is choreographed in three beats so the eye can follow it: the travelling element lifts
 * out of the row, slides across, then settles. Everything else eases in one smooth move.
 */
object Motion {
    /** Material "standard" curve: quick start, gentle landing. */
    private val standard = CubicBezierEasing(0.2f, 0f, 0f, 1f)

    /** Symmetric in-out curve for the swap slide: it starts and lands gently, no lurch. */
    private val inOut = CubicBezierEasing(0.45f, 0f, 0.25f, 1f)

    private const val LIFT_END = 0.25f
    private const val DROP_START = 0.75f

    // The slide overlaps the lift and drop slightly so the motion flows instead of stopping dead.
    private const val SLIDE_START = 0.2f
    private const val SLIDE_END = 0.8f

    /** Shared easing for simple moves (height changes, pointer glides, raises). */
    fun ease(t: Float): Float = standard.transform(t.coerceIn(0f, 1f))

    /** Horizontal progress of a swap: still while lifting, slides in the middle, still while dropping. */
    fun slide(t: Float): Float = inOut.transform(((t - SLIDE_START) / (SLIDE_END - SLIDE_START)).coerceIn(0f, 1f))

    /** Vertical lift of a swap, `0..1`: rises, holds while sliding, settles. */
    fun lift(t: Float): Float = when {
        t <= 0f || t >= 1f -> 0f
        t < LIFT_END -> smooth(t / LIFT_END)
        t > DROP_START -> smooth((1f - t) / (1f - DROP_START))
        else -> 1f
    }

    /** Colour changes land early, so you see *which* elements are involved before they move. */
    fun color(t: Float): Float = ease(t / 0.3f)

    /** A brief, gentle grow-and-settle when an element reaches its final place. */
    fun settlePulse(t: Float): Float = if (t <= 0f || t >= 1f) 0f else sin(PI.toFloat() * t)

    private fun smooth(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        return c * c * (3 - 2 * c)
    }
}
