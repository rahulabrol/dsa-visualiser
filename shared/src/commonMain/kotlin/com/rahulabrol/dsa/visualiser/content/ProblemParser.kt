package com.rahulabrol.dsa.visualiser.content

/**
 * Reads a problem file: the lesson format split into sections by directive lines.
 *
 * ```
 * # Pair with a given sum
 * ::problem{difficulty=easy}
 * ::statement            any lesson blocks (paragraphs, lists, code, ::visual, ...)
 * ::example              one or more, each its own section
 * ::constraints          optional
 * ::hint                 one or more, shown one at a time in order
 * ::approach
 * ::solution{lang=cpp}   one fenced code block; one section per language
 * ::complexity{time=O(n) space=O(1)}
 * ```
 * Like [LessonParser] it never throws: it returns what it read and lists every problem.
 */
object ProblemParser {

    fun parse(text: String): ProblemParseResult {
        val lines = LessonParser.lines(text)
        val issues = mutableListOf<ParseIssue>()
        fun issue(line: Int, message: String) {
            issues += ParseIssue(line + 1, message)
        }

        var start = lines.indexOfFirst { it.isNotBlank() }.coerceAtLeast(0)
        val title = lines.getOrNull(start)?.takeIf { it.startsWith("# ") }?.removePrefix("# ")?.trim()
        if (title == null) issue(start, "a problem must start with a '# Title' line") else start++

        // Split into sections at directive lines.
        data class Section(val name: String, val attributes: Map<String, String>, val line: Int, val body: List<String>)
        val sections = mutableListOf<Section>()
        var current: Section? = null
        val body = mutableListOf<String>()
        fun close() {
            current?.let { sections += it.copy(body = body.toList()) }
            body.clear()
        }
        for (index in start until lines.size) {
            val match = SECTION.matchEntire(lines[index].trim())
            if (match != null) {
                close()
                current = Section(match.groupValues[1], attributes(match.groupValues[2], index, ::issue), index, emptyList())
            } else if (current == null) {
                if (lines[index].isNotBlank()) issue(index, "text before the first section")
            } else {
                body += lines[index]
            }
        }
        close()

        fun blocks(section: Section): List<Block> = LessonParser.parseBlocks(section.body, section.line + 1, issues)
        fun all(name: String) = sections.filter { it.name == name }
        fun single(name: String, required: Boolean = true): Section? {
            val found = all(name)
            if (found.size > 1) issue(found[1].line, "only one ::$name section is allowed")
            if (found.isEmpty() && required) issue(lines.lastIndex.coerceAtLeast(0), "missing ::$name section")
            return found.firstOrNull()
        }

        val header = single("problem")
        val rawDifficulty = header?.attributes?.get("difficulty")
        val parsedDifficulty = Difficulty.entries.firstOrNull { it.name.equals(rawDifficulty, ignoreCase = true) }
        if (header != null && parsedDifficulty == null) issue(header.line, "::problem needs difficulty=easy, medium or hard")
        val difficulty = parsedDifficulty ?: Difficulty.EASY
        header?.let { if (it.body.any(String::isNotBlank)) issue(it.line, "::problem takes no text") }

        val statement = single("statement")?.let(::blocks).orEmpty()
        val examples = all("example").map(::blocks)
        if (examples.isEmpty()) issue(lines.lastIndex.coerceAtLeast(0), "add at least one ::example")
        val constraints = single("constraints", required = false)?.let(::blocks).orEmpty()
        val hints = all("hint").map(::blocks)
        if (hints.isEmpty()) issue(lines.lastIndex.coerceAtLeast(0), "add at least one ::hint")
        val approach = single("approach")?.let(::blocks).orEmpty()

        val solutions = all("solution").mapNotNull { section ->
            val language = section.attributes["lang"]
            val code = blocks(section)
            when {
                language.isNullOrEmpty() -> null.also { issue(section.line, "::solution needs lang=") }
                code.size != 1 || code[0] !is Block.Code -> null.also { issue(section.line, "a solution is exactly one code block") }
                else -> Solution(language, (code[0] as Block.Code).text)
            }
        }
        solutions.groupBy { it.language }.filterValues { it.size > 1 }.keys.forEach { language ->
            issue(all("solution").last { it.attributes["lang"] == language }.line, "two solutions in '$language'")
        }
        if (all("solution").isEmpty()) issue(lines.lastIndex.coerceAtLeast(0), "add at least one ::solution")

        val complexity = single("complexity")
        complexity?.let { if (it.body.any(String::isNotBlank)) issue(it.line, "::complexity takes no text") }
        val time = complexity?.attributes?.get("time").orEmpty()
        val space = complexity?.attributes?.get("space").orEmpty()
        if (complexity != null && (time.isEmpty() || space.isEmpty())) issue(complexity.line, "::complexity needs time= and space=")

        listOf(statement, approach).zip(listOf("statement", "approach")).forEach { (content, name) ->
            all(name).firstOrNull()?.let { if (content.isEmpty()) issue(it.line, "empty ::$name") }
        }
        examples.zip(all("example")).forEach { (content, section) -> if (content.isEmpty()) issue(section.line, "empty ::example") }
        hints.zip(all("hint")).forEach { (content, section) -> if (content.isEmpty()) issue(section.line, "empty ::hint") }

        val doc = ProblemDoc(
            title = title.orEmpty(),
            difficulty = difficulty,
            statement = statement,
            examples = examples,
            constraints = constraints,
            hints = hints,
            approach = approach,
            solutions = solutions.distinctBy { it.language },
            time = time,
            space = space,
        )
        return ProblemParseResult(doc, issues.sortedBy { it.line })
    }

    /** `key=value` pairs separated by spaces; values may not contain spaces. */
    private fun attributes(raw: String, line: Int, issue: (Int, String) -> Unit): Map<String, String> =
        raw.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }.associate { pair ->
            if ("=" !in pair) issue(line, "attribute '$pair' needs a value")
            pair.substringBefore("=") to pair.substringAfter("=", "")
        }

    // Braces escaped for Android's ICU regex (see LessonParser).
    private val SECTION = Regex("""::(problem|statement|example|constraints|hint|approach|solution|complexity)(?:\{(.*)\})?""")
}
