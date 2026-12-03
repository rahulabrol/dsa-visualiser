package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test
import kotlin.test.assertEquals

class ProgressSummaryTest {
    private val curriculum = Curriculum(
        listOf(
            StudyUnit(
                "u1", "unit_u1",
                listOf(
                    Topic("a", "topic_a", Tier.CORE, listOf(Lesson("a.theory", LessonKind.THEORY, 10), Lesson("a.p1", LessonKind.PROBLEM, 20))),
                    Topic("b", "topic_b", Tier.CORE, listOf(Lesson("b.theory", LessonKind.THEORY, 15), Lesson("b.p1", LessonKind.PROBLEM, 25, Tier.EXTRA))),
                ),
            ),
            StudyUnit("u2", "unit_u2", listOf(Topic("c", "topic_c", Tier.EXTRA, listOf(Lesson("c.theory", LessonKind.THEORY, 30, Tier.EXTRA))))),
        ),
    )

    @Test
    fun withoutAPlanEveryLessonCounts() {
        val summary = ProgressSummary.of(curriculum, setOf("a.theory", "a.p1", "b.theory"), mapOf("a.p1" to Rating.SOLVED), null)
        assertEquals(3 to 5, summary.tasksDone to summary.tasksTotal)
        assertEquals(45, summary.minutesStudied)
        assertEquals(1 to 3, summary.topicsDone to summary.topicsTotal)
        assertEquals(1 to 2, summary.problemsDone to summary.problemsTotal)
        assertEquals(mapOf(Rating.SOLVED to 1), summary.ratings)
        assertEquals(listOf(3 to 4, 0 to 1), summary.units.map { it.done to it.total })
    }

    @Test
    fun withAPlanOnlyItsTasksCountAndUnitsOutsideItAreHidden() {
        val plan = setOf("a.theory", "a.p1", "b.theory", UnitTestTask.idFor("u1"))
        val summary = ProgressSummary.of(curriculum, setOf("a.theory", "b.theory", "b.p1", "c.theory"), emptyMap(), plan)
        assertEquals(2 to 4, summary.tasksDone to summary.tasksTotal, "the unit test counts; work outside the plan doesn't")
        assertEquals(10 + 15 + 25 + 30, summary.minutesStudied, "time studied counts everything finished")
        assertEquals(1 to 2, summary.topicsDone to summary.topicsTotal, "topic b is complete within the plan")
        assertEquals(0 to 1, summary.problemsDone to summary.problemsTotal)
        assertEquals(listOf("u1"), summary.units.map { it.unitId })
    }

    @Test
    fun emptyProgress() {
        val summary = ProgressSummary.of(curriculum, emptySet(), emptyMap(), emptySet())
        assertEquals(0f, summary.fraction)
        assertEquals(emptyList(), summary.units)
    }
}
