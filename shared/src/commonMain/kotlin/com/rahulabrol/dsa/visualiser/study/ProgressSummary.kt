package com.rahulabrol.dsa.visualiser.study

/** One unit's share of the work in scope. */
data class UnitProgress(val unitId: String, val titleKey: String, val done: Int, val total: Int) {
    val fraction: Float get() = if (total == 0) 0f else done.toFloat() / total
}

/**
 * What the Progress screen shows, derived from saved progress only (nothing extra is tracked).
 *
 * "In scope" means the tasks of the current plan, or every lesson when there is no plan, so the
 * numbers always match what the learner was asked to do.
 *
 * @property minutesStudied the planned minutes of every finished lesson, an honest estimate
 *   since the app doesn't time the learner.
 */
data class ProgressSummary(
    val tasksDone: Int,
    val tasksTotal: Int,
    val minutesStudied: Int,
    val topicsDone: Int,
    val topicsTotal: Int,
    val problemsDone: Int,
    val problemsTotal: Int,
    val ratings: Map<Rating, Int>,
    val units: List<UnitProgress>,
) {
    val fraction: Float get() = if (tasksTotal == 0) 0f else tasksDone.toFloat() / tasksTotal

    companion object {
        fun of(curriculum: Curriculum, done: Set<String>, ratings: Map<String, Rating>, planTaskIds: Set<String>?): ProgressSummary {
            fun inScope(id: String) = planTaskIds == null || id in planTaskIds
            val units = curriculum.units.map { unit ->
                val ids = unit.topics.flatMap { topic -> topic.lessons.map { it.id } }.filter(::inScope) +
                    listOf(UnitTestTask.idFor(unit.id)).filter { planTaskIds != null && it in planTaskIds }
                UnitProgress(unit.id, unit.titleKey, ids.count { it in done }, ids.size)
            }
            val lessons = curriculum.units.flatMap { unit -> unit.topics.flatMap { it.lessons } }
            val problems = lessons.filter { it.kind == LessonKind.PROBLEM && inScope(it.id) }
            val topics = curriculum.units.flatMap { it.topics }
                .map { topic -> topic.lessons.filter { inScope(it.id) } }
                .filter { it.isNotEmpty() }
            return ProgressSummary(
                tasksDone = units.sumOf { it.done },
                tasksTotal = units.sumOf { it.total },
                minutesStudied = lessons.filter { it.id in done }.sumOf { it.minutes },
                topicsDone = topics.count { lessonsOfTopic -> lessonsOfTopic.all { it.id in done } },
                topicsTotal = topics.size,
                problemsDone = problems.count { it.id in done },
                problemsTotal = problems.size,
                ratings = ratings.values.groupingBy { it }.eachCount(),
                units = units.filter { it.total > 0 },
            )
        }
    }
}
