package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class TopicProgressTest {
    private val topic = DsaCurriculum.curriculum.topic("two_pointers")!!
    private val problems = topic.lessons.filter { it.kind == LessonKind.PROBLEM }.map { it.id }

    @Test
    fun everyLessonAppearsInExactlyOneStep() {
        val progress = TopicProgress.of(topic, emptySet(), planned = null)
        val shown = TopicStep.entries.flatMap { step -> progress.items(step).map { it.lesson } }
        assertEquals(topic.lessons.sortedBy { it.id }, shown.sortedBy { it.id })
        assertEquals(LessonKind.THEORY, progress.items(TopicStep.LEARN).single().lesson.kind)
    }

    @Test
    fun opensOnTheFirstStepWithWorkLeft() {
        assertEquals(TopicStep.LEARN, TopicProgress.of(topic, emptySet(), null).firstOpenStep)
        val learned = setOf("two_pointers.theory", "two_pointers.visual")
        assertEquals(TopicStep.PRACTISE, TopicProgress.of(topic, learned, null).firstOpenStep)
        val all = topic.lessons.map { it.id }.toSet()
        assertEquals(TopicStep.SOLVE, TopicProgress.of(topic, all, null).firstOpenStep)
    }

    @Test
    fun problemsLeftOutOfThePlanAreExtraAndDontBlockCompletion() {
        val planned = setOf("two_pointers.theory", "two_pointers.visual", "two_pointers.practice") + problems.take(2)
        val progress = TopicProgress.of(topic, done = problems.take(2).toSet(), planned = planned)
        val solve = progress.items(TopicStep.SOLVE)
        assertEquals(listOf(true, true), solve.take(2).map { it.inPlan })
        assertTrue(solve.drop(2).all { it.inPlan == false })
        assertTrue(progress.isComplete(TopicStep.SOLVE), "planned problems done = step complete")
        assertFalse(progress.isComplete(TopicStep.LEARN))
    }

    @Test
    fun doneWorkCountsEvenIfAReplanDroppedIt() {
        val extra = problems.last()
        val progress = TopicProgress.of(topic, done = setOf(extra), planned = emptySet())
        assertEquals(true, progress.items(TopicStep.SOLVE).last().inPlan)
    }

    @Test
    fun withoutAPlanNothingIsMarkedExtra() {
        val progress = TopicProgress.of(topic, emptySet(), planned = null)
        assertTrue(progress.items(TopicStep.SOLVE).all { it.inPlan == null })
        assertNull(progress.items(TopicStep.SOLVE).first().inPlan)
    }

    @Test
    fun stepOfEachLessonKind() {
        LessonKind.entries.forEach { assertEquals(it, TopicStep.of(it).kind) }
    }
}
