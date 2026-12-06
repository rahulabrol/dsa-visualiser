package com.rahulabrol.dsa.visualiser.data

import com.rahulabrol.dsa.visualiser.study.Rating
import com.russhwolf.settings.MapSettings
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/** The real store against in-memory settings: what is saved reads back the same. */
class SettingsStudyStoreTest {
    @Test
    fun everythingRoundTrips() {
        val settings = MapSettings()
        SettingsStudyStore(settings).apply {
            planText = "plan|1|1"
            startEpochDay = 20_000
            done = setOf("b", "a")
            ratings = mapOf("x.p1" to Rating.SOLVED, "y.p2" to Rating.NOT_SOLVED)
            solutionLanguage = "java"
            doneOn = mapOf("b" to 20_001L, "unit_test:arrays" to 20_002L)
        }
        val read = SettingsStudyStore(settings)
        assertEquals("plan|1|1", read.planText)
        assertEquals(20_000L, read.startEpochDay)
        assertEquals(setOf("a", "b"), read.done)
        assertEquals(mapOf("x.p1" to Rating.SOLVED, "y.p2" to Rating.NOT_SOLVED), read.ratings)
        assertEquals("java", read.solutionLanguage)
        assertEquals(mapOf("b" to 20_001L, "unit_test:arrays" to 20_002L), read.doneOn)
    }

    @Test
    fun emptyAndUnknownValuesAreSafe() {
        val settings = MapSettings()
        val store = SettingsStudyStore(settings)
        assertNull(store.planText)
        assertEquals(emptySet(), store.done)
        assertEquals(emptyMap(), store.ratings)
        // A rating written by a newer app version is skipped, not a crash.
        settings.putString("study.ratings", "x.p1=SOLVED\ny.p2=MASTERED")
        assertEquals(mapOf("x.p1" to Rating.SOLVED), store.ratings)
        store.planText = null
        assertNull(store.planText)
    }
}
