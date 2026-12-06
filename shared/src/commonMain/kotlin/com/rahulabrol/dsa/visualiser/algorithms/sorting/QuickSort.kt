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
 * Quick sort with Lomuto partitioning (the last element is the pivot). `i` is where the next
 * element smaller than the pivot goes. Pseudocode (0-based line numbers):
 * ```
 * 0 quickSort(lo, hi)
 * 1   if lo >= hi: a[lo] is in place (if any); return
 * 2   pivot = a[hi]; i = lo
 * 3   for j from lo to hi - 1
 * 4     if a[j] < pivot
 * 5       swap a[i] and a[j]; i = i + 1
 * 6   swap a[i] and a[hi]
 * 7   the pivot a[i] is now in place
 * 8   quickSort(lo, i - 1); quickSort(i + 1, hi)
 * ```
 */
object QuickSort : Algorithm<List<Int>, ArrayState> {

    override val info = AlgorithmInfo(
        id = "quick_sort",
        nameKey = "algo_quick_sort",
        category = Category.SORTING,
        time = Complexity(best = "O(n log n)", average = "O(n log n)", worst = "O(n²)"),
        space = "O(log n)",
        stable = false,
        pseudocode = listOf(0, 1, 1, 1, 2, 3, 1, 1, 1).mapIndexed { line, indent ->
            CodeLine("quick_sort_code_$line", indent)
        },
    )

    override fun sampleInput() = listOf(6, 2, 8, 3, 7, 1, 5)

    override fun validate(input: List<Int>): InputError? = ArrayLimits.validate(input)

    override fun trace(input: List<Int>): Trace<ArrayState> {
        require(validate(input) == null) { "Invalid input" }
        val a = input.toMutableList()
        val t = TraceBuilder(ArrayState(input))
        sort(a, 0, a.lastIndex, t)
        return t.build()
    }

    private fun sort(a: MutableList<Int>, lo: Int, hi: Int, t: TraceBuilder<ArrayState>) {
        if (lo > hi) return
        if (lo == hi) {
            t.step(MarkSorted(setOf(lo), emptyMap()), line = 1, "step_in_place", a[lo])
            return
        }
        val pivot = a[hi]
        var i = lo
        t.step(Point(mapOf("pivot" to hi, "i" to i)), line = 2, "step_pivot", pivot)
        for (j in lo until hi) {
            val pointers = mapOf("pivot" to hi, "i" to i, "j" to j)
            t.step(Compare(j, hi, pointers), line = 4, "step_compare", a[j], pivot)
            if (a[j] < pivot) {
                if (i == j) {
                    t.step(Point(mapOf("pivot" to hi, "i" to i + 1, "j" to j)), line = 5, "step_pivot_left_already", a[j])
                } else {
                    a[i] = a[j].also { a[j] = a[i] }
                    t.step(Swap(i, j, mapOf("pivot" to hi, "i" to i + 1, "j" to j)), line = 5, "step_pivot_left", a[i])
                }
                i++
            }
        }
        if (i != hi) {
            a[i] = a[hi].also { a[hi] = a[i] }
            t.step(Swap(i, hi, mapOf("pivot" to i)), line = 6, "step_pivot_place", pivot)
        }
        t.step(MarkSorted(setOf(i), emptyMap()), line = 7, "step_in_place", pivot)
        sort(a, lo, i - 1, t)
        sort(a, i + 1, hi, t)
    }
}
