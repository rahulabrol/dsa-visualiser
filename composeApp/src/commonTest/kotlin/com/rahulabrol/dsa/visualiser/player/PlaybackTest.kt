package com.rahulabrol.dsa.visualiser.player

import com.rahulabrol.dsa.visualiser.core.ArrayAction
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.core.Explanation
import com.rahulabrol.dsa.visualiser.core.Step
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PlaybackTest {

    @Test
    fun everyAnimationFinishesBeforeTheNextStep() {
        Speed.entries.forEach { speed ->
            val anim = Timing.stepAnimationMs(speed)
            val interval = Timing.intervalMs(speed)
            assertTrue(anim < interval, "$speed: animation $anim ms must be shorter than interval $interval ms")
            assertTrue(interval - anim >= 70, "$speed: result must rest on screen before the next step")
        }
    }

    @Test
    fun fasterSpeedsAreFaster() {
        val intervals = Speed.entries.map { Timing.intervalMs(it) }
        assertEquals(intervals.sortedDescending(), intervals)
        assertEquals(1000L, Timing.intervalMs(Speed.NORMAL))
    }

    private fun step(action: ArrayAction) = Step<ArrayState>(action, Explanation("k"), 0)

    @Test
    fun highlightFollowsTheAction() {
        assertEquals(Highlight.None, Highlight.of(null))
        assertEquals(setOf(1, 2), Highlight.of(step(ArrayAction.Compare(1, 2))).comparing)
        assertEquals(setOf(0, 3), Highlight.of(step(ArrayAction.Swap(0, 3))).swapping)
        assertEquals(setOf(4), Highlight.of(step(ArrayAction.Set(4, 1))).changed)
        assertEquals(setOf(5, 6), Highlight.of(step(ArrayAction.MarkSorted(setOf(5, 6)))).justSorted)
        assertEquals(Highlight(swapping = setOf(1), lifted = 1), Highlight.of(step(ArrayAction.Move(3, 1))))
        assertEquals(Highlight.None, Highlight.of(step(ArrayAction.Point(mapOf("i" to 0)))))
        assertEquals(Highlight(comparing = setOf(2), bucket = 7), Highlight.of(step(ArrayAction.Count(2, 7))))
        assertEquals(Highlight(swapping = setOf(0), lifted = 0, bucket = 3), Highlight.of(step(ArrayAction.Place(4, 0, 3))))
    }
}
