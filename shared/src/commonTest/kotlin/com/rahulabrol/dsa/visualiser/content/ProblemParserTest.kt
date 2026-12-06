package com.rahulabrol.dsa.visualiser.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ProblemParserTest {
    private val valid = """
        # Pair with a given sum
        ::problem{difficulty=easy}

        ::statement
        Given a **sorted** array, find two values that add up to `target`.
        ::visual{algo=bubble_sort input=3,1,2}

        ::example
        Input: a = [1, 3, 5], target = 8

        ::example
        Input: a = [1, 2], target = 9

        ::constraints
        - 2 ≤ n ≤ 10⁵

        ::hint
        The array is sorted.
        ::hint
        Start at both ends.

        ::approach
        Move the pointers inwards.

        ::solution{lang=cpp}
        ```cpp
        int x = 1;
        ```
        ::solution{lang=python}
        ```python
        x = 1
        ```
        ::complexity{time=O(n) space=O(1)}
    """.trimIndent()

    @Test
    fun readsEverySection() {
        val result = ProblemParser.parse(valid)
        assertEquals(emptyList(), result.issues)
        val doc = result.doc
        assertEquals("Pair with a given sum", doc.title)
        assertEquals(Difficulty.EASY, doc.difficulty)
        assertEquals(2, doc.statement.size)
        assertEquals(2, doc.examples.size)
        assertEquals(1, doc.constraints.size)
        assertEquals(2, doc.hints.size)
        assertEquals(listOf(Block.Paragraph(listOf(Run("Start at both ends.")))), doc.hints[1])
        assertEquals(listOf(Block.Paragraph(listOf(Run("Move the pointers inwards.")))), doc.approach)
        assertEquals(listOf(Solution("cpp", "int x = 1;"), Solution("python", "x = 1")), doc.solutions)
        assertEquals("x = 1", doc.solution("python")?.code)
        assertEquals("O(n)" to "O(1)", doc.time to doc.space)
        assertEquals(listOf(Block.Visual("bubble_sort", listOf(3, 1, 2))), doc.visuals)
    }

    @Test
    fun constraintsAreOptional() {
        val result = ProblemParser.parse(valid.replace("::constraints\n- 2 ≤ n ≤ 10⁵\n", ""))
        assertEquals(emptyList(), result.issues)
        assertTrue(result.doc.constraints.isEmpty())
    }

    @Test
    fun missingSectionsAreReported() {
        val result = ProblemParser.parse("# T\n::problem{difficulty=easy}\n::statement\nHi")
        val messages = result.issues.map { it.message }
        listOf("::example", "::hint", "::approach", "::solution", "::complexity").forEach { section ->
            assertTrue(messages.any { section in it }, "expected an issue about $section in $messages")
        }
    }

    @Test
    fun badSectionsAreReportedWithLines() {
        val text = valid
            .replace("difficulty=easy", "difficulty=trivial")
            .replace("::solution{lang=python}\n```python\nx = 1\n```", "::solution{lang=python}\nNot code")
            .replace("time=O(n) space=O(1)", "time=O(n)")
        val issues = ProblemParser.parse(text).issues
        val lines = text.lines()
        assertTrue(issues.any { lines[it.line - 1].startsWith("::problem") }, issues.toString())
        assertTrue(issues.any { lines[it.line - 1].startsWith("::solution{lang=python}") }, issues.toString())
        assertTrue(issues.any { lines[it.line - 1].startsWith("::complexity") }, issues.toString())
    }

    @Test
    fun duplicatesAndStrayTextAreReported() {
        assertTrue(ProblemParser.parse(valid.replace("::approach", "::approach\nOne.\n::approach")).issues.isNotEmpty())
        assertTrue(ProblemParser.parse(valid.replace("::solution{lang=python}", "::solution{lang=cpp}")).issues.isNotEmpty())
        assertTrue(ProblemParser.parse(valid.replace("::problem{difficulty=easy}", "stray\n::problem{difficulty=easy}")).issues.isNotEmpty())
    }

    @Test
    fun blockIssuesKeepTheirLineInTheFile() {
        val text = valid.replace("Start at both ends.", "::quiz{}")
        // The hint is now empty too; that is a second, separate issue.
        val issue = ProblemParser.parse(text).issues.single { "unknown directive" in it.message }
        assertEquals("::quiz{}", text.lines()[issue.line - 1])
    }
}
