package com.rahulabrol.dsa.visualiser.visualiser

import com.rahulabrol.dsa.visualiser.algorithms.AlgorithmCatalog
import com.rahulabrol.dsa.visualiser.core.ArrayLimits
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.RoadmapCatalog
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertTrue
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.allStringResources

/** `shared` refers to strings by name; every name it can emit must exist, or users see raw keys. */
class StringKeysTest {

    private val algorithms = AlgorithmCatalog.all

    @Test
    fun metadataKeysExist() = algorithms.forEach { algorithm ->
        val keys = listOf(algorithm.info.nameKey) + algorithm.info.pseudocode.map { it.key }
        keys.forEach { assertTrue(it in Res.allStringResources, "missing string resource '$it'") }
    }

    @Test
    fun explanationKeysExist() = algorithms.forEach { algorithm ->
        val random = Random(7)
        val top = minOf(algorithm.info.values.last, 99)
        val inputs = listOf(algorithm.sampleInput(), emptyList(), listOf(1), (minOf(top, 40) downTo 0).toList()) +
            List(20) { List(random.nextInt(ArrayLimits.MAX_SIZE)) { random.nextInt(top + 1) } }
        val keys = inputs.flatMap { input -> algorithm.trace(input).steps.map { it.explanation.key } }.toSet()
        keys.forEach { assertTrue(it in Res.allStringResources, "missing string resource '$it'") }
    }

    @Test
    fun curriculumTitlesExist() {
        val units = DsaCurriculum.curriculum.units
        val keys = units.map { it.titleKey } + units.flatMap { unit -> unit.topics.map { it.titleKey } }
        keys.forEach { assertTrue(it in Res.allStringResources, "missing string resource '$it'") }
    }

    @Test
    fun roadmapTextsExist() = RoadmapCatalog.all.forEach { roadmap ->
        listOf(roadmap.titleKey, roadmap.summaryKey, roadmap.shortKey)
            .forEach { assertTrue(it in Res.allStringResources, "missing string resource '$it'") }
    }
}
