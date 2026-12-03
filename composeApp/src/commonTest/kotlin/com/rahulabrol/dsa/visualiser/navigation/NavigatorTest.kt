package com.rahulabrol.dsa.visualiser.navigation

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class NavigatorTest {
    @Test
    fun tabsAreAllPresent() {
        // Touch a tab object first, as the app does, then read the list.
        val today = Screen.Today
        assertEquals(listOf<Screen>(today, Screen.Roadmap, Screen.Progress), Screen.Tabs)
        assertTrue(Screen.Tabs.all { it.isTab })
        assertFalse(Screen.Setup.isTab)
    }

    @Test
    fun pushAndPopWithinATab() {
        val nav = Navigator(Screen.Roadmap)
        nav.push(Screen.Topic("bubble"))
        assertEquals(Screen.Roadmap, nav.tab)
        assertEquals(Screen.Roadmap, nav.previous)
        assertTrue(nav.pop())
        assertEquals(Move.POP, nav.lastMove)
        assertEquals(Screen.Roadmap, nav.current)
    }

    @Test
    fun backFromAnotherTabGoesToTodayThenLeaves() {
        val nav = Navigator(Screen.Today)
        nav.switchTab(Screen.Progress)
        assertEquals(Screen.Today, nav.previous)
        assertTrue(nav.pop())
        assertEquals(Screen.Today, nav.current)
        assertNull(nav.previous)
        assertFalse(nav.pop())
    }

    @Test
    fun switchingTabsStartsAFreshStack() {
        val nav = Navigator(Screen.Today)
        nav.push(Screen.Problem("bubble.p1"))
        nav.switchTab(Screen.Today)
        assertEquals(listOf<Screen>(Screen.Today), nav.stack.toList())
        assertEquals(Move.SWITCH, nav.lastMove)
    }
}
