package com.rahulabrol.dsa.visualiser.study

/**
 * Saves a [StudyPlan] as plain text and reads it back, so a plan survives app restarts without a
 * serialization library. One record per line, fields separated by `|`, ids by `,`:
 * ```
 * plan|<format>|<curriculum version>
 * options|<totalDays>|<dailyMinutes>|<maxTier>|<studyDays>|<startWeekday>
 * result|<pace>|<fits>|<overflowDays>
 * omitted|<id>,<id>,...
 * day|<offset>|<kind>|<task id>,<task id>,...
 * ```
 * Tasks are stored by id and resolved against the curriculum when read.
 */
object PlanCodec {
    private const val FORMAT = 1

    fun encode(plan: StudyPlan, curriculumVersion: Int = DsaCurriculum.VERSION): String = buildString {
        val o = plan.options
        appendLine("plan|$FORMAT|$curriculumVersion")
        appendLine("options|${o.totalDays}|${o.dailyMinutes}|${o.maxTier}|${o.studyDays}|${o.startWeekday}")
        appendLine("result|${plan.dailyMinutes}|${plan.fits}|${plan.overflowDays}")
        appendLine("omitted|${plan.omitted.joinToString(",")}")
        plan.days.forEach { day -> appendLine("day|${day.offset}|${day.kind}|${day.tasks.joinToString(",") { it.id }}") }
    }

    /**
     * @return the plan, or `null` if the text is damaged, from another format, or was made for a
     *   different curriculum version (the caller then asks the learner to set up a plan again).
     */
    fun decode(text: String, curriculum: Curriculum, curriculumVersion: Int = DsaCurriculum.VERSION): StudyPlan? = runCatching {
        val lines = text.lines().filter { it.isNotBlank() }.map { it.split("|") }
        val header = lines.first()
        if (header[0] != "plan" || header[1].toInt() != FORMAT || header[2].toInt() != curriculumVersion) return null
        val o = lines.single { it[0] == "options" }
        val options = PlanOptions(
            totalDays = o[1].toInt(),
            dailyMinutes = o[2].toInt(),
            maxTier = Tier.valueOf(o[3]),
            studyDays = StudyDays.valueOf(o[4]),
            startWeekday = Weekday.valueOf(o[5]),
        )
        val r = lines.single { it[0] == "result" }
        val omitted = lines.single { it[0] == "omitted" }[1].split(",").filter { it.isNotEmpty() }
        val tasks = taskIndex(curriculum)
        val days = lines.filter { it[0] == "day" }.map { d ->
            val ids = d[3].split(",").filter { it.isNotEmpty() }
            PlanDay(d[1].toInt(), DayKind.valueOf(d[2]), ids.map { tasks[it] ?: return null })
        }
        StudyPlan(options, days, r[1].toInt(), omitted, r[2].toBooleanStrict(), r[3].toInt())
    }.getOrNull()

    private fun taskIndex(curriculum: Curriculum): Map<String, Task> = buildMap {
        for (unit in curriculum.units) {
            for (topic in unit.topics) for (lesson in topic.lessons) put(lesson.id, LessonTask(lesson, topic.id, unit.id))
            val test = UnitTestTask(unit.id, PlanGenerator.UNIT_TEST_MINUTES)
            put(test.id, test)
        }
    }
}
