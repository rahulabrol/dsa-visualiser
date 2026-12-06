package com.rahulabrol.dsa.visualiser.study

import com.rahulabrol.dsa.visualiser.study.LessonKind.PRACTICE
import com.rahulabrol.dsa.visualiser.study.LessonKind.PROBLEM
import com.rahulabrol.dsa.visualiser.study.LessonKind.THEORY
import com.rahulabrol.dsa.visualiser.study.LessonKind.VISUAL
import com.rahulabrol.dsa.visualiser.study.Tier.ADVANCED
import com.rahulabrol.dsa.visualiser.study.Tier.CORE
import com.rahulabrol.dsa.visualiser.study.Tier.EXTRA
import com.rahulabrol.dsa.visualiser.study.Tier.STANDARD

/**
 * The course, as planned in docs/STUDY_PLAN.md.
 *
 * Lessons are placeholders with realistic time estimates until each topic's content is written:
 * a topic gets theory, a visualiser, a practice check, and problems for its own tier and every
 * higher tier. When real content replaces a placeholder, keep its lesson id (saved progress
 * refers to it) or bump [VERSION] so stored plans are rebuilt.
 */
object DsaCurriculum {
    const val VERSION = 1

    internal fun topic(id: String, tier: Tier, vararg prerequisites: String, visualiser: String? = null): Topic {
        val problems = mutableListOf<Lesson>()
        var priority = 100
        fun add(problemTier: Tier, vararg minutes: Int) = minutes.forEach {
            problems += Lesson("$id.p${problems.size + 1}", PROBLEM, it, problemTier, priority--)
        }
        if (tier <= CORE) add(CORE, 20, 25, 35)
        if (tier <= STANDARD) add(STANDARD, 30, 35, 40)
        if (tier <= ADVANCED) add(ADVANCED, 45, 45)
        add(EXTRA, 50, 50)
        return Topic(
            id = id,
            titleKey = "topic_$id",
            tier = tier,
            prerequisites = prerequisites.toList(),
            visualiser = visualiser,
            lessons = listOf(
                Lesson("$id.theory", THEORY, 15, tier),
                Lesson("$id.visual", VISUAL, 10, tier),
                Lesson("$id.practice", PRACTICE, 10, tier),
            ) + problems,
        )
    }

    internal fun unit(id: String, vararg topics: Topic) = StudyUnit(id, "unit_$id", topics.toList())

    val curriculum = Curriculum(
        listOf(
            unit("foundations", topic("course", CORE), topic("bigo", CORE), topic("recursion", CORE), topic("maths", STANDARD)),
            unit(
                "arrays",
                topic("array_basics", CORE, "bigo"), topic("array_ops", CORE, "array_basics"),
                topic("prefix_sums", CORE, "array_ops"), topic("two_pointers", CORE, "array_ops"),
                topic("sliding_window", CORE, "two_pointers"), topic("kadane", STANDARD, "prefix_sums"),
                topic("matrices", STANDARD, "array_ops"), topic("difference_arrays", ADVANCED, "prefix_sums"),
            ),
            unit(
                "searching",
                topic("linear_search", CORE, "array_basics"), topic("binary_search", CORE, "linear_search"),
                topic("bs_on_answer", STANDARD, "binary_search"), topic("rotated_search", STANDARD, "binary_search"),
            ),
            unit(
                "sorting",
                topic("bubble", CORE, visualiser = "bubble_sort"), topic("selection", CORE, visualiser = "selection_sort"),
                topic("insertion", CORE, visualiser = "insertion_sort"),
                topic("merge", CORE, "recursion", visualiser = "merge_sort"),
                topic("quick", CORE, "recursion", visualiser = "quick_sort"), topic("counting", STANDARD, visualiser = "counting_sort"),
            ),
            unit(
                "strings",
                topic("string_basics", CORE), topic("palindromes", CORE, "two_pointers"), topic("frequency", CORE),
                topic("naive_match", STANDARD), topic("kmp", ADVANCED, "naive_match"), topic("rabin_karp", EXTRA, "naive_match"),
            ),
            unit("hashing", topic("hash_maps", CORE), topic("collisions", STANDARD, "hash_maps"), topic("hash_patterns", CORE, "hash_maps")),
            unit(
                "linked_lists",
                topic("singly", CORE), topic("doubly", STANDARD, "singly"), topic("reverse_list", CORE, "singly"),
                topic("fast_slow", CORE, "singly"), topic("merge_lists", STANDARD, "singly"),
            ),
            unit(
                "stacks_queues",
                topic("stack", CORE), topic("queue", CORE), topic("deque", STANDARD, "queue"),
                topic("monotonic_stack", STANDARD, "stack"), topic("monotonic_queue", ADVANCED, "deque"),
            ),
            unit(
                "backtracking",
                topic("recursion_tree", CORE, "recursion"), topic("subsets", STANDARD, "recursion_tree"),
                topic("n_queens", ADVANCED, "subsets"), topic("sudoku", EXTRA, "subsets"),
            ),
            unit(
                "trees",
                topic("binary_trees", CORE, "recursion"), topic("bst", CORE, "binary_trees"),
                topic("tree_metrics", STANDARD, "binary_trees"), topic("avl", EXTRA, "bst"),
            ),
            unit("heaps", topic("heap", CORE, "binary_trees"), topic("top_k", STANDARD, "heap"), topic("median_stream", ADVANCED, "heap")),
            unit(
                "graphs",
                topic("graph_repr", CORE), topic("bfs", CORE, "graph_repr", "queue"), topic("dfs", CORE, "graph_repr", "stack"),
                topic("topo_sort", STANDARD, "dfs"), topic("dijkstra", STANDARD, "bfs", "heap"), topic("union_find", STANDARD, "graph_repr"),
                topic("mst", ADVANCED, "union_find"), topic("bellman_floyd", EXTRA, "dijkstra"),
            ),
            unit("greedy", topic("intervals", STANDARD, "merge"), topic("huffman", EXTRA, "heap")),
            unit(
                "dp",
                topic("dp_1d", CORE, "recursion"), topic("dp_2d", STANDARD, "dp_1d"), topic("knapsack", STANDARD, "dp_1d"),
                topic("lcs_edit", ADVANCED, "dp_2d"), topic("dp_trees_bitmask", EXTRA, "dp_2d"),
            ),
            unit("advanced", topic("bits", STANDARD), topic("tries", ADVANCED, "string_basics"), topic("segment_tree", EXTRA, "recursion")),
        ),
    )
}
