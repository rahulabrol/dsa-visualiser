package com.rahulabrol.dsa.visualiser.study

/** How the Roadmap tab groups roadmaps. */
enum class RoadmapGroup {
    /** One subject in depth: DSA, Kotlin, databases, ... */
    SKILL,

    /** Everything one job needs, built from skill roadmaps: frontend, backend, DevOps, ... */
    ROLE,
}

/**
 * One roadmap on the Roadmap tab.
 *
 * Its text comes from string resources named after [id]: `roadmap_<id>_title`,
 * `roadmap_<id>_summary` and `roadmap_<id>_short` (a two- to four-letter monogram for its tile).
 *
 * @property id stable; also used in navigation. Never rename.
 * @property curriculum its content, or `null` while it is still being written ("coming soon").
 */
data class Roadmap(
    val id: String,
    val group: RoadmapGroup,
    val curriculum: Curriculum? = null,
) {
    val titleKey: String get() = "roadmap_${id}_title"
    val summaryKey: String get() = "roadmap_${id}_summary"
    val shortKey: String get() = "roadmap_${id}_short"

    val isAvailable: Boolean get() = curriculum != null

    /** Share of this roadmap's lessons in [done], from 0 to 1; 0 while it is coming soon. */
    fun progress(done: Set<String>): Float {
        val lessons = curriculum?.units?.flatMap { unit -> unit.topics.flatMap { it.lessons } }.orEmpty()
        if (lessons.isEmpty()) return 0f
        return lessons.count { it.id in done }.toFloat() / lessons.size
    }
}

/** Every roadmap, in the order the Roadmap tab lists them. Only DSA has content so far. */
object RoadmapCatalog {
    const val DSA = "dsa"

    val all: List<Roadmap> = listOf(
        Roadmap(DSA, RoadmapGroup.SKILL, DsaCurriculum.curriculum),
        Roadmap("system_design", RoadmapGroup.SKILL),
        Roadmap("databases", RoadmapGroup.SKILL),
        Roadmap("kotlin", RoadmapGroup.SKILL),
        Roadmap("java", RoadmapGroup.SKILL),
        Roadmap("python", RoadmapGroup.SKILL),
        Roadmap("javascript", RoadmapGroup.SKILL),
        Roadmap("android", RoadmapGroup.SKILL),
        Roadmap("aosp", RoadmapGroup.SKILL),
        Roadmap("frontend", RoadmapGroup.ROLE),
        Roadmap("backend", RoadmapGroup.ROLE),
        Roadmap("fullstack", RoadmapGroup.ROLE),
        Roadmap("android_dev", RoadmapGroup.ROLE),
        Roadmap("ios_dev", RoadmapGroup.ROLE),
        Roadmap("devops", RoadmapGroup.ROLE),
        Roadmap("data_engineer", RoadmapGroup.ROLE),
        Roadmap("ml_engineer", RoadmapGroup.ROLE),
        Roadmap("qa_engineer", RoadmapGroup.ROLE),
    )

    operator fun get(id: String): Roadmap? = all.firstOrNull { it.id == id }

    fun inGroup(group: RoadmapGroup): List<Roadmap> = all.filter { it.group == group }
}
