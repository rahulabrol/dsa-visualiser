package com.rahulabrol.dsa.visualiser.content

import com.rahulabrol.dsa.visualiser.algorithms.AlgorithmCatalog
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Checks the real lesson files the app ships, in every language: they parse cleanly, belong to
 * a real lesson, and every visualiser they embed exists and accepts its input. JVM-only because
 * it reads the files from disk; the parser itself is tested on all platforms.
 */
class ContentFilesTest {
    private val root = File("../composeApp/src/commonMain/composeResources/files/content")
    private val lessonIds = DsaCurriculum.curriculum.units.flatMap { u -> u.topics.flatMap { t -> t.lessons.map { it.id } } }.toSet()

    private fun locales() = root.listFiles { f -> f.isDirectory }.orEmpty().sortedBy { it.name }

    private fun lessons(locale: File) = locale.listFiles { f -> f.extension == "md" }.orEmpty().sortedBy { it.name }

    @Test
    fun englishExistsAndIsTheBase() {
        assertTrue(File(root, "en").isDirectory, "missing ${root.path}/en")
        val english = lessons(File(root, "en")).map { it.name }.toSet()
        for (locale in locales()) {
            val extra = lessons(locale).map { it.name }.filter { it !in english }
            assertEquals(emptyList(), extra, "${locale.name} has lessons with no English original")
        }
    }

    @Test
    fun indexListsExactlyTheEnglishLessons() {
        val index = File(root, "index.txt").readLines().map { it.trim() }.filter { it.isNotEmpty() }
        val files = lessons(File(root, "en")).map { it.nameWithoutExtension }
        assertEquals(files.sorted(), index.sorted(), "update files/content/index.txt")
        assertEquals(index.size, index.toSet().size, "duplicate ids in index.txt")
    }

    @Test
    fun everyFileIsCleanAndValid() {
        val problems = mutableListOf<String>()
        for (locale in locales()) for (file in lessons(locale)) {
            val where = "${locale.name}/${file.name}"
            if (file.nameWithoutExtension !in lessonIds) problems += "$where: no lesson with this id in DsaCurriculum"
            val result = LessonParser.parse(file.readText())
            result.issues.forEach { problems += "$where:${it.line}: ${it.message}" }
            if (result.doc.cards.isEmpty()) problems += "$where: no cards"
            for (visual in result.doc.visuals) {
                val algorithm = AlgorithmCatalog[visual.algorithm]
                when {
                    algorithm == null -> problems += "$where: unknown visualiser '${visual.algorithm}'"
                    visual.input != null && algorithm.validate(visual.input) != null ->
                        problems += "$where: input ${visual.input} is invalid for ${visual.algorithm}"
                }
            }
        }
        if (problems.isNotEmpty()) fail(problems.joinToString("\n"))
    }

    @Test
    fun translationsKeepTheSameCardsAndVisuals() {
        val english = File(root, "en")
        for (locale in locales().filter { it.name != "en" }) for (file in lessons(locale)) {
            val original = LessonParser.parse(File(english, file.name).readText()).doc
            val translated = LessonParser.parse(file.readText()).doc
            assertEquals(original.cards.size, translated.cards.size, "${locale.name}/${file.name}: card count")
            assertEquals(original.visuals, translated.visuals, "${locale.name}/${file.name}: visuals must match")
        }
    }
}
