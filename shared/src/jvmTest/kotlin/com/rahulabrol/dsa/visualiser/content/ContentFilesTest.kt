package com.rahulabrol.dsa.visualiser.content

import com.rahulabrol.dsa.visualiser.algorithms.AlgorithmCatalog
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.LessonKind
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Checks the real lesson files the app ships, in every language: they parse cleanly, belong to
 * a real lesson, and every visualiser they embed exists and accepts its input. Problem files
 * use the problem format and must have a solution in every language of [ProblemDoc.LANGUAGES]. JVM-only because
 * it reads the files from disk; the parser itself is tested on all platforms.
 */
class ContentFilesTest {
    private val root = File("../composeApp/src/commonMain/composeResources/files/content")
    private val lessons = DsaCurriculum.curriculum.units.flatMap { u -> u.topics.flatMap { it.lessons } }.associateBy { it.id }

    private fun isProblem(file: File) = lessons[file.nameWithoutExtension]?.kind == LessonKind.PROBLEM

    /** Parses a file with the parser its lesson kind needs: (issues, visuals, cards or sections). */
    private fun check(file: File): Triple<List<ParseIssue>, List<Block.Visual>, Int> = if (isProblem(file)) {
        ProblemParser.parse(file.readText()).let { Triple(it.issues, it.doc.visuals, it.doc.hints.size) }
    } else {
        LessonParser.parse(file.readText()).let { Triple(it.issues, it.doc.visuals, it.doc.cards.size) }
    }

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
            if (file.nameWithoutExtension !in lessons) problems += "$where: no lesson with this id in DsaCurriculum"
            val (issues, visuals, parts) = check(file)
            issues.forEach { problems += "$where:${it.line}: ${it.message}" }
            if (parts == 0) problems += "$where: empty"
            if (isProblem(file)) {
                val languages = ProblemParser.parse(file.readText()).doc.solutions.map { it.language }
                if (languages != ProblemDoc.LANGUAGES) {
                    problems += "$where: solutions must be ${ProblemDoc.LANGUAGES} in that order, found $languages"
                }
            }
            for (visual in visuals) {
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
            val where = "${locale.name}/${file.name}"
            val (_, originalVisuals, originalParts) = check(File(english, file.name))
            val (_, translatedVisuals, translatedParts) = check(file)
            assertEquals(originalParts, translatedParts, "$where: card / hint count")
            assertEquals(originalVisuals, translatedVisuals, "$where: visuals must match")
            if (isProblem(file)) {
                val original = ProblemParser.parse(File(english, file.name).readText()).doc
                val translated = ProblemParser.parse(file.readText()).doc
                assertEquals(original.solutions, translated.solutions, "$where: code is never translated")
                assertEquals(original.examples.size, translated.examples.size, "$where: example count")
            }
        }
    }
}
