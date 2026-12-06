package com.rahulabrol.dsa.visualiser.study

/** Something to do on a study day. [id] is what progress records as done. */
sealed interface Task {
    val id: String
    val minutes: Int
    val unitId: String
}

data class LessonTask(val lesson: Lesson, val topicId: String, override val unitId: String) : Task {
    override val id get() = lesson.id
    override val minutes get() = lesson.minutes
}

/** The timed mixed quiz that closes a unit. */
data class UnitTestTask(override val unitId: String, override val minutes: Int) : Task {
    override val id get() = idFor(unitId)

    companion object {
        fun idFor(unitId: String) = "unit_test:$unitId"
    }
}

enum class DayKind {
    /** New material. */
    STUDY,

    /** Spaced-repetition review; the problems come from the learner's history at runtime. */
    REVISION,

    /** Free slot to catch up on missed work, so one bad day doesn't break the plan. */
    CATCH_UP,
}

/** @property offset calendar days after the plan's start (0 = start day). */
data class PlanDay(val offset: Int, val kind: DayKind, val tasks: List<Task> = emptyList()) {
    val minutes: Int get() = tasks.sumOf { it.minutes }
}

/**
 * A generated plan. Only study days are listed; rest days are the offsets in between.
 *
 * @property dailyMinutes the pace actually used. Can be lower than [PlanOptions.dailyMinutes]
 *   when the content needs less, so the work is spread evenly instead of finishing early.
 * @property omitted lesson ids left out to fit the time (shown to the learner, never hidden).
 * @property fits `false` when even the content that is never trimmed does not fit; the plan
 *   then runs [overflowDays] past the chosen end, and the UI should offer more time per day or
 *   a longer plan.
 */
data class StudyPlan(
    val options: PlanOptions,
    val days: List<PlanDay>,
    val dailyMinutes: Int,
    val omitted: List<String>,
    val fits: Boolean,
    val overflowDays: Int,
) {
    val tasks: List<Task> get() = days.flatMap { it.tasks }
    val totalMinutes: Int get() = days.sumOf { it.minutes }

    /** The plan's last day: its end date, or later if the work overflows. */
    val lastOffset: Int get() = maxOf(options.totalDays - 1, days.lastOrNull()?.offset ?: 0)
}
