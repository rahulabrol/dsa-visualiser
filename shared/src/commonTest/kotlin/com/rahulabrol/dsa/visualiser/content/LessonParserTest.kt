package com.rahulabrol.dsa.visualiser.content

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LessonParserTest {

    private fun parse(text: String) = LessonParser.parse(text.trimIndent())

    private fun clean(text: String): LessonDoc {
        val result = parse(text)
        assertEquals(emptyList(), result.issues)
        return result.doc
    }

    @Test
    fun titleCardsAndBlocks() {
        val doc = clean(
            """
            # Bubble sort

            ## The idea
            Compare neighbours and
            swap them.

            - first
            - second
              continued
            ---
            1. one
            2. two

            ```kotlin
            if (a > b) {
                swap()
            }
            ```
            """,
        )
        assertEquals("Bubble sort", doc.title)
        assertEquals(2, doc.cards.size)
        assertEquals(
            listOf(
                Block.Heading(2, listOf(Run("The idea"))),
                Block.Paragraph(listOf(Run("Compare neighbours and swap them."))),
                Block.BulletList(listOf(listOf(Run("first")), listOf(Run("second continued")))),
            ),
            doc.cards[0].blocks,
        )
        assertEquals(
            listOf(
                Block.NumberedList(listOf(listOf(Run("one")), listOf(Run("two")))),
                Block.Code("kotlin", "if (a > b) {\n    swap()\n}"),
            ),
            doc.cards[1].blocks,
        )
    }

    @Test
    fun inlineStyles() {
        val runs = (clean("# T\nUse **bold**, *italic*, `a[i]` and \\*stars\\*.").cards[0].blocks[0] as Block.Paragraph).runs
        assertEquals(
            listOf(
                Run("Use "),
                Run("bold", bold = true),
                Run(", "),
                Run("italic", italic = true),
                Run(", "),
                Run("a[i]", code = true),
                Run(" and *stars*."),
            ),
            runs,
        )
    }

    @Test
    fun unclosedMarkersStayLiteral() {
        val runs = (clean("# T\n2 * 3 = 6 and a ` tick").cards[0].blocks[0] as Block.Paragraph).runs
        assertEquals(listOf(Run("2 * 3 = 6 and a ` tick")), runs)
    }

    @Test
    fun codeKeepsMarkdownCharacters() {
        val code = clean("# T\n```\n**not bold** # not a heading\n- not a list\n```").cards[0].blocks[0]
        assertEquals(Block.Code(null, "**not bold** # not a heading\n- not a list"), code)
    }

    @Test
    fun calloutsAndVisuals() {
        val doc = clean(
            """
            # T
            :::tip
            Watch the **largest** value.
            - it moves right
            :::
            ::visual{algo=bubble_sort input=5,1,4}
            ::visual{algo=bubble_sort}
            """,
        )
        assertEquals(
            listOf(
                Block.Callout(
                    CalloutKind.TIP,
                    listOf(
                        Block.Paragraph(listOf(Run("Watch the "), Run("largest", bold = true), Run(" value."))),
                        Block.BulletList(listOf(listOf(Run("it moves right")))),
                    ),
                ),
                Block.Visual("bubble_sort", listOf(5, 1, 4)),
                Block.Visual("bubble_sort", null),
            ),
            doc.cards.single().blocks,
        )
        assertEquals(2, doc.visuals.size)
    }

    @Test
    fun visualInputMustBeSpaceFreeOrIsReported() {
        // Attributes are space-separated, so "5, 1,4" splits; that is reported, not guessed.
        val result = parse("# T\n::visual{algo=bubble_sort input=5, 1,4}")
        assertTrue(result.issues.isNotEmpty())
        assertEquals(Block.Visual("bubble_sort", listOf(5, 1, 4)), clean("# T\n::visual{algo=bubble_sort input=5,1,4}").cards[0].blocks[0])
    }

    @Test
    fun problemsAreReportedWithLineNumbers() {
        val result = parse(
            """
            no title here
            :::danger
            text
            :::
            ::quiz{}
            ::visual{input=1,2}
            ::visual{algo=x input=1,b}
            ```
            never closed
            """,
        )
        val lines = result.issues.map { it.line }
        assertEquals(listOf(1, 2, 5, 6, 7, 8), lines, result.issues.toString())
    }

    @Test
    fun emptyCardsAndNestingAreReported() {
        assertEquals(listOf(2), parse("# T\n---\ntext").issues.map { it.line })
        assertTrue(parse("# T\n:::note\n:::tip\nx\n:::\n:::").issues.isNotEmpty())
        assertTrue(parse("# T\n:::note\nx\n---\ny\n:::").issues.isNotEmpty())
        assertTrue(parse("# T\n# Second title").issues.isNotEmpty())
    }

    @Test
    fun windowsLineEndingsWork() {
        assertEquals(listOf(Block.Paragraph(listOf(Run("a b")))), clean("# T\r\na\r\nb").cards[0].blocks)
    }

    @Test
    fun diagramsAreReadByName() {
        val result = LessonParser.parse("# T\n::diagram{name=growth}\n\n::diagram{name=topic_steps}")
        assertEquals(emptyList(), result.issues)
        assertEquals(
            listOf(Block.Diagram(DiagramKind.GROWTH), Block.Diagram(DiagramKind.TOPIC_STEPS)),
            result.doc.cards.single().blocks,
        )
    }

    @Test
    fun unknownDiagramsAreReported() {
        val result = LessonParser.parse("# T\n::diagram{name=nope}\n\n::diagram{size=2}\n\nText.")
        assertEquals(listOf(2, 4, 4), result.issues.map { it.line })
        assertEquals(listOf<Block>(Block.Paragraph(listOf(Run("Text.")))), result.doc.cards.single().blocks)
    }
}
