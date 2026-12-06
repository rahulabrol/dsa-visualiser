package com.rahulabrol.dsa.visualiser.study

/**
 * How a learner rated their attempt at a problem. Any rating marks the problem done for the
 * plan; spaced repetition (later) brings back the ones that weren't solved cleanly.
 */
enum class Rating {
    SOLVED,
    SOLVED_WITH_HINTS,
    NOT_SOLVED,
    ;

    /** Whether the problem should come back on a revision day. */
    val needsRevision: Boolean get() = this != SOLVED
}
