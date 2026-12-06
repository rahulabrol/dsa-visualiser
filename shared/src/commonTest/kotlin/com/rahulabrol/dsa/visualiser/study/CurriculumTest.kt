package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class CurriculumTest {

    @Test
    fun fixturesAreValid() {
        assertEquals(emptyList(), RealisticCurriculum.problems())
        assertEquals(emptyList(), SmallCurriculum.problems())
    }

    @Test
    fun detectsContentMistakes() {
        val bad = Curriculum(
            listOf(
                unit("u", topic("a", Tier.CORE, "later"), topic("later", Tier.CORE), topic("x", Tier.CORE, "missing")),
                StudyUnit("empty", "unit_empty", emptyList()),
                unit("dup", topic("a", Tier.CORE)),
                unit(
                    "lessons",
                    Topic("t", "t", Tier.STANDARD, listOf(Lesson("t.l", LessonKind.THEORY, 0, Tier.CORE))),
                    Topic("none", "none", Tier.CORE, emptyList()),
                ),
            ),
        ).problems().joinToString("\n")
        listOf(
            "needs 'later', which comes later",
            "needs unknown topic 'missing'",
            "unit 'empty' has no topics",
            "duplicate id 'a'",
            "has 0 minutes",
            "is CORE inside STANDARD topic",
            "topic 'none' has no lessons",
        ).forEach { assertTrue(it in bad, "expected '$it' in:\n$bad") }
    }

    @Test
    fun weekdayArithmeticWraps() {
        assertEquals(Weekday.MONDAY, Weekday.SUNDAY.plus(1))
        assertEquals(Weekday.SATURDAY, Weekday.MONDAY.plus(-2))
        assertEquals(Weekday.WEDNESDAY, Weekday.WEDNESDAY.plus(700))
    }

    @Test
    fun findsTopicsAndTheirUnits() {
        val curriculum = DsaCurriculum.curriculum
        assertEquals("topic_two_pointers", curriculum.topic("two_pointers")?.titleKey)
        assertEquals("arrays", curriculum.unitOf("two_pointers")?.id)
        assertEquals("bubble_sort", curriculum.topic("bubble")?.visualiser)
        assertNull(curriculum.topic("nope"))
        assertNull(curriculum.unitOf("nope"))
        val task = curriculum.lessonTask("two_pointers.p1")!!
        assertEquals("two_pointers" to "arrays", task.topicId to task.unitId)
        assertEquals(LessonKind.PROBLEM, task.lesson.kind)
        assertNull(curriculum.lessonTask("nope"))
    }

    @Test
    fun currentUnitWithoutAPlanIsTheFirstUnfinished() {
        val curriculum = DsaCurriculum.curriculum
        val first = curriculum.units[0]
        assertEquals(first.id, curriculum.currentUnitId(emptySet(), plan = null))
        val firstDone = first.topics.flatMap { topic -> topic.lessons.map { it.id } }.toSet()
        assertEquals(curriculum.units[1].id, curriculum.currentUnitId(firstDone, plan = null))
        val all = curriculum.units.flatMap { unit -> unit.topics.flatMap { topic -> topic.lessons.map { it.id } } }.toSet()
        assertNull(curriculum.currentUnitId(all, plan = null))
    }

    @Test
    fun currentUnitWithAPlanFollowsThePlan() {
        val curriculum = DsaCurriculum.curriculum
        // A short plan leaves out non-core topics of unit 1; finishing its tasks moves on anyway.
        val plan = PlanGenerator.generate(curriculum, PlanOptions(totalDays = 30, dailyMinutes = 120, maxTier = Tier.CORE))
        val first = plan.tasks.first().unitId
        assertEquals(first, curriculum.currentUnitId(emptySet(), plan))
        val firstUnitTasks = plan.tasks.filter { it.unitId == first }.map { it.id }.toSet()
        val next = plan.tasks.first { it.id !in firstUnitTasks }.unitId
        assertEquals(next, curriculum.currentUnitId(firstUnitTasks, plan))
        assertNull(curriculum.currentUnitId(plan.tasks.map { it.id }.toSet(), plan))
    }
}
