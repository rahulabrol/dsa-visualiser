package com.rahulabrol.dsa.visualiser.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.rememberHaptics
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.ic_insights
import visualiser.composeapp.generated.resources.ic_insights_fill1
import visualiser.composeapp.generated.resources.ic_route
import visualiser.composeapp.generated.resources.ic_route_fill1
import visualiser.composeapp.generated.resources.ic_today
import visualiser.composeapp.generated.resources.ic_today_fill1
import visualiser.composeapp.generated.resources.tab_progress
import visualiser.composeapp.generated.resources.tab_roadmap
import visualiser.composeapp.generated.resources.tab_today

private class TabItem(val label: StringResource, val icon: DrawableResource, val selectedIcon: DrawableResource)

private fun itemFor(tab: Screen) = when (tab) {
    Screen.Roadmap -> TabItem(Res.string.tab_roadmap, Res.drawable.ic_route, Res.drawable.ic_route_fill1)
    Screen.Progress -> TabItem(Res.string.tab_progress, Res.drawable.ic_insights, Res.drawable.ic_insights_fill1)
    else -> TabItem(Res.string.tab_today, Res.drawable.ic_today, Res.drawable.ic_today_fill1)
}

/** The bottom bar on the three top-level screens. The selected tab has a filled icon and a pill. */
@Composable
fun TabBar(selected: Screen, onSelect: (Screen) -> Unit) {
    val haptics = rememberHaptics()
    NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
        Screen.Tabs.forEach { tab ->
            val item = itemFor(tab)
            val isSelected = tab == selected
            NavigationBarItem(
                selected = isSelected,
                onClick = {
                    if (!isSelected) haptics.tick()
                    onSelect(tab)
                },
                icon = { AppIcon(if (isSelected) item.selectedIcon else item.icon, null) },
                label = { Text(stringResource(item.label), style = MaterialTheme.typography.labelMedium) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    selectedTextColor = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }
    }
}

@Preview
@Composable
private fun TabBarPreview() = AppTheme { TabBar(Screen.Today) {} }
