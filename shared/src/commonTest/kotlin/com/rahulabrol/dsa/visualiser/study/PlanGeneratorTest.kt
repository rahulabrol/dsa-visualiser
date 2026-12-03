package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PlanGeneratorTest {

    private val allTopics = RealisticCurriculum.units.flatMap { it.topics }

    /**
     * Rules every plan must satisfy, whatever the options. After a reschedule, days before
     * [from] are history (missed work stays listed there), so the rules apply from [from] on.
     */
    private fun assertValid(
        plan: StudyPlan,
        curriculum: Curriculum = RealisticCurriculum,
        done: Set<String> = emptySet(),
        from: Int = 0,
    ) {
        val options = plan.options
        val topics = curriculum.units.flatMap { it.topics }.associateBy { it.id }
        val tasks = plan.days.filter { it.offset >= from }.flatMap { it.tasks }
        val ids = tasks.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "no task is scheduled twice")
        assertTrue(ids.none { it in done }, "finished work is never scheduled")

        // Days are in order, are study days, and respect the daily budget.
        plan.days.zipWithNext().forEach { (a, b) -> assertTrue(a.offset < b.offset, "days in order") }
        plan.days.forEach { day ->
            assertTrue(options.studyDays.isStudyDay(options.startWeekday.plus(day.offset)), "day ${day.offset} is a study day")
            assertTrue(day.tasks.size <= 1 || day.minutes <= plan.dailyMinutes, "day ${day.offset} has ${day.minutes} > ${plan.dailyMinutes} min")
            if (day.kind != DayKind.STUDY) assertTrue(day.tasks.isEmpty())
        }
        assertTrue(plan.dailyMinutes <= options.dailyMinutes)

        // Tier limit, and core material is never dropped.
        val lessonTasks = tasks.filterIsInstance<LessonTask>()
        lessonTasks.forEach { assertTrue(it.lesson.tier <= options.maxTier, "${it.id} above ${options.maxTier}") }
        topics.values.filter { it.tier == Tier.CORE }.forEach { topic ->
            topic.lessons.filter { it.kind != LessonKind.PROBLEM && it.id !in done }.forEach {
                assertTrue(it.id in ids, "core lesson ${it.id} must be in the plan")
            }
        }

        // Order: prerequisites first, Learn → Watch → Practise → Solve, unit test closes its unit.
        val firstIndex = mutableMapOf<String, Int>()
        val lastIndex = mutableMapOf<String, Int>()
        lessonTasks.forEachIndexed { i, task ->
            firstIndex.getOrPut(task.topicId) { i }
            lastIndex[task.topicId] = i
        }
        firstIndex.keys.forEach { topic ->
            topics.getValue(topic).prerequisites.filter { it in lastIndex }.forEach { prerequisite ->
                assertTrue(lastIndex.getValue(prerequisite) < firstIndex.getValue(topic), "$prerequisite before $topic")
            }
        }
        lessonTasks.groupBy { it.topicId }.values.forEach { inTopic ->
            val kinds = inTopic.map { it.lesson.kind.ordinal }
            assertEquals(kinds.sorted(), kinds, "lesson order in ${inTopic.first().topicId}")
        }
        tasks.forEachIndexed { i, task ->
            if (task is UnitTestTask) {
                assertTrue(tasks.drop(i + 1).none { it is LessonTask && it.unitId == task.unitId }, "unit test closes ${task.unitId}")
            }
        }
        assertEquals(plan.fits, plan.overflowDays == 0)
    }

    @Test
    fun everyPresetFitsWithRealisticContent() {
        for (duration in Duration.entries) {
            for (studyDays in StudyDays.entries) {
                val plan = PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(duration, studyDays))
                assertValid(plan)
                // One month of weekdays (~22 days) cannot hold the core at 2 h/day: reported, not hidden.
                val expected = !(duration == Duration.ONE_MONTH && studyDays == StudyDays.WEEKDAYS)
                assertEquals(expected, plan.fits, "$duration $studyDays (pace ${plan.dailyMinutes}, overflow ${plan.overflowDays})")
            }
        }
    }

    @Test
    fun longerPlansCoverMore() {
        val plans = Duration.entries.map { PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(it)) }
        val sizes = plans.map { it.tasks.size }
        assertEquals(sizes.sorted(), sizes, "each longer plan includes at least as much: $sizes")
        // A year covers every topic, including the extras.
        val yearTopics = plans.last().tasks.filterIsInstance<LessonTask>().map { it.topicId }.toSet()
        assertEquals(allTopics.map { it.id }.toSet(), yearTopics)
    }

    @Test
    fun everyIncludedTopicKeepsAtLeastOneProblem() {
        for (duration in Duration.entries) {
            val plan = PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(duration))
            plan.tasks.filterIsInstance<LessonTask>().groupBy { it.topicId }.forEach { (topic, tasks) ->
                assertTrue(tasks.any { it.lesson.kind == LessonKind.PROBLEM }, "$duration: $topic has no problem")
            }
        }
    }

    @Test
    fun weekdaysOnlyNeverUsesWeekendsFromAnyStartDay() {
        for (start in Weekday.entries) {
            val options = PlanOptions.of(Duration.THREE_MONTHS, StudyDays.WEEKDAYS, start)
            val plan = PlanGenerator.generate(RealisticCurriculum, options)
            assertValid(plan)
            plan.days.forEach { day ->
                val weekday = start.plus(day.offset)
                assertTrue(weekday != Weekday.SATURDAY && weekday != Weekday.SUNDAY, "$start: offset ${day.offset} is $weekday")
            }
        }
    }

    @Test
    fun sameInputSamePlan() {
        val options = PlanOptions.of(Duration.SIX_MONTHS, StudyDays.WEEKDAYS, Weekday.THURSDAY)
        assertEquals(PlanGenerator.generate(RealisticCurriculum, options), PlanGenerator.generate(RealisticCurriculum, options))
    }

    @Test
    fun revisionAndCatchUpSlotsRecur() {
        val plan = PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(Duration.SIX_MONTHS))
        val lastStudy = plan.days.indexOfLast { it.kind == DayKind.STUDY }
        plan.days.take(lastStudy).forEachIndexed { index, day ->
            val expected = when {
                (index + 1) % PlanGenerator.REVISION_EVERY == 0 -> DayKind.REVISION
                (index + 1) % PlanGenerator.CATCH_UP_EVERY == 0 -> DayKind.CATCH_UP
                else -> DayKind.STUDY
            }
            assertEquals(expected, day.kind, "study day #$index")
        }
    }

    @Test
    fun workIsSpreadToTheEndWithFinalRevision() {
        // Core content (~63 h) over six months at up to 2 h/day: more time than it needs, so the
        // pace drops instead of finishing early.
        val options = PlanOptions(totalDays = 182, dailyMinutes = 120, maxTier = Tier.CORE)
        val plan = PlanGenerator.generate(RealisticCurriculum, options)
        assertValid(plan)
        assertTrue(plan.dailyMinutes < 120, "pace ${plan.dailyMinutes}")
        val lastStudy = plan.days.last { it.kind == DayKind.STUDY }.offset
        assertTrue(lastStudy >= 182 * 85 / 100, "content should run close to the end, ended on day $lastStudy")
        assertEquals(DayKind.REVISION, plan.days.last().kind, "the plan ends with revision")
        assertEquals(181, plan.days.last().offset, "the plan uses its whole span")
    }

    @Test
    fun aLessonIsNeverSplitEvenWhenTimeIsPlentiful() {
        // Fewer lessons than days: one lesson per day at the minimum pace, never half a lesson.
        val plan = PlanGenerator.generate(SmallCurriculum, PlanOptions(totalDays = 60, dailyMinutes = 120, maxTier = Tier.CORE))
        assertValid(plan, SmallCurriculum)
        assertEquals(PlanGenerator.MIN_DAILY_MINUTES, plan.dailyMinutes)
        assertTrue(plan.days.filter { it.kind == DayKind.STUDY }.all { it.tasks.isNotEmpty() })
    }

    @Test
    fun tightTimeTrimsProblemsBeforeTopics() {
        // About 640 minutes of standard content, but only ~8 study days at 1 h/day.
        val options = PlanOptions(totalDays = 10, dailyMinutes = 60, maxTier = Tier.STANDARD)
        val plan = PlanGenerator.generate(SmallCurriculum, options)
        assertValid(plan, SmallCurriculum)
        assertTrue(plan.fits)
        assertTrue(plan.omitted.isNotEmpty())
        val problemIds = SmallCurriculum.units.flatMap { it.topics }.flatMap { it.lessons }
            .filter { it.kind == LessonKind.PROBLEM }.map { it.id }.toSet()
        val firstTopicDrop = plan.omitted.indexOfFirst { it !in problemIds }
        if (firstTopicDrop >= 0) {
            val keptProblems = plan.tasks.filterIsInstance<LessonTask>().count { it.lesson.kind == LessonKind.PROBLEM }
            val keptTopics = plan.tasks.filterIsInstance<LessonTask>().map { it.topicId }.toSet().size
            assertEquals(keptTopics, keptProblems, "topics are dropped only once every topic is down to one problem")
        }
    }

    @Test
    fun coreThatCannotFitOverflowsHonestly() {
        val options = PlanOptions(totalDays = 3, dailyMinutes = 30, maxTier = Tier.CORE)
        val plan = PlanGenerator.generate(SmallCurriculum, options)
        assertValid(plan, SmallCurriculum)
        assertFalse(plan.fits)
        assertTrue(plan.overflowDays > 0)
        assertTrue(plan.days.last().offset >= options.totalDays)
    }

    @Test
    fun emptyCurriculumIsAllRevision() {
        val done = SmallCurriculum.units.flatMap { u -> u.topics.flatMap { t -> t.lessons.map { it.id } } + UnitTestTask.idFor(u.id) }.toSet()
        val plan = PlanGenerator.generate(SmallCurriculum, PlanOptions(14, 60, Tier.EXTRA), done)
        assertTrue(plan.tasks.isEmpty())
        assertTrue(plan.days.all { it.kind == DayKind.REVISION })
        assertTrue(plan.fits)
    }

    @Test
    fun unitTestStaysWhenOnlyLessonsAreDone() {
        val unitLessons = SmallCurriculum.units.first().topics.filter { it.tier == Tier.CORE }.flatMap { t -> t.lessons.filter { it.tier == Tier.CORE }.map { it.id } }.toSet()
        val plan = PlanGenerator.generate(SmallCurriculum, PlanOptions(30, 60, Tier.CORE), unitLessons)
        assertValid(plan, SmallCurriculum, unitLessons)
        assertEquals(UnitTestTask.idFor("u1"), plan.tasks.first().id)
    }

    @Test
    fun rescheduleKeepsHistoryAndNeverRepeatsWork() {
        val plan = PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(Duration.SIX_MONTHS))
        val today = 50
        val done = plan.days.filter { it.offset < today }.flatMap { d -> d.tasks.map { it.id } }.toSet()
        val next = PlanGenerator.reschedule(RealisticCurriculum, plan, done, today)
        assertValid(next, done = done, from = today)
        assertEquals(plan.days.filter { it.offset < today }, next.days.filter { it.offset < today })
        val future = next.days.filter { it.offset >= today }.flatMap { d -> d.tasks.map { it.id } }
        assertTrue(future.none { it in done })
        assertEquals(plan.tasks.map { it.id }.toSet() - done, future.toSet(), "remaining work is all still there")
        assertTrue(next.fits)
        assertEquals(plan.options, next.options)
    }

    @Test
    fun fallingBehindEitherOverflowsOrTrims() {
        val plan = PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(Duration.THREE_MONTHS))
        val today = 60 // two months in and nothing done
        val strict = PlanGenerator.reschedule(RealisticCurriculum, plan, emptySet(), today, allowTrim = false)
        assertFalse(strict.fits)
        assertTrue(strict.overflowDays > 0)
        val ahead = strict.days.filter { it.offset >= today }.flatMap { d -> d.tasks.map { it.id } }.toSet()
        assertEquals(plan.tasks.map { it.id }.toSet(), ahead, "nothing silently dropped")

        assertValid(strict, from = today)

        val trimmed = PlanGenerator.reschedule(RealisticCurriculum, plan, emptySet(), today, allowTrim = true)
        assertTrue(trimmed.omitted.size > plan.omitted.size)
        assertValid(trimmed, from = today)
    }

    @Test
    fun omittedWorkStaysOmittedAfterReschedule() {
        val plan = PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(Duration.ONE_MONTH))
        val next = PlanGenerator.reschedule(RealisticCurriculum, plan, emptySet(), today = 5)
        assertTrue(next.tasks.none { it.id in plan.omitted })
        assertTrue(next.omitted.containsAll(plan.omitted))
    }
}
