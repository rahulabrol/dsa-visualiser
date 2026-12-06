package com.rahulabrol.dsa.visualiser.algorithms

import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.algorithms.sorting.CountingSort
import com.rahulabrol.dsa.visualiser.algorithms.sorting.InsertionSort
import com.rahulabrol.dsa.visualiser.algorithms.sorting.MergeSort
import com.rahulabrol.dsa.visualiser.algorithms.sorting.QuickSort
import com.rahulabrol.dsa.visualiser.algorithms.sorting.SelectionSort
import com.rahulabrol.dsa.visualiser.core.Algorithm
import com.rahulabrol.dsa.visualiser.core.ArrayState

typealias ArrayAlgorithm = Algorithm<List<Int>, ArrayState>

/**
 * Every visualiser the app has, by [com.rahulabrol.dsa.visualiser.core.AlgorithmInfo.id].
 * Curriculum topics and lesson `::visual` blocks refer to these ids. Register new algorithms here.
 */
object AlgorithmCatalog {
    val all: List<ArrayAlgorithm> = listOf(BubbleSort, SelectionSort, InsertionSort, MergeSort, QuickSort, CountingSort)

    private val byId = all.associateBy { it.info.id }

    operator fun get(id: String): ArrayAlgorithm? = byId[id]

    operator fun contains(id: String): Boolean = id in byId
}
