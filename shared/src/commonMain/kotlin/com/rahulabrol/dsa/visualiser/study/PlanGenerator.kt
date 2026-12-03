package com.rahulabrol.dsa.visualiser.study

import kotlin.math.max

/**
 * Turns the curriculum and a learner's choices into a day-by-day [StudyPlan].
 *
 * Pure and deterministic: same input, same plan. Steps:
 * 1. **Select** lessons up to the plan's tier, skipping work already done, in curriculum order
 *    (which respects prerequisites), each topic in Learn → Watch → Practise → Solve order, and a
 *    unit test after each unit.
 * 2. **Lay out the calendar**: every 7th study day is revision, every 10th a catch-up day, and
 *    the last ~5% of study days are kept for final revision.
 * 3. **Trim** if it doesn't fit: lowest-priority problems first (every topic keeps its best
 *    problem), then whole extra, advanced and standard topics. Core content is never dropped.
 * 4. **Pace**: find the smallest daily cap that still fits, then pack days in order without
 *    splitting a lesson, aiming each day at (minutes left ÷ study days left) so the work spreads
 *    evenly to the end instead of finishing early.
 */
object PlanGenerator {
    const val UNIT_TEST_MINUTES = 30
    const val REVISION_EVERY = 7
    const val CATCH_UP_EVERY = 10
    const val MIN_DAILY_MINUTES = 15

    fun generate(curriculum: Curriculum, options: PlanOptions, done: Set<String> = emptySet()): StudyPlan {
        val problems = curriculum.problems()
        require(problems.isEmpty()) { "Invalid curriculum: $problems" }
        return plan(options, select(curriculum, options.maxTier, done, omitted = emptySet()), allowTrim = true)
    }

    /**
     * Re-plans from [today] after missed days or progress: days before [today] stay as they
     * were, finished work is never scheduled again, and the end date stays. Work that was
     * omitted stays omitted.
     *
     * @param allowTrim `false` keeps everything and reports overflow, so the UI can ask the
     *   learner whether to drop problems or move the end date.
     */
    fun reschedule(
        curriculum: Curriculum,
        plan: StudyPlan,
        done: Set<String>,
        today: Int,
        allowTrim: Boolean = false,
    ): StudyPlan {
        require(today >= 0) { "today must not be negative" }
        val options = plan.options
        val remaining = options.copy(
            totalDays = max(1, options.totalDays - today),
            startWeekday = options.startWeekday.plus(today),
        )
        val future = plan(remaining, select(curriculum, options.maxTier, done, plan.omitted.toSet()), allowTrim)
        return future.copy(
            options = options,
            days = plan.days.filter { it.offset < today } + future.days.map { it.copy(offset = it.offset + today) },
            omitted = plan.omitted + future.omitted,
        )
    }

    // --- Selection -----------------------------------------------------------------------------

    private class Selection(val tasks: List<Task>, val topicTier: Map<String, Tier>)

    /**
     * @param done finished work: skipped, but its unit still gets a unit test.
     * @param omitted work trimmed from the plan: skipped, and a unit with nothing left has no test.
     */
    private fun select(curriculum: Curriculum, maxTier: Tier, done: Set<String>, omitted: Set<String>): Selection {
        val tasks = mutableListOf<Task>()
        val topicTier = mutableMapOf<String, Tier>()
        for (unit in curriculum.units) {
            var unitHasLessons = false
            for (topic in unit.topics) {
                if (topic.tier > maxTier) continue
                topicTier[topic.id] = topic.tier
                val lessons = topic.lessons.filter { it.tier <= maxTier && it.id !in omitted }
                if (lessons.isNotEmpty()) unitHasLessons = true
                lessons
                    .filter { it.id !in done }
                    .sortedBy { it.kind.ordinal } // stable: authored order within each kind
                    .forEach { tasks += LessonTask(it, topic.id, unit.id) }
            }
            if (unitHasLessons && UnitTestTask.idFor(unit.id) !in done) {
                tasks += UnitTestTask(unit.id, UNIT_TEST_MINUTES)
            }
        }
        return Selection(tasks, topicTier)
    }

    // --- Planning ------------------------------------------------------------------------------

    private fun plan(options: PlanOptions, selection: Selection, allowTrim: Boolean): StudyPlan {
        val calendar = Calendar(options)
        var tasks = selection.tasks
        val omitted = mutableListOf<String>()

        if (allowTrim && !calendar.fits(tasks, options.dailyMinutes)) {
            for (step in trimSteps(tasks, selection.topicTier)) {
                tasks = remove(tasks, step)
                omitted += step
                if (calendar.fits(tasks, options.dailyMinutes)) break
            }
        }

        val pace = if (calendar.fits(tasks, options.dailyMinutes)) {
            smallestFittingPace(calendar, tasks, options.dailyMinutes)
        } else {
            options.dailyMinutes
        }
        // Spread evenly to the end; greedy layout only if balancing would not fit.
        val balanced = calendar.pack(tasks, pace, balanced = true)
        val packed = if (calendar.fitsWindow(balanced)) balanced else calendar.pack(tasks, pace)
        return StudyPlan(
            options = options,
            days = packed.days,
            dailyMinutes = pace,
            omitted = omitted,
            fits = packed.overflowDays == 0,
            overflowDays = packed.overflowDays,
        )
    }

    /** Fitting is monotone in the daily budget (more time never needs more days): binary search. */
    private fun smallestFittingPace(calendar: Calendar, tasks: List<Task>, max: Int): Int {
        var low = minOf(MIN_DAILY_MINUTES, max)
        var high = max
        while (low < high) {
            val mid = (low + high) / 2
            if (calendar.fits(tasks, mid)) high = mid else low = mid + 1
        }
        return high
    }

    /**
     * Trimming order. Each step is a set of lesson ids removed together. Problems go first
     * (lowest priority, then highest tier, then latest in the course), but each topic keeps its
     * best problem. Then whole topics: extra, advanced, standard; latest first. Never core.
     */
    private fun trimSteps(tasks: List<Task>, topicTier: Map<String, Tier>): List<List<String>> {
        val lessons = tasks.filterIsInstance<LessonTask>()
        val position = lessons.withIndex().associate { (i, task) -> task.id to i }
        val keptProblem = lessons
            .filter { it.lesson.kind == LessonKind.PROBLEM }
            .groupBy { it.topicId }
            .mapValues { (_, problems) -> problems.maxBy { it.lesson.priority }.id } // first of ties
            .values.toSet()
        val problemSteps = lessons
            .filter { it.lesson.kind == LessonKind.PROBLEM && it.id !in keptProblem }
            .sortedWith(
                compareBy<LessonTask> { it.lesson.priority }
                    .thenByDescending { it.lesson.tier }
                    .thenByDescending { position.getValue(it.id) },
            )
            .map { listOf(it.id) }
        val byTopic = lessons.groupBy { it.topicId }
        val topicSteps = listOf(Tier.EXTRA, Tier.ADVANCED, Tier.STANDARD).flatMap { tier ->
            byTopic.keys
                .filter { topicTier[it] == tier }
                .reversed()
                .map { topic -> byTopic.getValue(topic).map { it.id } }
        }
        return problemSteps + topicSteps
    }

    /** Removes lessons; a unit test goes too once its unit has no lessons left. */
    private fun remove(tasks: List<Task>, ids: List<String>): List<Task> {
        val gone = ids.toSet()
        val unitsBefore = tasks.filterIsInstance<LessonTask>().map { it.unitId }.toSet()
        val kept = tasks.filter { it.id !in gone }
        val unitsAfter = kept.filterIsInstance<LessonTask>().map { it.unitId }.toSet()
        return kept.filter { it !is UnitTestTask || it.unitId in unitsAfter || it.unitId !in unitsBefore }
    }

    // --- Calendar ------------------------------------------------------------------------------

    private class Packed(val days: List<PlanDay>, val overflowDays: Int, val contentStudyDays: Int)

    private class Calendar(val options: PlanOptions) {
        /** Offsets of study days within the plan. */
        val studyOffsets: List<Int> =
            (0 until options.totalDays).filter { options.studyDays.isStudyDay(options.startWeekday.plus(it)) }

        /** Study days at the end kept free for final revision (none for very short plans). */
        private val finalRevision = if (studyOffsets.size >= 10) max(1, studyOffsets.size / 20) else 0

        /** Study days available for new material and the regular revision/catch-up slots. */
        private val window = max(1, studyOffsets.size - finalRevision)

        fun fits(tasks: List<Task>, budget: Int): Boolean = fitsWindow(pack(tasks, budget))

        fun fitsWindow(packed: Packed): Boolean = packed.contentStudyDays <= window

        /** Study slots (not revision/catch-up) from study-day [index] up to the window's end. */
        private fun studySlotsLeft(index: Int): Int = (index until window).count { slotKind(it) == DayKind.STUDY }

        /** Fixed slots by study-day index; everything else is a study day. */
        private fun slotKind(index: Int) = when {
            (index + 1) % REVISION_EVERY == 0 -> DayKind.REVISION
            (index + 1) % CATCH_UP_EVERY == 0 -> DayKind.CATCH_UP
            else -> DayKind.STUDY
        }

        /**
         * Packs tasks in order, never splitting a lesson, and runs past the end if it must.
         * Greedy fills each day up to [budget]. [balanced] also aims each day at the minutes left
         * divided by the study days left, taking the next task only if that lands closer to
         * the aim.
         */
        fun pack(tasks: List<Task>, budget: Int, balanced: Boolean = false): Packed {
            var minutesLeft = tasks.sumOf { it.minutes }
            val days = mutableListOf<PlanDay>()
            var next = 0
            var index = 0
            var contentStudyDays = 0
            var lastContentOffset = -1
            while (true) {
                val offset = offsetOf(index)
                val contentLeft = next < tasks.size
                if (!contentLeft && offset >= options.totalDays) break
                val kind = if (contentLeft) slotKind(index) else DayKind.REVISION
                if (kind == DayKind.STUDY) {
                    val today = mutableListOf<Task>()
                    var used = 0
                    val aim = if (balanced) {
                        val slots = studySlotsLeft(index)
                        if (slots > 0) (minutesLeft + slots - 1) / slots else budget
                    } else {
                        budget
                    }
                    while (next < tasks.size) {
                        val m = tasks[next].minutes
                        val take = used == 0 || (used + m <= budget && (!balanced || used + m - aim <= aim - used))
                        if (!take) break
                        used += m
                        today += tasks[next++]
                    }
                    minutesLeft -= used
                    days += PlanDay(offset, DayKind.STUDY, today)
                    lastContentOffset = offset
                } else {
                    days += PlanDay(offset, kind)
                }
                if (contentLeft) contentStudyDays = index + 1
                index++
            }
            val overflow = if (lastContentOffset >= options.totalDays) lastContentOffset - options.totalDays + 1 else 0
            return Packed(days, overflow, contentStudyDays)
        }

        /** Study-day offsets continue past the plan's end with the same weekly pattern. */
        private fun offsetOf(index: Int): Int {
            if (index < studyOffsets.size) return studyOffsets[index]
            var offset = (studyOffsets.lastOrNull() ?: -1) + 1
            var extra = index - studyOffsets.size
            while (true) {
                if (options.studyDays.isStudyDay(options.startWeekday.plus(offset))) {
                    if (extra == 0) return offset
                    extra--
                }
                offset++
            }
        }
    }
}
