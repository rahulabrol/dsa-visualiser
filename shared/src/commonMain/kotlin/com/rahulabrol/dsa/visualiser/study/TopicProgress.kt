package com.rahulabrol.dsa.visualiser.study

/** The four tabs of a topic, in the order a learner works through them. */
enum class TopicStep(val kind: LessonKind) {
    LEARN(LessonKind.THEORY),
    WATCH(LessonKind.VISUAL),
    PRACTISE(LessonKind.PRACTICE),
    SOLVE(LessonKind.PROBLEM),
    ;

    companion object {
        fun of(kind: LessonKind): TopicStep = entries.first { it.kind == kind }
    }
}

/**
 * @property inPlan `null` when there is no plan; `false` marks extra practice the plan left out.
 */
data class LessonItem(val lesson: Lesson, val done: Boolean, val inPlan: Boolean?)

/** What the topic screen shows: every lesson of the topic, by step, with progress. */
data class TopicProgress(val topic: Topic, val steps: Map<TopicStep, List<LessonItem>>) {

    fun items(step: TopicStep): List<LessonItem> = steps[step].orEmpty()

    /** A step is complete when everything the learner is asked to do in it is done. */
    fun isComplete(step: TopicStep): Boolean = required(step).let { it.isNotEmpty() && it.all { item -> item.done } }

    /** Where to open the topic: the first step with work left, or Solve when all is done. */
    val firstOpenStep: TopicStep get() = TopicStep.entries.firstOrNull { !isComplete(it) } ?: TopicStep.SOLVE

    private fun required(step: TopicStep) = items(step).filter { it.inPlan != false }

    companion object {
        /** @param planned ids of tasks in the learner's plan, or `null` without a plan. */
        fun of(topic: Topic, done: Set<String>, planned: Set<String>?): TopicProgress = TopicProgress(
            topic,
            TopicStep.entries.associateWith { step ->
                topic.lessons.filter { it.kind == step.kind }.map { lesson ->
                    // Done work counts as part of the plan, even if a re-plan dropped it.
                    val inPlan = planned?.let { lesson.id in it || lesson.id in done }
                    LessonItem(lesson, lesson.id in done, inPlan)
                }
            },
        )
    }
}
