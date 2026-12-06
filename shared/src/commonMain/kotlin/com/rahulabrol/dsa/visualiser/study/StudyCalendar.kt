package com.rahulabrol.dsa.visualiser.study

/** How one calendar day looks on the Progress calendar. */
enum class DayStatus {
    /** You finished at least one task that day (shown with a tick). */
    STUDIED,

    /** A past day your plan had work for, and you finished nothing (shown with a cross). */
    MISSED,

    /** Today, with planned work not done yet. Not a miss until the day is over. */
    TODAY,

    /** A future day your plan has work for. */
    PLANNED,

    /** Anything else: rest days, catch-up days, days before the plan or after it. */
    FREE,
}

/**
 * The study calendar: which days you studied, which planned days you missed, and your streak.
 * Works in epoch days (days since 1970-01-01), so `shared` needs no date library.
 *
 * @property studied days on which you finished at least one task.
 * @property planned days on which the plan has tasks.
 * @property end the plan's last day, or `null` without a plan.
 */
data class StudyCalendar(
    val today: Long,
    val start: Long?,
    val end: Long?,
    val studied: Set<Long>,
    val planned: Set<Long>,
) {
    fun status(day: Long): DayStatus = when {
        day in studied -> DayStatus.STUDIED
        day > today -> if (day in planned) DayStatus.PLANNED else DayStatus.FREE
        day in planned -> if (day == today) DayStatus.TODAY else DayStatus.MISSED
        else -> DayStatus.FREE
    }

    /** Days with at least one finished task, up to today. */
    val daysStudied: Int get() = studied.count { it <= today }

    /** Planned days before today with nothing finished. */
    val daysMissed: Int get() = planned.count { it < today && it !in studied }

    /**
     * Studied days in a row, counting back from today. Days without planned work don't break it
     * (a weekday plan keeps its streak over the weekend), and today doesn't break it until the
     * day is over.
     */
    val streak: Int
        get() {
            var count = 0
            var day = today
            val earliest = minOf(studied.minOrNull() ?: today, start ?: today)
            while (day >= earliest) {
                when (status(day)) {
                    DayStatus.STUDIED -> count++
                    DayStatus.MISSED -> return count
                    // Without a plan every day is a chance to study, so a gap ends the streak.
                    else -> if (start == null && day != today) return count
                }
                day--
            }
            return count
        }

    /** The first and last day the calendar should let you page to. */
    val range: LongRange
        get() {
            val first = listOfNotNull(start, studied.minOrNull(), today).min()
            val last = listOfNotNull(end, today).max()
            return first..last
        }

    companion object {
        /**
         * @param doneOn the day each finished task was finished, by task id.
         */
        fun of(plan: StudyPlan?, start: Long?, today: Long, doneOn: Map<String, Long>): StudyCalendar {
            val days = if (plan != null && start != null) plan.days else emptyList()
            return StudyCalendar(
                today = today,
                start = start?.takeIf { plan != null },
                end = if (plan != null && start != null) start + plan.lastOffset else null,
                studied = doneOn.values.toSet(),
                planned = days.filter { it.tasks.isNotEmpty() }.map { start!! + it.offset }.toSet(),
            )
        }
    }
}
