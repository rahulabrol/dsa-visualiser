package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.Algorithm
import com.rahulabrol.dsa.visualiser.core.AlgorithmInfo
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Compare
import com.rahulabrol.dsa.visualiser.core.ArrayAction.MarkSorted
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
 * Bubble sort with early exit. Pseudocode (0-based line numbers):
 * ```
 * 0 for i from 0 to n - 2
 * 1   swapped = false
 * 2   for j from 0 to n - 2 - i
 * 3     if a[j] > a[j + 1]
 * 4       swap a[j] and a[j + 1]; swapped = true
 * 5   a[n - 1 - i] is now in place
 * 6   if not swapped: stop, the rest is sorted
 * ```
 */
object BubbleSort : Algorithm<List<Int>, ArrayState> {

    override val info = AlgorithmInfo(
        id = "bubble_sort",
        nameKey = "algo_bubble_sort",
        category = Category.SORTING,
        time = Complexity(best = "O(n)", average = "O(n²)", worst = "O(n²)"),
        space = "O(1)",
        stable = true,
        pseudocode = listOf(0, 1, 1, 2, 3, 1, 1).mapIndexed { line, indent ->
            CodeLine("bubble_sort_code_$line", indent)
        },
    )

    override fun sampleInput() = listOf(5, 1, 4, 2, 8, 3)

    override fun validate(input: List<Int>): InputError? = ArrayLimits.validate(input)

    override fun trace(input: List<Int>): Trace<ArrayState> {
        require(validate(input) == null) { "Invalid input" }
        val a = input.toMutableList()
        val n = a.size
        val t = TraceBuilder(ArrayState(input))

        for (i in 0 until n - 1) {
            var swapped = false
            for (j in 0 until n - 1 - i) {
                val pointers = mapOf("j" to j, "j+1" to j + 1)
                t.step(Compare(j, j + 1, pointers), line = 3, "step_compare", a[j], a[j + 1])
                if (a[j] > a[j + 1]) {
                    a[j] = a[j + 1].also { a[j + 1] = a[j] }
                    swapped = true
                    t.step(Swap(j, j + 1, pointers), line = 4, "step_swap", a[j + 1], a[j])
                }
            }
            t.step(MarkSorted(setOf(n - 1 - i), NO_POINTERS), line = 5, "step_in_place", a[n - 1 - i])
            if (!swapped) {
                t.step(MarkSorted((0 until n - 1 - i).toSet(), NO_POINTERS), line = 6, "step_no_swaps")
                return t.build()
            }
        }
        if (n > 0) t.step(MarkSorted(setOf(0), NO_POINTERS), line = 5, "step_in_place", a[0])
        return t.build()
    }

    private val NO_POINTERS = emptyMap<String, Int>()
}
