package com.rahulabrol.dsa.visualiser.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.rahulabrol.dsa.visualiser.study.TopicStep

sealed interface Screen {
    // Tabs: the roots of the app, shown with the bottom bar.
    data object Today : Screen
    data object Roadmap : Screen
    data object Progress : Screen

    /** First launch only: what the app is, then plan setup or a look around. No bottom bar. */
    data object Welcome : Screen

    data object Setup : Screen

    /** One roadmap's units and topics, opened from the Roadmap tab's list. */
    data class CourseRoadmap(val roadmapId: String) : Screen
    data class Visualiser(val algorithmId: String) : Screen

    /** @property step the tab to open on, or `null` for the first one with work left. */
    data class Topic(val topicId: String, val step: TopicStep? = null) : Screen

    data class Lesson(val lessonId: String) : Screen

    data class Problem(val problemId: String) : Screen

    val isTab: Boolean get() = this == Today || this == Roadmap || this == Progress

    companion object {
        /**
         * In bottom-bar order. A getter, not a stored list: a stored one is built while `Today`
         * itself is still initialising (the JVM initialises this interface first), and would hold
         * `null` in its place.
         */
        val Tabs: List<Screen> get() = listOf(Today, Roadmap, Progress)
    }
}

/** How the last change happened, so the transition can match it. */
enum class Move { PUSH, POP, SWITCH }

/**
 * A small back stack. A handful of screens don't need a navigation library, and staying without one
 * keeps the APK small. Lives in a ViewModel so it survives rotation.
 *
 * The stack starts at a tab (or, on first launch, at [Screen.Welcome]). Back from any other root
 * goes to Today, as in most apps with a bottom bar; back from Today leaves the app.
 */
class Navigator(start: Screen = Screen.Today) : ViewModel() {
    val stack = mutableStateListOf(start)
    val current: Screen get() = stack.last()

    var lastMove by mutableStateOf(Move.SWITCH)
        private set

    /** Where back goes, or `null` if back leaves the app. */
    val previous: Screen?
        get() = when {
            stack.size > 1 -> stack[stack.size - 2]
            current != Screen.Today -> Screen.Today
            else -> null
        }

    val canGoBack: Boolean get() = previous != null

    /** The tab whose stack this is; highlighted in the bottom bar. */
    val tab: Screen get() = stack.first()

    fun push(screen: Screen) {
        lastMove = Move.PUSH
        stack += screen
    }

    fun pop(): Boolean {
        val target = previous ?: return false
        lastMove = Move.POP
        if (stack.size > 1) stack.removeAt(stack.lastIndex) else resetStack(target)
        return true
    }

    /** Shows a tab with its own fresh stack. */
    fun switchTab(tab: Screen) {
        require(tab.isTab) { "$tab is not a tab" }
        lastMove = Move.SWITCH
        resetStack(tab)
    }

    private fun resetStack(screen: Screen) {
        stack.clear()
        stack += screen
    }
}
