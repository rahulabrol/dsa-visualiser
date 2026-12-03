package com.rahulabrol.dsa.visualiser.study

enum class Weekday {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY;

    fun plus(days: Int): Weekday = entries[(ordinal + days).mod(entries.size)]
}

enum class StudyDays {
    EVERY_DAY,
    WEEKDAYS;

    fun isStudyDay(day: Weekday): Boolean =
        this == EVERY_DAY || (day != Weekday.SATURDAY && day != Weekday.SUNDAY)
}

/** The plans offered on the setup screen. Pace is the most a learner is asked to study per day. */
enum class Duration(val days: Int, val dailyMinutes: Int, val maxTier: Tier) {
    ONE_MONTH(days = 30, dailyMinutes = 120, maxTier = Tier.CORE),
    THREE_MONTHS(days = 91, dailyMinutes = 90, maxTier = Tier.STANDARD),
    SIX_MONTHS(days = 182, dailyMinutes = 60, maxTier = Tier.ADVANCED),
    ONE_YEAR(days = 365, dailyMinutes = 45, maxTier = Tier.EXTRA),
}

/**
 * Everything a plan depends on. Dates are not used here: days are offsets from the start, and
 * [startWeekday] is enough to know which offsets are study days. The UI maps offsets to dates.
 *
 * @property totalDays calendar days the plan spans, including rest days.
 * @property dailyMinutes the most work to schedule on one study day.
 */
data class PlanOptions(
    val totalDays: Int,
    val dailyMinutes: Int,
    val maxTier: Tier,
    val studyDays: StudyDays = StudyDays.EVERY_DAY,
    val startWeekday: Weekday = Weekday.MONDAY,
) {
    init {
        require(totalDays > 0) { "totalDays must be positive" }
        require(dailyMinutes > 0) { "dailyMinutes must be positive" }
    }

    companion object {
        fun of(duration: Duration, studyDays: StudyDays = StudyDays.EVERY_DAY, startWeekday: Weekday = Weekday.MONDAY) =
            PlanOptions(duration.days, duration.dailyMinutes, duration.maxTier, studyDays, startWeekday)
    }
}
