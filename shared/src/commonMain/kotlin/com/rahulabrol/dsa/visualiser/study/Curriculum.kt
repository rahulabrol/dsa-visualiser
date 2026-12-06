package com.rahulabrol.dsa.visualiser.study

/**
 * How essential a topic or lesson is. A plan includes everything up to its [PlanOptions.maxTier]:
 * a 1-month plan only [CORE], a 1-year plan everything.
 */
enum class Tier { CORE, STANDARD, ADVANCED, EXTRA }

/** The four steps of a topic, in the order a learner does them (Learn → Watch → Practise → Solve). */
enum class LessonKind { THEORY, VISUAL, PRACTICE, PROBLEM }

/**
 * One unit of study work, done in one sitting.
 *
 * @property id globally unique and stable: saved progress refers to it. Never reuse or rename.
 * @property minutes realistic time for a student, including reading and thinking.
 * @property priority for problems: when a plan is short of time, lower priority problems are
 *   dropped first. Ignored for other kinds, which are never dropped on their own.
 */
data class Lesson(
    val id: String,
    val kind: LessonKind,
    val minutes: Int,
    val tier: Tier = Tier.CORE,
    val priority: Int = 0,
)

/**
 * @property prerequisites ids of topics that must come earlier in the curriculum.
 * @property visualiser id of the [com.rahulabrol.dsa.visualiser.core.AlgorithmInfo] that shows
 *   this topic, if one exists yet.
 */
data class Topic(
    val id: String,
    val titleKey: String,
    val tier: Tier,
    val lessons: List<Lesson>,
    val prerequisites: List<String> = emptyList(),
    val visualiser: String? = null,
)

/** A unit of the roadmap (Arrays, Graphs, ...). Named to avoid clashing with [kotlin.Unit]. */
data class StudyUnit(
    val id: String,
    val titleKey: String,
    val topics: List<Topic>,
)

/** The whole course, in teaching order. */
data class Curriculum(val units: List<StudyUnit>) {

    fun topic(id: String): Topic? = units.firstNotNullOfOrNull { unit -> unit.topics.firstOrNull { it.id == id } }

    fun unitOf(topicId: String): StudyUnit? = units.firstOrNull { unit -> unit.topics.any { it.id == topicId } }

    /** The lesson with [lessonId] and where it sits, or `null` if no such lesson exists. */
    fun lessonTask(lessonId: String): LessonTask? = units.firstNotNullOfOrNull { unit ->
        unit.topics.firstNotNullOfOrNull { topic ->
            topic.lessons.firstOrNull { it.id == lessonId }?.let { LessonTask(it, topic.id, unit.id) }
        }
    }

    /**
     * The unit the learner is on now, or `null` when everything is done.
     *
     * With a plan it is the unit of the plan's first unfinished task, so topics the plan leaves
     * out never hold the learner back. Without one it is the first unit with an unfinished lesson.
     */
    fun currentUnitId(done: Set<String>, plan: StudyPlan?): String? {
        if (plan != null) return plan.tasks.firstOrNull { it.id !in done }?.unitId
        return units.firstOrNull { unit -> unit.topics.any { topic -> topic.lessons.any { it.id !in done } } }?.id
    }

    /** Problems with the content that would make a plan wrong; empty when valid. */
    fun problems(): List<String> = buildList {
        val ids = mutableSetOf<String>()
        fun unique(id: String, what: String) {
            if (!ids.add(id)) add("duplicate id '$id' ($what)")
        }
        val seenTopics = mutableSetOf<String>()
        val allTopics = units.flatMap { unit -> unit.topics.map { it.id } }.toSet()
        for (unit in units) {
            unique(unit.id, "unit")
            if (unit.topics.isEmpty()) add("unit '${unit.id}' has no topics")
            for (topic in unit.topics) {
                unique(topic.id, "topic")
                if (topic.lessons.isEmpty()) add("topic '${topic.id}' has no lessons")
                for (prerequisite in topic.prerequisites) {
                    when (prerequisite) {
                        !in allTopics -> add("topic '${topic.id}' needs unknown topic '$prerequisite'")
                        !in seenTopics -> add("topic '${topic.id}' needs '$prerequisite', which comes later")
                    }
                }
                for (lesson in topic.lessons) {
                    unique(lesson.id, "lesson")
                    if (lesson.minutes <= 0) add("lesson '${lesson.id}' has ${lesson.minutes} minutes")
                    if (lesson.tier < topic.tier) {
                        add("lesson '${lesson.id}' is ${lesson.tier} inside ${topic.tier} topic '${topic.id}'")
                    }
                }
                seenTopics += topic.id
            }
        }
    }
}
