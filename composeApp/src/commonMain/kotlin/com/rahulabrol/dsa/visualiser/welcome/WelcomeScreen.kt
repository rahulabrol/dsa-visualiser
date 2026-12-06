package com.rahulabrol.dsa.visualiser.welcome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.PrimaryButton
import com.rahulabrol.dsa.visualiser.ui.SecondaryButton
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.app_name
import visualiser.composeapp.generated.resources.ic_done_all
import visualiser.composeapp.generated.resources.ic_logo
import visualiser.composeapp.generated.resources.ic_play_circle
import visualiser.composeapp.generated.resources.ic_route
import visualiser.composeapp.generated.resources.welcome_choose_plan
import visualiser.composeapp.generated.resources.welcome_explore
import visualiser.composeapp.generated.resources.welcome_free_body
import visualiser.composeapp.generated.resources.welcome_free_title
import visualiser.composeapp.generated.resources.welcome_plan_body
import visualiser.composeapp.generated.resources.welcome_plan_title
import visualiser.composeapp.generated.resources.welcome_subtitle
import visualiser.composeapp.generated.resources.welcome_title
import visualiser.composeapp.generated.resources.welcome_watch_body
import visualiser.composeapp.generated.resources.welcome_watch_title

/** What the welcome screen can do. */
data class WelcomeActions(
    /** Called once, when the screen first shows, so it never shows again. */
    val shown: () -> Unit = {},
    val choosePlan: () -> Unit = {},
    val explore: () -> Unit = {},
)

/**
 * Shown once, on a fresh install: what the app does, that it is free and offline, then a choice
 * between setting up a plan and looking around first.
 */
@Composable
fun WelcomeScreen(actions: WelcomeActions) {
    LaunchedEffect(Unit) { actions.shown() }
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
            // At least a screen tall: the intro sits in the middle and the buttons at the bottom,
            // within thumb reach. Taller content (large fonts) scrolls instead.
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .contentWidth()
                    .heightIn(min = maxHeight)
                    .padding(horizontal = Space.edge + 8.dp, vertical = Space.section),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Spacer(Modifier.height(1.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    AppIcon(Res.drawable.ic_logo, stringResource(Res.string.app_name), size = 88.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.height(Space.section))
                    Text(
                        stringResource(Res.string.welcome_title),
                        style = MaterialTheme.typography.headlineMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        stringResource(Res.string.welcome_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(Space.section + 8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                        Point(Res.drawable.ic_play_circle, Res.string.welcome_watch_title, Res.string.welcome_watch_body)
                        Point(Res.drawable.ic_route, Res.string.welcome_plan_title, Res.string.welcome_plan_body)
                        Point(Res.drawable.ic_done_all, Res.string.welcome_free_title, Res.string.welcome_free_body)
                    }
                    Spacer(Modifier.height(Space.section + 8.dp))
                }
                Column {
                    PrimaryButton(stringResource(Res.string.welcome_choose_plan), actions.choosePlan, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(Space.gap))
                    SecondaryButton(stringResource(Res.string.welcome_explore), actions.explore, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

/** One reason to use the app: an icon in a tinted circle, a short title and one sentence. */
@Composable
private fun Point(icon: DrawableResource, title: StringResource, body: StringResource) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.edge)) {
        Surface(
            Modifier.size(44.dp),
            shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ) {
            Box(contentAlignment = Alignment.Center) { AppIcon(icon, null) }
        }
        Column(Modifier.weight(1f)) {
            Text(stringResource(title), style = MaterialTheme.typography.titleMedium)
            Text(stringResource(body), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Preview
@Composable
private fun WelcomePreview() = AppTheme { WelcomeScreen(WelcomeActions()) }

@Preview
@Composable
private fun WelcomeDarkPreview() = AppTheme(dark = true) { WelcomeScreen(WelcomeActions()) }
