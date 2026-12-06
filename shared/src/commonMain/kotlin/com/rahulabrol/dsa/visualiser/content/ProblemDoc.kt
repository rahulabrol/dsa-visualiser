package com.rahulabrol.dsa.visualiser.content

enum class Difficulty { EASY, MEDIUM, HARD }

/** A solution in one language. Code is shown exactly as written and is never translated. */
data class Solution(val language: String, val code: String)

/**
 * A coding problem, as the problem screen shows it. Content is revealed in stages: statement,
 * examples and constraints first, then hints one at a time, then the approach, then solutions.
 *
 * @property time / [space] complexity of the explained approach, e.g. `O(n)`.
 */
data class ProblemDoc(
    val title: String,
    val difficulty: Difficulty,
    val statement: List<Block>,
    val examples: List<List<Block>>,
    val constraints: List<Block>,
    val hints: List<List<Block>>,
    val approach: List<Block>,
    val solutions: List<Solution>,
    val time: String,
    val space: String,
) {
    val visuals: List<Block.Visual>
        get() = (statement + examples.flatten() + constraints + hints.flatten() + approach)
            .flatMap { it.flatten() }
            .filterIsInstance<Block.Visual>()

    fun solution(language: String): Solution? = solutions.firstOrNull { it.language == language }

    companion object {
        /**
         * Languages every problem provides, in tab order (docs/STUDY_PLAN.md §9). Ids match the
         * code fence names; labels are in string resources (`language_<id>`).
         */
        val LANGUAGES = listOf("cpp", "java", "python")
    }
}

data class ProblemParseResult(val doc: ProblemDoc, val issues: List<ParseIssue>)
