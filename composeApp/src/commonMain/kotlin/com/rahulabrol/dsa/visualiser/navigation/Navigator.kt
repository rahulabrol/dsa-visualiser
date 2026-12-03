package com.rahulabrol.dsa.visualiser.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.rahulabrol.dsa.visualiser.study.TopicStep

sealed interface Screen {
    data object Roadmap : Screen
    data object Setup : Screen
    data object Today : Screen
    data class Visualiser(val algorithmId: String) : Screen

    /** @property step the tab to open on, or `null` for the first one with work left. */
    data class Topic(val topicId: String, val step: TopicStep? = null) : Screen

    data class Lesson(val lessonId: String) : Screen

    data class Problem(val problemId: String) : Screen
}

/**
 * A small back stack. A handful of screens don't need a navigation library, and staying without one
 * keeps the APK small. Lives in a ViewModel so it survives rotation.
 */
class Navigator(start: Screen) : ViewModel() {
    val stack = mutableStateListOf(start)
    val current: Screen get() = stack.last()

    /** Direction of the last move, so transitions slide the right way. */
    var forward by mutableStateOf(true)
        private set

    val canGoBack: Boolean get() = stack.size > 1

    fun push(screen: Screen) {
        forward = true
        stack += screen
    }

    fun pop(): Boolean {
        if (!canGoBack) return false
        forward = false
        stack.removeAt(stack.lastIndex)
        return true
    }

    /** Replaces the whole stack, e.g. after a plan is created the home becomes Today. */
    fun resetTo(screen: Screen) {
        forward = true
        stack.clear()
        stack += screen
    }
}
