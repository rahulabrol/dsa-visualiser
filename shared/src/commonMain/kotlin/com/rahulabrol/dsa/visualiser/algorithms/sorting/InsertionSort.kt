package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.Algorithm
import com.rahulabrol.dsa.visualiser.core.AlgorithmInfo
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Compare
import com.rahulabrol.dsa.visualiser.core.ArrayAction.MarkSorted
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Point
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Swap
import com.rahulabrol.dsa.visualiser.core.ArrayLimits
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.core.Category
import com.rahulabrol.dsa.visualiser.core.CodeLine
import com.rahulabrol.dsa.visualiser.core.Complexity
import com.rahulabrol.dsa.visualiser.core.InputError
import com.rahulabrol.dsa.visualiser.core.Trace
import com.rahulabrol.dsa.visualiser.core.TraceBuilder

/**
 * Insertion sort, moving each new element left by swapping it with bigger neighbours.
 * Elements in the sorted part are only in order relative to each other, not in their final
 * place, so nothing is marked sorted until the end. Pseudocode (0-based line numbers):
 * ```
 * 0 for i from 1 to n - 1
 * 1   j = i
 * 2   while j > 0 and a[j - 1] > a[j]
 * 3     swap a[j - 1] and a[j]
 * 4     j = j - 1
 * 5 the whole array is sorted
 * ```
 */
object InsertionSort : Algorithm<List<Int>, ArrayState> {

    override val info = AlgorithmInfo(
        id = "insertion_sort",
        nameKey = "algo_insertion_sort",
        category = Category.SORTING,
        time = Complexity(best = "O(n)", average = "O(n²)", worst = "O(n²)"),
        space = "O(1)",
        stable = true,
        pseudocode = listOf(0, 1, 1, 2, 2, 0).mapIndexed { line, indent ->
            CodeLine("insertion_sort_code_$line", indent)
        },
    )

    override fun sampleInput() = listOf(4, 7, 2, 6, 1, 5)

    override fun validate(input: List<Int>): InputError? = ArrayLimits.validate(input)

    override fun trace(input: List<Int>): Trace<ArrayState> {
        require(validate(input) == null) { "Invalid input" }
        val a = input.toMutableList()
        val n = a.size
        val t = TraceBuilder(ArrayState(input))

        for (i in 1 until n) {
            var j = i
            t.step(Point(mapOf("i" to i, "j" to j)), line = 1, "step_insert_pick", a[j])
            while (j > 0) {
                val pointers = mapOf("i" to i, "j-1" to j - 1, "j" to j)
                t.step(Compare(j - 1, j, pointers), line = 2, "step_compare", a[j - 1], a[j])
                if (a[j - 1] <= a[j]) break
                a[j - 1] = a[j].also { a[j] = a[j - 1] }
                t.step(Swap(j - 1, j, pointers), line = 3, "step_swap", a[j], a[j - 1])
                j--
            }
        }
        if (n > 0) t.step(MarkSorted(input.indices.toSet(), emptyMap()), line = 5, "step_all_sorted")
        return t.build()
    }
}
