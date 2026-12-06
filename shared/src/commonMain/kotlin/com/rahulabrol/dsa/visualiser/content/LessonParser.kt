package com.rahulabrol.dsa.visualiser.content

/**
 * Reads the lesson format: a deliberately tiny Markdown subset, so content can be written and
 * translated without code and parsed on every platform with no library.
 *
 * ```
 * # Lesson title              first line, required
 * ## Heading / ### Heading
 * Paragraph text, joined across lines until a blank line, with **bold**, *italic* and `code`.
 * - bullet item               1. numbered item
 * ```kotlin ... ```           fenced code, kept exactly as written
 * :::note / :::tip / :::warning ... :::     a boxed aside (no cards or callouts inside)
 * ::visual{algo=bubble_sort input=5,1,4,2}  a live visualiser (input optional)
 * ::diagram{name=growth}      a drawn figure, one of [DiagramKind]
 * ---                         starts the next card
 * ```
 * A backslash escapes the next character (`\*` is a literal star).
 */
object LessonParser {

    fun parse(text: String): ParseResult = Reader(lines(text)).read()

    internal fun lines(text: String): List<String> = text.replace("\r\n", "\n").split("\n")

    /**
     * Reads [lines] as plain blocks (no title, no cards), for sections of other documents such
     * as problems. Issue line numbers count from [firstLine] (0-based) in the whole file.
     */
    internal fun parseBlocks(lines: List<String>, firstLine: Int, issues: MutableList<ParseIssue>): List<Block> =
        Reader(lines, firstLine).readBlocks().also { issues += it.second }.first

    private class Reader(private val lines: List<String>, private val firstLine: Int = 0) {
        private val issues = mutableListOf<ParseIssue>()
        private var i = 0

        fun readBlocks(): Pair<List<Block>, List<ParseIssue>> {
            val blocks = mutableListOf<Block>()
            while (i < lines.size) {
                if (lines[i].trim() == "---") {
                    issue(i, "card breaks are not allowed here")
                    i++
                } else {
                    readBlock(insideCallout = false)?.let { blocks += it }
                }
            }
            return blocks to issues
        }

        fun read(): ParseResult {
            var title = ""
            skipBlank()
            if (i < lines.size && lines[i].startsWith("# ")) {
                title = lines[i].removePrefix("# ").trim()
                i++
            } else {
                issue(i, "a lesson must start with a '# Title' line")
            }
            val cards = mutableListOf<Card>()
            var blocks = mutableListOf<Block>()
            fun endCard(line: Int) {
                if (blocks.isEmpty()) issue(line, "empty card") else cards += Card(blocks)
                blocks = mutableListOf()
            }
            while (i < lines.size) {
                val line = lines[i]
                when {
                    line.trim() == "---" -> {
                        endCard(i)
                        i++
                    }
                    else -> readBlock(insideCallout = false)?.let { blocks += it }
                }
            }
            endCard(lines.size - 1)
            return ParseResult(LessonDoc(title, cards), issues)
        }

        /** Reads one block starting at [i]; returns null for blank lines. */
        private fun readBlock(insideCallout: Boolean): Block? {
            val line = lines[i]
            val trimmed = line.trim()
            return when {
                trimmed.isEmpty() -> null.also { i++ }
                trimmed.startsWith("```") -> readCode()
                trimmed.startsWith(":::") -> {
                    if (insideCallout) {
                        issue(i, "callouts cannot be nested")
                        i++
                        null
                    } else {
                        readCallout()
                    }
                }
                trimmed.startsWith("::") -> readDirective()
                trimmed.startsWith("### ") -> Block.Heading(3, inline(trimmed.removePrefix("### "))).also { i++ }
                trimmed.startsWith("## ") -> Block.Heading(2, inline(trimmed.removePrefix("## "))).also { i++ }
                trimmed.startsWith("# ") -> {
                    issue(i, "only the first line may be a '# Title'; use '##' for headings")
                    Block.Heading(2, inline(trimmed.removePrefix("# "))).also { i++ }
                }
                isBullet(trimmed) -> Block.BulletList(readItems(::isBullet) { it.drop(2) })
                isNumbered(trimmed) -> Block.NumberedList(readItems(::isNumbered) { it.substringAfter(". ") })
                else -> readParagraph()
            }
        }

        private fun readCode(): Block {
            val open = i
            val language = lines[i].trim().removePrefix("```").trim().ifEmpty { null }
            i++
            val body = mutableListOf<String>()
            while (i < lines.size && lines[i].trim() != "```") body += lines[i++]
            if (i >= lines.size) issue(open, "code block is not closed with ```") else i++
            return Block.Code(language, body.joinToString("\n").trimIndent())
        }

        private fun readCallout(): Block? {
            val open = i
            val name = lines[i].trim().removePrefix(":::").trim()
            val kind = CalloutKind.entries.firstOrNull { it.name.equals(name, ignoreCase = true) }
            if (kind == null) issue(open, "unknown callout ':::$name' (use note, tip or warning)")
            i++
            val blocks = mutableListOf<Block>()
            while (i < lines.size && lines[i].trim() != ":::") {
                if (lines[i].trim() == "---") {
                    issue(i, "a card break cannot be inside a callout")
                    break
                }
                readBlock(insideCallout = true)?.let { blocks += it }
            }
            if (i < lines.size && lines[i].trim() == ":::") i++ else issue(open, "callout is not closed with :::")
            if (blocks.isEmpty()) issue(open, "empty callout")
            return kind?.let { Block.Callout(it, blocks) }
        }

        private fun readDirective(): Block? {
            val line = i
            val text = lines[i++].trim()
            val match = DIRECTIVE.matchEntire(text)
            val name = match?.groupValues?.get(1)
            if (match == null || (name != "visual" && name != "diagram")) {
                issue(line, "unknown directive '$text'")
                return null
            }
            val attributes = match.groupValues[2].trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.associate { pair ->
                val key = pair.substringBefore("=")
                if ("=" !in pair) issue(line, "attribute '$pair' needs a value")
                key to pair.substringAfter("=", "")
            }
            if (name == "diagram") {
                attributes.keys.filter { it != "name" }.forEach { issue(line, "unknown attribute '$it'") }
                val kind = attributes["name"]?.let(DiagramKind::of)
                if (kind == null) issue(line, "::diagram needs name=<one of ${DiagramKind.entries.joinToString { it.id }}>")
                return kind?.let { Block.Diagram(it) }
            }
            attributes.keys.filter { it !in VISUAL_KEYS }.forEach { issue(line, "unknown attribute '$it'") }
            val algorithm = attributes["algo"]
            if (algorithm.isNullOrEmpty()) {
                issue(line, "::visual needs algo=<id>")
                return null
            }
            val input = attributes["input"]?.let { raw ->
                val values = raw.split(",").map { it.trim().toIntOrNull() }
                if (values.any { it == null }) {
                    issue(line, "input must be comma-separated whole numbers")
                    null
                } else {
                    values.filterNotNull()
                }
            }
            return Block.Visual(algorithm, input)
        }

        private fun readItems(isItem: (String) -> Boolean, strip: (String) -> String): List<List<Run>> {
            val items = mutableListOf<String>()
            while (i < lines.size) {
                val line = lines[i]
                val trimmed = line.trim()
                when {
                    isItem(trimmed) -> items += strip(trimmed)
                    // Indented lines continue the current item.
                    trimmed.isNotEmpty() && line.startsWith("  ") && items.isNotEmpty() ->
                        items[items.lastIndex] = items.last() + " " + trimmed
                    else -> break
                }
                i++
            }
            return items.map { inline(it) }
        }

        private fun readParagraph(): Block {
            val parts = mutableListOf<String>()
            while (i < lines.size) {
                val trimmed = lines[i].trim()
                if (trimmed.isEmpty() || trimmed == "---" || startsBlock(trimmed)) break
                parts += trimmed
                i++
            }
            return Block.Paragraph(inline(parts.joinToString(" ")))
        }

        private fun startsBlock(t: String) =
            t.startsWith("```") || t.startsWith("::") || t.startsWith("#") || isBullet(t) || isNumbered(t)

        private fun isBullet(t: String) = t.startsWith("- ") || t.startsWith("* ")

        private fun isNumbered(t: String) = NUMBERED.containsMatchIn(t)

        private fun skipBlank() {
            while (i < lines.size && lines[i].isBlank()) i++
        }

        private fun issue(index: Int, message: String) {
            issues += ParseIssue(firstLine + index.coerceAtMost(lines.lastIndex).coerceAtLeast(0) + 1, message)
        }

        /** Inline styles. An unclosed marker is kept as literal text. */
        fun inline(text: String): List<Run> {
            val runs = mutableListOf<Run>()
            val buffer = StringBuilder()
            var bold = false
            var italic = false
            fun flush() {
                if (buffer.isNotEmpty()) runs += Run(buffer.toString(), bold, italic)
                buffer.clear()
            }
            var k = 0
            while (k < text.length) {
                val c = text[k]
                when {
                    c == '\\' && k + 1 < text.length -> {
                        buffer.append(text[k + 1])
                        k += 2
                    }
                    c == '`' && text.indexOf('`', k + 1) > k -> {
                        val end = text.indexOf('`', k + 1)
                        flush()
                        runs += Run(text.substring(k + 1, end), bold, italic, code = true)
                        k = end + 1
                    }
                    text.startsWith("**", k) && (bold || text.indexOf("**", k + 2) > 0) -> {
                        flush()
                        bold = !bold
                        k += 2
                    }
                    c == '*' && (italic || text.indexOf('*', k + 1) > 0) -> {
                        flush()
                        italic = !italic
                        k++
                    }
                    else -> {
                        buffer.append(c)
                        k++
                    }
                }
            }
            flush()
            return mergeAdjacent(runs)
        }

        private fun mergeAdjacent(runs: List<Run>): List<Run> = runs.fold(mutableListOf()) { out, run ->
            val last = out.lastOrNull()
            if (last != null && last.copy(text = "") == run.copy(text = "")) out[out.lastIndex] = last.copy(text = last.text + run.text) else out += run
            out
        }
    }

    // Braces are escaped: Android's ICU regex rejects a bare '}', even though the JVM accepts it.
    private val DIRECTIVE = Regex("""::(\w+)\{(.*)\}""")
    private val NUMBERED = Regex("""^\d+\. """)
    private val VISUAL_KEYS = setOf("algo", "input")
}
