package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test

/** Prints what each preset delivers with realistic content; used to calibrate the presets. */
class PlanReportTest {
    @Test
    fun report() {
        for (studyDays in StudyDays.entries) for (duration in Duration.entries) {
            val plan = PlanGenerator.generate(RealisticCurriculum, PlanOptions.of(duration, studyDays))
            val lessons = plan.tasks.filterIsInstance<LessonTask>()
            val selected = RealisticCurriculum.units.flatMap { it.topics }.filter { it.tier <= duration.maxTier }
                .flatMap { t -> t.lessons.filter { it.tier <= duration.maxTier } }
            println(
                "REPORT $duration $studyDays: pace=${plan.dailyMinutes}min fits=${plan.fits} overflow=${plan.overflowDays} " +
                    "topics=${lessons.map { it.topicId }.toSet().size} problems=${lessons.count { it.lesson.kind == LessonKind.PROBLEM }}" +
                    "/${selected.count { it.kind == LessonKind.PROBLEM }} hours=${plan.totalMinutes / 60}/${(selected.sumOf { it.minutes }) / 60} " +
                    "omitted=${plan.omitted.size} studyDays=${plan.days.count { it.kind == DayKind.STUDY }}",
            )
        }
    }
}
