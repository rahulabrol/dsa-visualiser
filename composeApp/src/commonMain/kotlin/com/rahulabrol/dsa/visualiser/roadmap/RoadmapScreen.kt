package com.rahulabrol.dsa.visualiser.roadmap

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.Curriculum
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.StudyUnit
import com.rahulabrol.dsa.visualiser.study.Tier
import com.rahulabrol.dsa.visualiser.study.Topic
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.TopBar
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.tierLabel
import com.rahulabrol.dsa.visualiser.visualiser.textOf
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.roadmap_collapse
import visualiser.composeapp.generated.resources.roadmap_expand
import visualiser.composeapp.generated.resources.roadmap_start
import visualiser.composeapp.generated.resources.roadmap_subtitle
import visualiser.composeapp.generated.resources.roadmap_title
import visualiser.composeapp.generated.resources.roadmap_topic_count
import visualiser.composeapp.generated.resources.roadmap_unit_number
import visualiser.composeapp.generated.resources.roadmap_watch
import visualiser.composeapp.generated.resources.topic_open

/**
 * The whole course as a path of units. Explorable before committing to a plan.
 *
 * @param onStart shown as the main button when the learner has no plan yet.
 * @param onBack when opened from Today.
 */
@Composable
fun RoadmapScreen(
    curriculum: Curriculum,
    onWatch: (algorithmId: String) -> Unit,
    onOpenTopic: (topicId: String) -> Unit,
    onStart: (() -> Unit)?,
    onBack: (() -> Unit)?,
) {
    var expanded by rememberSaveable { mutableStateOf(setOf(curriculum.units.first().id)) }
    Column(Modifier.fillMaxSize().safeContentPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (onBack != null) Box(Modifier.contentWidth()) { TopBar(null, onBack) }
        LazyColumn(Modifier.weight(1f).contentWidth().padding(horizontal = 16.dp)) {
            item {
                Column(Modifier.padding(top = if (onBack == null) 24.dp else 0.dp, bottom = 20.dp)) {
                    Text(stringResource(Res.string.roadmap_title), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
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
                    isFirst = index == 0,
                    isLast = index == curriculum.units.lastIndex,
                    expanded = unit.id in expanded,
                    onToggle = { expanded = if (unit.id in expanded) expanded - unit.id else expanded + unit.id },
                    onWatch = onWatch,
                    onOpenTopic = onOpenTopic,
                )
            }
            item { Spacer(Modifier.height(24.dp)) }
        }
        if (onStart != null) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
            Button(onStart, Modifier.contentWidth().padding(horizontal = 16.dp, vertical = 12.dp).heightIn(min = 52.dp)) {
                Text(stringResource(Res.string.roadmap_start), style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

/** One unit: a numbered stop on the path, its title, and its topics when expanded. */
@Composable
private fun UnitNode(
    number: Int,
    unit: StudyUnit,
    isFirst: Boolean,
    isLast: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onWatch: (String) -> Unit,
    onOpenTopic: (String) -> Unit,
) {
    val title = textOf(unit.titleKey)
    val rail = MaterialTheme.colorScheme.outlineVariant
    val toggleLabel = stringResource(if (expanded) Res.string.roadmap_collapse else Res.string.roadmap_expand, title)
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        // The path: a rail through numbered stops.
        Box(Modifier.width(40.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            Canvas(Modifier.fillMaxSize()) {
                val x = size.width / 2
                val stroke = 2.dp.toPx()
                if (!isFirst) drawLine(rail, Offset(x, 0f), Offset(x, 20.dp.toPx()), stroke)
                if (!isLast) drawLine(rail, Offset(x, 20.dp.toPx()), Offset(x, size.height), stroke)
            }
            Surface(
                Modifier.padding(top = 4.dp).size(32.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(number.toString(), style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }
            }
        }
        Column(Modifier.weight(1f).padding(start = 8.dp, bottom = 12.dp)) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClickLabel = toggleLabel, onClick = onToggle)
                    .semantics { stateDescription = toggleLabel }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        stringResource(Res.string.roadmap_unit_number, number),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Text(
                        stringResource(Res.string.roadmap_topic_count, unit.topics.size),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Chevron(expanded)
            }
            AnimatedVisibility(expanded, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Surface(
                    Modifier.fillMaxWidth().padding(top = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                ) {
                    Column(Modifier.padding(vertical = 4.dp)) {
                        unit.topics.forEach { TopicRow(it, onWatch, onOpenTopic) }
                    }
                }
            }
        }
    }
}

@Composable
private fun TopicRow(topic: Topic, onWatch: (String) -> Unit, onOpenTopic: (String) -> Unit) {
    val title = textOf(topic.titleKey)
    val openLabel = stringResource(Res.string.topic_open, title)
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(role = Role.Button, onClickLabel = openLabel) { onOpenTopic(topic.id) }
            .padding(start = 14.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f).padding(vertical = 8.dp))
        TierPill(topic.tier)
        val visualiser = topic.visualiser
        if (visualiser != null) {
            TextButton({ onWatch(visualiser) }) { Text(stringResource(Res.string.roadmap_watch)) }
        } else {
            Spacer(Modifier.width(8.dp))
        }
    }
}

/** Which plans include the topic, as words: never colour alone. */
@Composable
fun TierPill(tier: Tier) {
    val outline = MaterialTheme.colorScheme.outlineVariant
    Text(
        tierLabel(tier),
        style = MaterialTheme.typography.labelSmall,
        color = if (tier == Tier.CORE) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.border(1.dp, outline, RoundedCornerShape(50)).padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

@Composable
private fun Chevron(expanded: Boolean) {
    val rotation by animateFloatAsState(if (expanded) 180f else 0f)
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(Modifier.size(24.dp).rotate(rotation)) {
        val w = size.width
        drawPath(
            Path().apply { moveTo(w * 0.25f, w * 0.4f); lineTo(w / 2, w * 0.65f); lineTo(w * 0.75f, w * 0.4f) },
            color,
            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Preview
@Composable
private fun RoadmapPreview() = AppTheme {
    Surface { RoadmapScreen(DsaCurriculum.curriculum, onWatch = {}, onOpenTopic = {}, onStart = {}, onBack = null) }
}
