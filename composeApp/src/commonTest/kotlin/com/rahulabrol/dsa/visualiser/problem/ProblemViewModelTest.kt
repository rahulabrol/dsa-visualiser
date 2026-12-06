package com.rahulabrol.dsa.visualiser.problem

import com.rahulabrol.dsa.visualiser.data.InMemoryLessonContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProblemViewModelTest {
    private val problem = """
        # Sum
        ::problem{difficulty=medium}
        ::statement
        Add.
        ::example
        1 + 1 = 2
        ::hint
        First.
        ::hint
        Second.
        ::approach
        Add them.
        ::solution{lang=cpp}
        ```
        a + b
        ```
        ::complexity{time=O(1) space=O(1)}
    """.trimIndent()

    private val content = InMemoryLessonContent(mapOf("sum.p1" to problem))

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    private fun ready(vm: ProblemViewModel) = assertIs<ProblemUiState.Ready>(vm.state.value)

    @Test
    fun hintsAreRevealedOneAtATimeAndStopAtTheLast() {
        val vm = ProblemViewModel("sum.p1", content, "en")
        assertEquals(0, ready(vm).hintsShown)
        assertFalse(ready(vm).usedHelp)
        vm.showNextHint()
        assertEquals(1, ready(vm).hintsShown)
        assertTrue(ready(vm).usedHelp)
        vm.showNextHint()
        vm.showNextHint()
        assertEquals(2, ready(vm).hintsShown)
        assertFalse(ready(vm).moreHints)
    }

    @Test
    fun approachAndSolutionAreSeparateReveals() {
        val vm = ProblemViewModel("sum.p1", content, "en")
        vm.showApproach()
        assertTrue(ready(vm).approachShown)
        assertFalse(ready(vm).solutionShown)
        vm.showSolution()
        assertTrue(ready(vm).solutionShown)
        assertEquals(0, ready(vm).hintsShown, "revealing the answer doesn't touch hints")
    }

    @Test
    fun missingProblem() {
        assertEquals(ProblemUiState.Missing, ProblemViewModel("nope", content, "en").state.value)
    }
}
