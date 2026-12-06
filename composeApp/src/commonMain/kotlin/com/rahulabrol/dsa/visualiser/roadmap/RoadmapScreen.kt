package com.rahulabrol.dsa.visualiser.roadmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import com.rahulabrol.dsa.visualiser.study.Tier
import com.rahulabrol.dsa.visualiser.ui.Badge
import visualiser.composeapp.generated.resources.roadmap_current
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.Curriculum
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.StudyUnit
import com.rahulabrol.dsa.visualiser.study.Topic
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.RowDivider
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.TierPill
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.visualiser.textOf
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.action_watch_named
import visualiser.composeapp.generated.resources.ic_check
import visualiser.composeapp.generated.resources.ic_check_circle_fill1
import visualiser.composeapp.generated.resources.ic_expand_more
import visualiser.composeapp.generated.resources.ic_play_circle
import visualiser.composeapp.generated.resources.roadmap_collapse
import visualiser.composeapp.generated.resources.roadmap_expand
import visualiser.composeapp.generated.resources.roadmap_subtitle
import visualiser.composeapp.generated.resources.roadmap_title
import visualiser.composeapp.generated.resources.roadmap_unit_number
import visualiser.composeapp.generated.resources.roadmap_unit_meta
import visualiser.composeapp.generated.resources.topic_done
import visualiser.composeapp.generated.resources.topic_open

/**
 * One roadmap (so far only DSA) as a path of units, explorable before committing to a plan.
 * Opened from [RoadmapsScreen].
 *
 * @param done finished lesson ids, for each unit's progress and topic ticks.
 * @param currentUnitId the unit the learner is on: marked "You're here", opened and scrolled to.
 */
@Composable
fun RoadmapScreen(
    curriculum: Curriculum,
    done: Set<String>,
    onWatch: (algorithmId: String) -> Unit,
    onOpenTopic: (topicId: String) -> Unit,
    currentUnitId: String?,
    onBack: () -> Unit,
) {
    val currentIndex = curriculum.units.indexOfFirst { it.id == currentUnitId }
    var expanded by rememberSaveable { mutableStateOf(setOf(currentUnitId ?: curriculum.units.first().id)) }
    // Open on the current unit (item 0 is the intro text, so unit i is item i + 1).
    val list = rememberLazyListState(initialFirstVisibleItemIndex = if (currentIndex > 0) currentIndex + 1 else 0)
    AppScaffold(title = stringResource(Res.string.roadmap_title), onBack = onBack) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            state = list,
            contentPadding = PaddingValues(
                start = Space.edge,
                end = Space.edge,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + Space.section,
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item {
                Column(Modifier.contentWidth().padding(bottom = Space.edge)) {
                    Text(
                        stringResource(Res.string.roadmap_subtitle),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            itemsIndexed(curriculum.units, key = { _, unit -> unit.id }) { index, unit ->
                UnitNode(
                    number = index + 1,
                    unit = unit,
                    done = done,
                    isFirst = index == 0,
                    isLast = index == curriculum.units.lastIndex,
                    current = unit.id == currentUnitId,
                    expanded = unit.id in expanded,
                    onToggle = { expanded = if (unit.id in expanded) expanded - unit.id else expanded + unit.id },
                    onWatch = onWatch,
                    onOpenTopic = onOpenTopic,
                    modifier = Modifier.contentWidth(),
                )
            }
        }
    }
}

/**
 * One unit: a stop on the path (its number inside a progress ring; a tick once finished) and a
 * card with its progress and, expanded, its topics. The current unit is outlined and labelled.
 */
@Composable
private fun UnitNode(
    number: Int,
    unit: StudyUnit,
    done: Set<String>,
    isFirst: Boolean,
    isLast: Boolean,
    current: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onWatch: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
    modifier: Modifier,
) {
    val title = textOf(unit.titleKey)
    val lessons = unit.topics.flatMap { it.lessons }
    val doneCount = lessons.count { it.id in done }
    val complete = doneCount == lessons.size
    val toggleLabel = stringResource(if (expanded) Res.string.roadmap_collapse else Res.string.roadmap_expand, title)
    val rail = MaterialTheme.colorScheme.outlineVariant
    Row(modifier.height(IntrinsicSize.Min)) {
        Box(Modifier.width(36.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            Canvas(Modifier.fillMaxSize()) {
                val x = size.width / 2
                val stroke = 2.dp.toPx()
                val stop = 30.dp.toPx()
                if (!isFirst) drawLine(rail, Offset(x, 0f), Offset(x, stop), stroke)
                if (!isLast) drawLine(rail, Offset(x, stop), Offset(x, size.height), stroke)
            }
            UnitStop(number, doneCount.toFloat() / lessons.size.coerceAtLeast(1), complete, current, Modifier.padding(top = 10.dp))
        }
        AppCard(
            Modifier.weight(1f).padding(start = 8.dp, bottom = Space.gap),
            padding = PaddingValues(0.dp),
            outline = if (current) MaterialTheme.colorScheme.primary else null,
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClickLabel = toggleLabel, onClick = onToggle)
                    .semantics { stateDescription = toggleLabel }
                    .padding(start = Space.edge, end = 8.dp, top = 12.dp, bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            stringResource(Res.string.roadmap_unit_number, number),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (current) {
                            val scheme = MaterialTheme.colorScheme
                            Badge(stringResource(Res.string.roadmap_current), scheme.primary, scheme.onPrimary)
                        }
                    }
                    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                    Spacer(Modifier.height(2.dp))
                    Text(
                        stringResource(Res.string.roadmap_unit_meta, unit.topics.size, doneCount, lessons.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val rotation by animateFloatAsState(if (expanded) 180f else 0f)
                AppIcon(Res.drawable.ic_expand_more, null, Modifier.rotate(rotation), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            AnimatedVisibility(expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column {
                    unit.topics.forEach { topic ->
                        RowDivider()
                        TopicRow(topic, topic.lessons.all { it.id in done }, onWatch, onOpenTopic)
                    }
                }
            }
        }
    }
}

/**
 * A unit's stop on the path: a ring filling with progress around the unit number. Finished: a
 * filled circle with a tick. Current: a filled brand circle. Shape and words carry the meaning
 * (tick, "You're here"), not colour alone.
 */
@Composable
private fun UnitStop(number: Int, progress: Float, complete: Boolean, current: Boolean, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    val track = scheme.outlineVariant
    val fill = if (complete) AppTheme.colors.success else scheme.primary
    Box(modifier.size(40.dp).background(scheme.background, CircleShape), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = 3.dp.toPx()
            val inset = stroke / 2
            val arcSize = Size(size.width - stroke, size.height - stroke)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            if (progress > 0f) {
                drawArc(fill, -90f, 360f * progress, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        val filled = complete || current
        Surface(
            Modifier.size(28.dp),
            shape = CircleShape,
            color = if (filled) fill else scheme.surfaceContainerHigh,
            contentColor = if (filled) scheme.surface else scheme.onSurfaceVariant,
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (complete) AppIcon(Res.drawable.ic_check, stringResource(Res.string.topic_done), size = 18.dp)
                else Text(number.toString(), style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun TopicRow(topic: Topic, complete: Boolean, onWatch: (String) -> Unit, onOpenTopic: (String) -> Unit) {
    val title = textOf(topic.titleKey)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clickable(role = Role.Button, onClickLabel = stringResource(Res.string.topic_open, title)) { onOpenTopic(topic.id) }
            .padding(start = Space.edge, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (complete) {
            AppIcon(Res.drawable.ic_check_circle_fill1, stringResource(Res.string.topic_done), size = 20.dp, tint = AppTheme.colors.success)
        }
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(vertical = 10.dp))
        // Most topics are core; label only the ones that longer plans add.
        if (topic.tier != Tier.CORE) TierPill(topic.tier)
        val visualiser = topic.visualiser
        if (visualiser != null) {
            IconButton({ onWatch(visualiser) }) {
                AppIcon(Res.drawable.ic_play_circle, stringResource(Res.string.action_watch_named, title), tint = MaterialTheme.colorScheme.primary)
            }
        } else {
            Spacer(Modifier.width(48.dp))
        }
    }
}

@Preview
@Composable
private fun RoadmapPreview() = AppTheme {
    Surface { RoadmapScreen(DsaCurriculum.curriculum, setOf("course.theory"), onWatch = {}, onOpenTopic = {}, currentUnitId = "foundations", onBack = {}) }
}
