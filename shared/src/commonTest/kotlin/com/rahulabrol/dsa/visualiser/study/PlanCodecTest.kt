package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class PlanCodecTest {

    @Test
    fun everyPresetRoundTrips() {
        for (duration in Duration.entries) for (studyDays in StudyDays.entries) {
            val plan = PlanGenerator.generate(DsaCurriculum.curriculum, PlanOptions.of(duration, studyDays, Weekday.WEDNESDAY))
            assertEquals(plan, PlanCodec.decode(PlanCodec.encode(plan), DsaCurriculum.curriculum), "$duration $studyDays")
        }
    }

    @Test
    fun rescheduledPlanRoundTrips() {
        val plan = PlanGenerator.generate(DsaCurriculum.curriculum, PlanOptions.of(Duration.THREE_MONTHS))
        val behind = PlanGenerator.reschedule(DsaCurriculum.curriculum, plan, emptySet(), today = 40)
        assertEquals(behind, PlanCodec.decode(PlanCodec.encode(behind), DsaCurriculum.curriculum))
    }

    @Test
    fun rejectsDamagedOrOutdatedText() {
        val text = PlanCodec.encode(PlanGenerator.generate(DsaCurriculum.curriculum, PlanOptions.of(Duration.ONE_MONTH)))
        assertNull(PlanCodec.decode("", DsaCurriculum.curriculum))
        assertNull(PlanCodec.decode("garbage", DsaCurriculum.curriculum))
        assertNull(PlanCodec.decode(text.replace("options|30", "options|x"), DsaCurriculum.curriculum))
        assertNull(PlanCodec.decode(text, DsaCurriculum.curriculum, curriculumVersion = DsaCurriculum.VERSION + 1))
        // A task the curriculum no longer has means the plan is stale.
        assertNull(PlanCodec.decode(text.replace("course.theory", "gone.theory"), DsaCurriculum.curriculum))
    }
}
