package com.rahulabrol.dsa.visualiser.study

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class RoadmapCatalogTest {

    @Test
    fun idsAreUniqueAndUsableInResourceNames() {
        val ids = RoadmapCatalog.all.map { it.id }
        assertEquals(ids.size, ids.toSet().size, "duplicate roadmap ids")
        ids.forEach { assertTrue(Regex("[a-z][a-z_]*").matches(it), "'$it' is not a valid resource name part") }
    }

    @Test
    fun dsaComesFirstAndHasContent() {
        val first = RoadmapCatalog.inGroup(RoadmapGroup.SKILL).first()
        assertEquals(RoadmapCatalog.DSA, first.id)
        assertTrue(first.isAvailable)
        assertEquals(DsaCurriculum.curriculum, RoadmapCatalog[RoadmapCatalog.DSA]?.curriculum)
    }

    @Test
    fun bothGroupsAreListed() = RoadmapGroup.entries.forEach { group ->
        assertTrue(RoadmapCatalog.inGroup(group).isNotEmpty(), "no $group roadmaps")
    }

    @Test
    fun lookup() {
        assertNotNull(RoadmapCatalog["kotlin"])
        assertNull(RoadmapCatalog["nope"])
    }

    @Test
    fun progressCountsLessonsDone() {
        val dsa = RoadmapCatalog[RoadmapCatalog.DSA]!!
        val lessons = DsaCurriculum.curriculum.units.flatMap { unit -> unit.topics.flatMap { it.lessons } }
        assertEquals(0f, dsa.progress(emptySet()))
        assertEquals(1f, dsa.progress(lessons.map { it.id }.toSet()))
        assertEquals(1f / lessons.size, dsa.progress(setOf(lessons.first().id, "not.a.lesson")))
        assertEquals(0f, RoadmapCatalog["kotlin"]!!.progress(setOf(lessons.first().id)))
    }
}
