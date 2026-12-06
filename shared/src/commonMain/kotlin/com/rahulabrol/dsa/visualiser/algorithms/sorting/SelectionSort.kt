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
 * Selection sort. Pseudocode (0-based line numbers):
 * ```
 * 0 for i from 0 to n - 2
 * 1   min = i
 * 2   for j from i + 1 to n - 1
 * 3     if a[j] < a[min]
 * 4       min = j
 * 5   swap a[i] and a[min]
 * 6   a[i] is now in place
 * ```
 */
object SelectionSort : Algorithm<List<Int>, ArrayState> {

    override val info = AlgorithmInfo(
        id = "selection_sort",
        nameKey = "algo_selection_sort",
        category = Category.SORTING,
        time = Complexity(best = "O(n²)", average = "O(n²)", worst = "O(n²)"),
        space = "O(1)",
        stable = false,
        pseudocode = listOf(0, 1, 1, 2, 3, 1, 1).mapIndexed { line, indent ->
            CodeLine("selection_sort_code_$line", indent)
        },
    )

    override fun sampleInput() = listOf(6, 3, 8, 1, 5, 2)

    override fun validate(input: List<Int>): InputError? = ArrayLimits.validate(input)

    override fun trace(input: List<Int>): Trace<ArrayState> {
        require(validate(input) == null) { "Invalid input" }
        val a = input.toMutableList()
        val n = a.size
        val t = TraceBuilder(ArrayState(input))

        for (i in 0 until n - 1) {
            var min = i
            t.step(Point(mapOf("i" to i, "min" to min)), line = 1, "step_selection_start", a[i])
            for (j in i + 1 until n) {
                t.step(Compare(j, min, mapOf("i" to i, "min" to min, "j" to j)), line = 3, "step_compare", a[j], a[min])
                if (a[j] < a[min]) {
                    min = j
                    t.step(Point(mapOf("i" to i, "min" to min, "j" to j)), line = 4, "step_new_min", a[min])
                }
            }
            if (min != i) {
                a[i] = a[min].also { a[min] = a[i] }
                t.step(Swap(i, min, mapOf("i" to i, "min" to min)), line = 5, "step_swap_min", a[i])
            }
            t.step(MarkSorted(setOf(i), NO_POINTERS), line = 6, "step_in_place", a[i])
        }
        if (n > 0) t.step(MarkSorted(setOf(n - 1), NO_POINTERS), line = 6, "step_in_place", a[n - 1])
        return t.build()
    }

    private val NO_POINTERS = emptyMap<String, Int>()
}
