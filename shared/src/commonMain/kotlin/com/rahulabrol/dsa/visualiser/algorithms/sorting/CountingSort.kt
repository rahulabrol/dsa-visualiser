package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.Algorithm
import com.rahulabrol.dsa.visualiser.core.AlgorithmInfo
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Count
import com.rahulabrol.dsa.visualiser.core.ArrayAction.MarkSorted
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Place
import com.rahulabrol.dsa.visualiser.core.ArrayAction.ShowCounts
import com.rahulabrol.dsa.visualiser.core.ArrayLimits
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.core.Category
import com.rahulabrol.dsa.visualiser.core.CodeLine
import com.rahulabrol.dsa.visualiser.core.Complexity
import com.rahulabrol.dsa.visualiser.core.InputError
import com.rahulabrol.dsa.visualiser.core.Trace
import com.rahulabrol.dsa.visualiser.core.TraceBuilder

/**
 * Counting sort for small whole numbers (0 to [MAX]). It never compares two elements: it counts
 * how many of each value there are, then lays the values out in order. Each element is placed
 * from its bucket, leftmost first, so equal values keep their order (stable). The `count` array
 * is shown under the bars. Pseudocode (0-based line numbers):
 * ```
 * 0 count = [0, 0, ..., 0] (one per value 0..k)
 * 1 for each x in a
 * 2   count[x] = count[x] + 1
 * 3 pos = 0
 * 4 for v from 0 to k
 * 5   while count[v] > 0
 * 6     put the next v at pos; count[v]--; pos++
 * 7 a is sorted
 * ```
 */
object CountingSort : Algorithm<List<Int>, ArrayState> {

    /** Largest value accepted: ten buckets fit on a phone screen. */
    const val MAX = 9

    override val info = AlgorithmInfo(
        id = "counting_sort",
        nameKey = "algo_counting_sort",
        category = Category.SORTING,
        time = Complexity(best = "O(n + k)", average = "O(n + k)", worst = "O(n + k)"),
        space = "O(n + k)",
        stable = true,
        pseudocode = listOf(0, 0, 1, 0, 0, 1, 2, 0).mapIndexed { line, indent ->
            CodeLine("counting_sort_code_$line", indent)
        },
        values = 0..MAX,
    )

    override fun sampleInput() = listOf(4, 1, 3, 4, 0, 2, 1, 4)

    override fun validate(input: List<Int>): InputError? = ArrayLimits.validate(input, info.values)

    override fun trace(input: List<Int>): Trace<ArrayState> {
        require(validate(input) == null) { "Invalid input" }
        val t = TraceBuilder(ArrayState(input))
        if (input.isEmpty()) return t.build()
        val k = MAX
        val count = IntArray(k + 1)
        t.step(ShowCounts(k + 1), line = 0, "step_counts_start", k)

        input.forEachIndexed { i, x ->
            count[x]++
            t.step(Count(i, x, mapOf("x" to i)), line = 2, "step_count", x, count[x])
        }

        // On screen the unplaced elements keep their order after `pos`, so the next v is the
        // first one at or after pos.
        val a = input.toMutableList()
        var pos = 0
        for (v in 0..k) {
            while (count[v] > 0) {
                val from = (pos until a.size).first { a[it] == v }
                a.add(pos, a.removeAt(from))
                count[v]--
                t.step(Place(from, pos, v, mapOf("pos" to pos + 1)), line = 6, "step_place", v, pos)
                pos++
            }
        }
        t.step(MarkSorted(input.indices.toSet(), emptyMap()), line = 7, "step_all_sorted")
        return t.build()
    }
}
