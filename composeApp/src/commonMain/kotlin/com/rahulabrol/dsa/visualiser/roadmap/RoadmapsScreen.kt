package com.rahulabrol.dsa.visualiser.roadmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.Roadmap
import com.rahulabrol.dsa.visualiser.study.RoadmapCatalog
import com.rahulabrol.dsa.visualiser.study.RoadmapGroup
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.Badge
import com.rahulabrol.dsa.visualiser.ui.ProgressBar
import com.rahulabrol.dsa.visualiser.ui.RowDivider
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.visualiser.textOf
import kotlin.math.ceil
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.ic_chevron_right
import visualiser.composeapp.generated.resources.ic_expand_more
import visualiser.composeapp.generated.resources.roadmaps_collapse
import visualiser.composeapp.generated.resources.roadmaps_coming_later
import visualiser.composeapp.generated.resources.roadmaps_coming_soon
import visualiser.composeapp.generated.resources.roadmaps_expand
import visualiser.composeapp.generated.resources.roadmaps_group_count
import visualiser.composeapp.generated.resources.roadmaps_group_role
import visualiser.composeapp.generated.resources.roadmaps_group_role_body
import visualiser.composeapp.generated.resources.roadmaps_group_skill
import visualiser.composeapp.generated.resources.roadmaps_group_skill_body
import visualiser.composeapp.generated.resources.roadmaps_meta
import visualiser.composeapp.generated.resources.roadmaps_not_started
import visualiser.composeapp.generated.resources.roadmaps_open
import visualiser.composeapp.generated.resources.roadmaps_progress
import visualiser.composeapp.generated.resources.roadmaps_subtitle
import visualiser.composeapp.generated.resources.roadmaps_title

/**
 * The Roadmap tab: every roadmap, grouped into skill-based and role-based, both groups expanded
 * at first. A roadmap with content opens its own screen; the rest are listed as coming soon so
 * learners can see where the app is going, but they can't be opened.
 *
 * @param done finished lesson ids, for each roadmap's progress.
 */
@Composable
fun RoadmapsScreen(
    roadmaps: List<Roadmap>,
    done: Set<String>,
    onOpen: (roadmapId: String) -> Unit,
    tabBar: @Composable () -> Unit = {},
) {
    var collapsed by rememberSaveable { mutableStateOf(emptySet<RoadmapGroup>()) }
    AppScaffold(title = stringResource(Res.string.roadmaps_title), largeTitle = true, bottomBar = tabBar) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Space.edge,
                end = Space.edge,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + Space.section,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Text(
                    stringResource(Res.string.roadmaps_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.contentWidth().padding(bottom = Space.section),
                )
            }
            RoadmapGroup.entries.forEach { group ->
                val members = roadmaps.filter { it.group == group }
                if (members.isEmpty()) return@forEach
                val expanded = group !in collapsed
                item(key = "header:$group") {
                    GroupHeader(
                        group = group,
                        ready = members.count { it.isAvailable },
                        total = members.size,
                        expanded = expanded,
                        onToggle = { collapsed = if (expanded) collapsed + group else collapsed - group },
                        modifier = Modifier.contentWidth(),
                    )
                }
                item(key = "list:$group") {
                    AnimatedVisibility(
                        expanded,
                        modifier = Modifier.contentWidth(),
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut(),
                    ) {
                        AppCard(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                            // When none of the group is ready, its header already says "Coming later".
                            val labelEach = members.any { it.isAvailable }
                            members.forEachIndexed { index, roadmap ->
                                if (index > 0) RowDivider(inset = Space.edge + TileSize + Space.gap)
                                RoadmapRow(roadmap, roadmap.progress(done), labelSoon = labelEach, onOpen = onOpen)
                            }
                        }
                    }
                }
                item(key = "gap:$group") { Spacer(Modifier.height(Space.section)) }
            }
        }
    }
}

/** A group's title and one-line description; tapping it shows or hides the group's roadmaps. */
@Composable
private fun GroupHeader(
    group: RoadmapGroup,
    ready: Int,
    total: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier,
) {
    val title = stringResource(if (group == RoadmapGroup.SKILL) Res.string.roadmaps_group_skill else Res.string.roadmaps_group_role)
    val body = stringResource(if (group == RoadmapGroup.SKILL) Res.string.roadmaps_group_skill_body else Res.string.roadmaps_group_role_body)
    val toggleLabel = stringResource(if (expanded) Res.string.roadmaps_collapse else Res.string.roadmaps_expand, title)
    Row(
        modifier
            .clip(MaterialTheme.shapes.medium)
            .clickable(role = Role.Button, onClickLabel = toggleLabel, onClick = onToggle)
            .semantics { stateDescription = toggleLabel }
            .padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = Space.gap),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
                if (ready == 0) {
                    val scheme = MaterialTheme.colorScheme
                    Badge(stringResource(Res.string.roadmaps_coming_later), scheme.surfaceContainerHigh, scheme.onSurfaceVariant)
                } else {
                    Text(
                        stringResource(Res.string.roadmaps_group_count, ready, total),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(2.dp))
            Text(body, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        val rotation by animateFloatAsState(if (expanded) 180f else 0f)
        AppIcon(Res.drawable.ic_expand_more, null, Modifier.rotate(rotation), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

private val TileSize = 44.dp

/**
 * One roadmap: its monogram tile, name and summary. With content: progress and a chevron.
 * Without: it can't be opened, and (when [labelSoon]) a "Coming soon" label sits beside the name.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RoadmapRow(roadmap: Roadmap, progress: Float, labelSoon: Boolean, onOpen: (String) -> Unit) {
    val title = textOf(roadmap.titleKey)
    val scheme = MaterialTheme.colorScheme
    val available = roadmap.isAvailable
    val rowModifier = if (available) {
        Modifier.clickable(role = Role.Button, onClickLabel = stringResource(Res.string.roadmaps_open, title)) { onOpen(roadmap.id) }
    } else {
        // Not openable: read as one item ("Kotlin … Coming soon") instead of separate pieces.
        Modifier.semantics(mergeDescendants = true) {}
    }
    Row(
        rowModifier
            .fillMaxWidth()
            .heightIn(min = 72.dp)
            .padding(start = Space.edge, end = if (available) 8.dp else Space.edge, top = 12.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.gap),
    ) {
        Monogram(textOf(roadmap.shortKey), highlighted = available)
        Column(Modifier.weight(1f)) {
            if (available) {
                Text(title, style = MaterialTheme.typography.titleMedium)
            } else if (!labelSoon) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(title, style = MaterialTheme.typography.titleMedium, color = scheme.onSurfaceVariant)
                    Badge(stringResource(Res.string.roadmaps_coming_soon), scheme.surfaceContainerHigh, scheme.onSurfaceVariant)
                }
            }
            Text(
                textOf(roadmap.summaryKey),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            val curriculum = roadmap.curriculum
            if (curriculum != null) {
                Spacer(Modifier.height(8.dp))
                ProgressBar(progress, height = 4.dp)
                Spacer(Modifier.height(4.dp))
                val units = curriculum.units
                // Any progress at all shows as at least 1%, so a first lesson visibly counts.
                val percent = if (progress > 0f) ceil(progress * 100).toInt().coerceIn(1, 100) else 0
                val status = if (percent == 0) stringResource(Res.string.roadmaps_not_started) else stringResource(Res.string.roadmaps_progress, percent)
                Text(stringResource(Res.string.roadmaps_meta, units.size, units.sumOf { it.topics.size }, status), style = MaterialTheme.typography.labelMedium, color = scheme.onSurfaceVariant)
            }
        }
        if (available) AppIcon(Res.drawable.ic_chevron_right, null, tint = scheme.onSurfaceVariant)
    }
}

/** A rounded tile with a short monogram ("DSA", "Kt"): brand blue when it can be opened. */
@Composable
private fun Monogram(text: String, highlighted: Boolean) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        Modifier.size(TileSize),
        shape = MaterialTheme.shapes.medium,
        color = if (highlighted) scheme.primary else scheme.surfaceContainerHigh,
        contentColor = if (highlighted) scheme.onPrimary else scheme.onSurfaceVariant,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text,
                style = if (text.length > 3) MaterialTheme.typography.labelSmall else MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
        }
    }
}

@Preview
@Composable
private fun RoadmapsPreview() = AppTheme {
    Surface { RoadmapsScreen(RoadmapCatalog.all, done = setOf("course.theory"), onOpen = {}) }
}

@Preview
@Composable
private fun RoadmapsDarkPreview() = AppTheme(dark = true) {
    Surface { RoadmapsScreen(RoadmapCatalog.all, done = emptySet(), onOpen = {}) }
}
