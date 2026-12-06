package com.rahulabrol.dsa.visualiser.content

/**
 * A lesson as the reader shows it: a title and a sequence of cards, one idea per card.
 * Produced by [LessonParser] from a content file; never contains UI or platform types.
 */
data class LessonDoc(val title: String, val cards: List<Card>) {
    /** Every inline visualiser in the lesson, for validation. */
    val visuals: List<Block.Visual>
        get() = cards.flatMap { card -> card.blocks.flatMap { it.flatten() } }.filterIsInstance<Block.Visual>()
}

data class Card(val blocks: List<Block>)

/** A run of text with one combination of styles. Paragraphs and list items are lists of runs. */
data class Run(val text: String, val bold: Boolean = false, val italic: Boolean = false, val code: Boolean = false)

sealed interface Block {
    /** `## Heading` (level 2) or `### Heading` (level 3). Level 1 is the lesson title. */
    data class Heading(val level: Int, val runs: List<Run>) : Block

    data class Paragraph(val runs: List<Run>) : Block

    data class BulletList(val items: List<List<Run>>) : Block

    data class NumberedList(val items: List<List<Run>>) : Block

    /** A fenced code block, shown in the monospace font exactly as written. */
    data class Code(val language: String?, val text: String) : Block

    /** `:::note` … `:::`: a boxed aside. */
    data class Callout(val kind: CalloutKind, val blocks: List<Block>) : Block

    /** `::visual{algo=bubble_sort input=5,1,4,2}`: a live mini visualiser. */
    data class Visual(val algorithm: String, val input: List<Int>?) : Block

    /** `::diagram{name=growth}`: a small drawn figure the app knows how to draw. */
    data class Diagram(val diagram: DiagramKind) : Block

    fun flatten(): List<Block> = if (this is Callout) listOf(this) + blocks.flatMap { it.flatten() } else listOf(this)
}

enum class CalloutKind { NOTE, TIP, WARNING }

/**
 * The figures `::diagram{name=...}` can show, by [id]. Each is drawn by the app (labels come from
 * string resources), so a lesson stays plain text and still gets a picture.
 */
enum class DiagramKind(val id: String) {
    /** Learn → Watch → Practise → Solve, the four steps of every topic. */
    TOPIC_STEPS("topic_steps"),

    /** How O(1), O(log n), O(n), O(n log n) and O(n²) grow as n grows. */
    GROWTH("growth"),
    ;

    companion object {
        fun of(id: String): DiagramKind? = entries.firstOrNull { it.id == id }
    }
}

/** A problem found while parsing, with its 1-based line number. */
data class ParseIssue(val line: Int, val message: String)

/** The parser never fails: it returns what it could read and lists anything wrong. */
data class ParseResult(val doc: LessonDoc, val issues: List<ParseIssue>)
