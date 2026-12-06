package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class StudyCalendarTest {

    private fun task(id: String) = UnitTestTask(id, 30)

    /** Work on offsets 0, 1, 2, 4 and 5; offset 3 is a rest day. Ten days long. */
    private val plan = StudyPlan(
        options = PlanOptions(totalDays = 10, dailyMinutes = 60, maxTier = Tier.CORE),
        days = listOf(0, 1, 2, 4, 5).map { PlanDay(it, DayKind.STUDY, listOf(task("t$it"))) } +
            PlanDay(6, DayKind.CATCH_UP),
        dailyMinutes = 60,
        omitted = emptyList(),
        fits = true,
        overflowDays = 0,
    )

    private val start = 20_000L

    private fun calendar(todayOffset: Int, studiedOffsets: List<Int>) = StudyCalendar.of(
        plan, start, start + todayOffset, studiedOffsets.associate { "task$it" to start + it },
    )

    @Test
    fun statusOfEachKindOfDay() {
        val c = calendar(todayOffset = 4, studiedOffsets = listOf(0, 2, 3))
        assertEquals(DayStatus.FREE, c.status(start - 1))
        assertEquals(DayStatus.STUDIED, c.status(start))
        assertEquals(DayStatus.MISSED, c.status(start + 1))
        assertEquals(DayStatus.STUDIED, c.status(start + 3), "studying on a rest day still counts")
        assertEquals(DayStatus.TODAY, c.status(start + 4))
        assertEquals(DayStatus.PLANNED, c.status(start + 5))
        assertEquals(DayStatus.FREE, c.status(start + 6), "catch-up days have no set work")
        assertEquals(DayStatus.FREE, c.status(start + 7))
    }

    @Test
    fun countsAndEnd() {
        val c = calendar(todayOffset = 4, studiedOffsets = listOf(0, 2, 3))
        assertEquals(3, c.daysStudied)
        assertEquals(1, c.daysMissed)
        assertEquals(start + 9, c.end)
        assertEquals(start..start + 9, c.range)
    }

    @Test
    fun streakSkipsRestDaysAndWaitsForToday() {
        // Studied 0, 1, 2 and 4; offset 3 is a rest day; today (5) not studied yet.
        assertEquals(4, calendar(todayOffset = 5, studiedOffsets = listOf(0, 1, 2, 4)).streak)
        assertEquals(5, calendar(todayOffset = 5, studiedOffsets = listOf(0, 1, 2, 4, 5)).streak)
    }

    @Test
    fun aMissedDayEndsTheStreak() {
        // Today (4) pending, 3 is a rest day, 2 studied, 1 missed.
        assertEquals(1, calendar(todayOffset = 4, studiedOffsets = listOf(0, 2)).streak)
        assertEquals(0, calendar(todayOffset = 3, studiedOffsets = listOf(0, 1)).streak)
    }

    @Test
    fun withoutAPlanEveryGapEndsTheStreak() {
        val today = 100L
        val c = StudyCalendar.of(null, null, today, mapOf("a" to 97L, "b" to 98L, "c" to 99L))
        assertEquals(3, c.streak)
        assertEquals(DayStatus.FREE, c.status(96L))
        assertNull(c.start)
        assertNull(c.end)
        assertEquals(0, c.daysMissed)
        assertEquals(97L..100L, c.range)
        assertEquals(0, StudyCalendar.of(null, null, today, mapOf("a" to 97L)).streak)
    }

    @Test
    fun severalTasksOnOneDayCountOnce() {
        val c = StudyCalendar.of(plan, start, start + 1, mapOf("a" to start, "b" to start))
        assertEquals(1, c.daysStudied)
    }
}
