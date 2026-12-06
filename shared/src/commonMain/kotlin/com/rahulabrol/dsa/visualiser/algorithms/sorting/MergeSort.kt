package com.rahulabrol.dsa.visualiser.algorithms.sorting

import com.rahulabrol.dsa.visualiser.core.Algorithm
import com.rahulabrol.dsa.visualiser.core.AlgorithmInfo
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Compare
import com.rahulabrol.dsa.visualiser.core.ArrayAction.MarkSorted
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Move
import com.rahulabrol.dsa.visualiser.core.ArrayAction.Point
import com.rahulabrol.dsa.visualiser.core.ArrayLimits
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.core.Category
import com.rahulabrol.dsa.visualiser.core.CodeLine
import com.rahulabrol.dsa.visualiser.core.Complexity
import com.rahulabrol.dsa.visualiser.core.InputError
import com.rahulabrol.dsa.visualiser.core.Trace
import com.rahulabrol.dsa.visualiser.core.TraceBuilder

/**
 * Top-down merge sort. The merge copies the range to a buffer and writes the smaller head back
 * each time. On screen, the range always reads "merged so far, rest of left half, rest of right
 * half": taking from the left leaves the element where it is, taking from the right is a
 * [Move] in front of the left half's head. Pseudocode (0-based line numbers):
 * ```
 * 0 mergeSort(lo, hi)
 * 1   if lo >= hi: return
 * 2   mid = (lo + hi) / 2
 * 3   mergeSort(lo, mid)
 * 4   mergeSort(mid + 1, hi)
 * 5   merge: i = start of left half, j = start of right half
 * 6   while both halves have elements
 * 7     if left[i] <= right[j]: left[i] stays, i++
 * 8     else: move right[j] in front of left[i], j++
 * 9   the rest of the other half is already in order
 * ```
 */
object MergeSort : Algorithm<List<Int>, ArrayState> {

    override val info = AlgorithmInfo(
        id = "merge_sort",
        nameKey = "algo_merge_sort",
        category = Category.SORTING,
        time = Complexity(best = "O(n log n)", average = "O(n log n)", worst = "O(n log n)"),
        space = "O(n)",
        stable = true,
        pseudocode = listOf(0, 1, 1, 1, 1, 1, 1, 2, 2, 1).mapIndexed { line, indent ->
            CodeLine("merge_sort_code_$line", indent)
        },
    )

    override fun sampleInput() = listOf(5, 2, 7, 1, 6, 3, 8, 4)

    override fun validate(input: List<Int>): InputError? = ArrayLimits.validate(input)

    override fun trace(input: List<Int>): Trace<ArrayState> {
        require(validate(input) == null) { "Invalid input" }
        val a = input.toMutableList()
        val t = TraceBuilder(ArrayState(input))
        if (a.isNotEmpty()) {
            sort(a, 0, a.lastIndex, t)
            t.step(MarkSorted(a.indices.toSet(), emptyMap()), line = 0, "step_all_sorted")
        }
        return t.build()
    }

    private fun sort(a: MutableList<Int>, lo: Int, hi: Int, t: TraceBuilder<ArrayState>) {
        if (lo >= hi) return
        val mid = (lo + hi) / 2
        sort(a, lo, mid, t)
        sort(a, mid + 1, hi, t)
        merge(a, lo, mid, hi, t)
    }

    private fun merge(a: MutableList<Int>, lo: Int, mid: Int, hi: Int, t: TraceBuilder<ArrayState>) {
        val buffer = a.subList(lo, hi + 1).toList()
        var i = lo // next of the left half, in a[lo..mid] as it was before the merge
        var j = mid + 1 // next of the right half; also where it is on screen
        var k = lo // next place to write; on screen, the left half's head is here
        t.step(Point(mapOf("i" to k, "j" to j)), line = 5, "step_merge_start", lo, mid, mid + 1, hi)
        while (i <= mid && j <= hi) {
            val left = buffer[i - lo]
            val right = buffer[j - lo]
            if (left <= right) {
                t.step(Compare(k, j, mapOf("i" to k, "j" to j)), line = 7, "step_merge_keep", left, right)
                a[k++] = left
                i++
            } else {
                t.step(Compare(k, j, mapOf("i" to k, "j" to j)), line = 6, "step_compare", left, right)
                a[k++] = right
                t.step(Move(j, k - 1, mapOf("i" to k, "j" to j + 1)), line = 8, "step_merge_move", right, left)
                j++
            }
        }
        while (i <= mid) a[k++] = buffer[i++ - lo]
        while (j <= hi) a[k++] = buffer[j++ - lo]
        t.step(Point(emptyMap()), line = 9, "step_merge_rest")
    }
}
