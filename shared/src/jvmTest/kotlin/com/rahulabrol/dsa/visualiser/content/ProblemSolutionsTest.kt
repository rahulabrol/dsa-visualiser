package com.rahulabrol.dsa.visualiser.content

import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Kotlin versions of each shipped problem's solution, line for line with the C++/Java/Python
 * in the content file. They are checked against the file's examples and against brute force,
 * so a wrong approach can't ship. Add one per problem.
 */
class ProblemSolutionsTest {
    private val random = Random(2026)

    // bubble.p1: Count the swaps
    private fun countSwaps(input: List<Int>): Long {
        val a = input.toMutableList()
        var swaps = 0L
        val n = a.size
        for (i in 0 until n - 1) {
            var swapped = false
            for (j in 0 until n - 1 - i) {
                if (a[j] > a[j + 1]) {
                    a[j] = a[j + 1].also { a[j + 1] = a[j] }
                    swaps++
                    swapped = true
                }
            }
            if (!swapped) break
        }
        return swaps
    }

    private fun inversions(a: List<Int>): Long =
        a.indices.sumOf { i -> (i + 1 until a.size).count { j -> a[i] > a[j] }.toLong() }

    @Test
    fun countSwapsMatchesExamplesAndInversions() {
        assertEquals(2L, countSwaps(listOf(3, 1, 2)))
        assertEquals(0L, countSwaps(listOf(1, 2, 3)))
        assertEquals(2L, countSwaps(listOf(2, 2, 1)))
        repeat(300) {
            val a = List(random.nextInt(1, 40)) { random.nextInt(-5, 6) }
            assertEquals(inversions(a), countSwaps(a), "a = $a")
        }
    }

    // two_pointers.p1: Pair with a given sum
    private fun pairWithSum(a: List<Int>, target: Long): List<Int> {
        var left = 0
        var right = a.size - 1
        while (left < right) {
            val sum = a[left].toLong() + a[right]
            if (sum == target) return listOf(left, right)
            if (sum < target) left++ else right--
        }
        return listOf(-1, -1)
    }

    private fun anyPair(a: List<Int>, target: Long): Boolean =
        a.indices.any { i -> (i + 1 until a.size).any { j -> a[i].toLong() + a[j] == target } }

    @Test
    fun pairWithSumMatchesExamplesAndBruteForce() {
        assertEquals(listOf(0, 4), pairWithSum(listOf(1, 3, 4, 6, 9), 10))
        assertEquals(listOf(-1, -1), pairWithSum(listOf(2, 5, 8), 4))
        assertEquals(listOf(0, 1), pairWithSum(listOf(3, 3), 6))
        // The overflow the warning is about: 2 × 10⁹ does not fit in an Int.
        assertEquals(listOf(0, 1), pairWithSum(listOf(1_000_000_000, 1_000_000_000), 2_000_000_000))
        repeat(500) {
            val a = List(random.nextInt(2, 30)) { random.nextInt(-20, 21) }.sorted()
            val target = random.nextLong(-40, 41)
            val (i, j) = pairWithSum(a, target)
            if (anyPair(a, target)) {
                assertTrue(i < j && a[i].toLong() + a[j] == target, "a = $a, target = $target, got [$i, $j]")
            } else {
                assertEquals(-1 to -1, i to j, "a = $a, target = $target")
            }
        }
    }
}
