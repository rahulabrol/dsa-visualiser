package com.rahulabrol.dsa.visualiser.lesson

import com.rahulabrol.dsa.visualiser.data.InMemoryLessonContent
import com.rahulabrol.dsa.visualiser.data.LessonContent
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class LessonViewModelTest {
    private val content = InMemoryLessonContent(
        mapOf(
            "bubble.theory" to "# Bubble sort\nOne\n---\nTwo",
            "empty.theory" to "",
        ),
    )

    @BeforeTest
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun loadsALesson() {
        val state = assertIs<LessonUiState.Ready>(LessonViewModel("bubble.theory", content, "en").state.value)
        assertEquals("Bubble sort", state.doc.title)
        assertEquals(2, state.doc.cards.size)
    }

    @Test
    fun aBrokenSourceIsAFailureNotComingSoon() {
        val broken = object : LessonContent {
            override suspend fun available() = setOf("x")
            override suspend fun lesson(id: String, language: String) = error("boom")
            override suspend fun problem(id: String, language: String) = error("boom")
        }
        assertEquals(LessonUiState.Failed, LessonViewModel("x", broken, "en").state.value)
    }

    @Test
    fun missingOrEmptyLessonsSaySo() {
        assertEquals(LessonUiState.Missing, LessonViewModel("nope", content, "en").state.value)
        assertEquals(LessonUiState.Missing, LessonViewModel("empty.theory", content, "en").state.value)
    }
}
