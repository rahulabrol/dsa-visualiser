package com.rahulabrol.dsa.visualiser.topic

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.LessonItem
import com.rahulabrol.dsa.visualiser.study.Rating
import com.rahulabrol.dsa.visualiser.study.TopicProgress
import com.rahulabrol.dsa.visualiser.study.TopicStep
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.TierPill
import com.rahulabrol.dsa.visualiser.ui.TopBar
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.ratingLabel
import com.rahulabrol.dsa.visualiser.visualiser.textOf
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.lesson_coming_soon
import visualiser.composeapp.generated.resources.lesson_done
import visualiser.composeapp.generated.resources.lesson_mark_done
import visualiser.composeapp.generated.resources.lesson_open_visualiser
import visualiser.composeapp.generated.resources.lesson_read
import visualiser.composeapp.generated.resources.lesson_read_again
import visualiser.composeapp.generated.resources.problem_extra_about
import visualiser.composeapp.generated.resources.problem_extra_minutes
import visualiser.composeapp.generated.resources.problem_n
import visualiser.composeapp.generated.resources.problem_open
import visualiser.composeapp.generated.resources.problem_rated_minutes
import visualiser.composeapp.generated.resources.task_coming_soon
import visualiser.composeapp.generated.resources.solve_progress
import visualiser.composeapp.generated.resources.step_complete
import visualiser.composeapp.generated.resources.step_learn
import visualiser.composeapp.generated.resources.step_learn_about
import visualiser.composeapp.generated.resources.step_practise
import visualiser.composeapp.generated.resources.step_practise_about
import visualiser.composeapp.generated.resources.step_solve
import visualiser.composeapp.generated.resources.step_solve_about
import visualiser.composeapp.generated.resources.step_watch
import visualiser.composeapp.generated.resources.step_watch_about
import visualiser.composeapp.generated.resources.task_mark_done
import visualiser.composeapp.generated.resources.task_minutes
import visualiser.composeapp.generated.resources.topic_before
import visualiser.composeapp.generated.resources.topic_open
import visualiser.composeapp.generated.resources.topic_total
import visualiser.composeapp.generated.resources.topic_unit

class TopicActions(
    val toggleDone: (lessonId: String) -> Unit,
    val read: (lessonId: String) -> Unit,
    val openProblem: (problemId: String) -> Unit,
    val watch: (algorithmId: String) -> Unit,
    val openTopic: (topicId: String) -> Unit,
    val back: () -> Unit,
)

/**
 * One topic as four tabs: Learn → Watch → Practise → Solve. Each tab says what the step is for,
 * lists its lessons with done ticks, and opens content where it exists.
 *
 * @param visualiser the algorithm this topic's Watch step opens, if it exists yet.
 * @param readable lesson ids that have written content to open in the reader or problem screen.
 * @param ratings self-ratings of this topic's problems, shown in the Solve list.
 * @param initialStep the tab to open on; defaults to the first one with work left.
 */
@Composable
fun TopicScreen(
    progress: TopicProgress,
    unitNumber: Int,
    unitTitleKey: String,
    visualiser: String?,
    readable: Set<String>,
    ratings: Map<String, Rating>,
    initialStep: TopicStep?,
    actions: TopicActions,
) {
    val topic = progress.topic
    var selected by rememberSaveable(topic.id) { mutableStateOf(initialStep ?: progress.firstOpenStep) }

    Column(Modifier.fillMaxSize().safeContentPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.contentWidth()) { TopBar(null, actions.back) }
        Column(Modifier.weight(1f).contentWidth().verticalScroll(rememberScrollState())) {
            Header(progress, unitNumber, unitTitleKey, actions.openTopic)
            // Scrollable so labels never truncate at 360dp or large font scales.
            PrimaryScrollableTabRow(selectedTabIndex = selected.ordinal, edgePadding = 16.dp, modifier = Modifier.padding(top = 12.dp)) {
                TopicStep.entries.forEach { step ->
                    StepTab(step, step == selected, progress.isComplete(step)) { selected = step }
                }
            }
            Crossfade(selected, label = "step") { step ->
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        stringResource(stepAbout(step)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (step == TopicStep.SOLVE) {
                        SolveList(progress.items(step), readable, ratings, actions)
                    } else {
                        progress.items(step).forEach { item ->
                            LessonCard(
                                step = step,
                                item = item,
                                visualiser = if (step == TopicStep.WATCH) visualiser else null,
                                readable = item.lesson.id in readable,
                                actions = actions,
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Header(progress: TopicProgress, unitNumber: Int, unitTitleKey: String, openTopic: (String) -> Unit) {
    val topic = progress.topic
    Column(Modifier.padding(horizontal = 16.dp)) {
        Text(
            stringResource(Res.string.topic_unit, unitNumber, textOf(unitTitleKey)),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            textOf(topic.titleKey),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        )
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            TierPill(topic.tier)
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(Res.string.topic_total, topic.lessons.sumOf { it.minutes }),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (topic.prerequisites.isNotEmpty()) {
            Text(
                stringResource(Res.string.topic_before),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(top = 14.dp),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                topic.prerequisites.forEach { id ->
                    val title = textOf(DsaCurriculum.curriculum.topic(id)?.titleKey ?: id)
                    val label = stringResource(Res.string.topic_open, title)
                    AssistChip(
                        onClick = { openTopic(id) },
                        label = { Text(title) },
                        modifier = Modifier.semantics { contentDescription = label },
                    )
                }
            }
        }
    }
}

@Composable
private fun StepTab(step: TopicStep, selected: Boolean, complete: Boolean, onClick: () -> Unit) {
    val label = stringResource(stepLabel(step))
    val described = if (complete) stringResource(Res.string.step_complete, label) else label
    Tab(
        selected = selected,
        onClick = onClick,
        unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.semantics { contentDescription = described },
        text = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // A tick, not just colour, marks a finished step.
                if (complete) {
                    Tick(Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(label, maxLines = 1)
            }
        },
    )
}

@Composable
private fun LessonCard(step: TopicStep, item: LessonItem, visualiser: String?, readable: Boolean, actions: TopicActions) {
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(stepLabel(step)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    stringResource(Res.string.task_minutes, item.lesson.minutes),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            if (visualiser != null) {
                Button({ actions.watch(visualiser) }, Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(Res.string.lesson_open_visualiser))
                }
            } else if (readable) {
                Button({ actions.read(item.lesson.id) }, Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(if (item.done) Res.string.lesson_read_again else Res.string.lesson_read))
                }
            } else {
                Text(stringResource(Res.string.lesson_coming_soon), style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(12.dp))
            DoneButton(item.done) { actions.toggleDone(item.lesson.id) }
        }
    }
}

@Composable
private fun DoneButton(done: Boolean, onClick: () -> Unit) {
    if (done) {
        FilledTonalButton(onClick, Modifier.heightIn(min = 48.dp)) {
            Tick(Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(stringResource(Res.string.lesson_done))
        }
    } else {
        OutlinedButton(onClick, Modifier.heightIn(min = 48.dp)) { Text(stringResource(Res.string.lesson_mark_done)) }
    }
}

@Composable
private fun SolveList(items: List<LessonItem>, readable: Set<String>, ratings: Map<String, Rating>, actions: TopicActions) {
    val planned = items.filter { it.inPlan != false }
    Text(
        stringResource(Res.string.solve_progress, planned.count { it.done }, planned.size),
        style = MaterialTheme.typography.labelLarge,
    )
    Surface(shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.padding(vertical = 6.dp)) {
            items.forEach { ProblemRow(it, it.lesson.id in readable, ratings[it.lesson.id], actions) }
        }
    }
    if (items.any { it.inPlan == false }) {
        Text(
            stringResource(Res.string.problem_extra_about),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * A problem: the checkbox ticks it; the row opens the problem when it has content. Subtitle:
 * the learner's rating if any, else whether it is extra practice or still being written.
 */
@Composable
private fun ProblemRow(item: LessonItem, readable: Boolean, rating: Rating?, actions: TopicActions) {
    val number = item.lesson.id.substringAfterLast(".p").toIntOrNull() ?: 1
    val title = stringResource(Res.string.problem_n, number)
    val markLabel = stringResource(Res.string.task_mark_done, title)
    val minutes = item.lesson.minutes
    val subtitle = when {
        rating != null -> stringResource(Res.string.problem_rated_minutes, ratingLabel(rating), minutes)
        item.inPlan == false -> stringResource(Res.string.problem_extra_minutes, minutes)
        !readable -> stringResource(Res.string.task_coming_soon, minutes)
        else -> stringResource(Res.string.task_minutes, minutes)
    }
    val rowAction = if (readable) {
        Modifier.clickable(role = Role.Button, onClickLabel = stringResource(Res.string.problem_open, title)) {
            actions.openProblem(item.lesson.id)
        }
    } else {
        Modifier.toggleable(value = item.done, role = Role.Checkbox, onValueChange = { actions.toggleDone(item.lesson.id) })
            .semantics { contentDescription = markLabel }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(rowAction)
            .padding(start = 4.dp, end = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = item.done,
            onCheckedChange = if (readable) ({ actions.toggleDone(item.lesson.id) }) else null,
            // An interactive checkbox brings its own 48dp touch area; pad the plain one to match.
            modifier = if (readable) Modifier.semantics { contentDescription = markLabel } else Modifier.padding(horizontal = 12.dp),
        )
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (item.done) TextDecoration.LineThrough else null,
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TierPill(item.lesson.tier)
    }
}

@Composable
private fun Tick(modifier: Modifier) {
    val color = LocalContentColor.current
    Canvas(modifier) {
        val w = size.width
        drawPath(
            Path().apply { moveTo(w * 0.15f, w * 0.52f); lineTo(w * 0.4f, w * 0.75f); lineTo(w * 0.85f, w * 0.28f) },
            color,
            style = Stroke(w * 0.13f, cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

private fun stepLabel(step: TopicStep) = when (step) {
    TopicStep.LEARN -> Res.string.step_learn
    TopicStep.WATCH -> Res.string.step_watch
    TopicStep.PRACTISE -> Res.string.step_practise
    TopicStep.SOLVE -> Res.string.step_solve
}

private fun stepAbout(step: TopicStep) = when (step) {
    TopicStep.LEARN -> Res.string.step_learn_about
    TopicStep.WATCH -> Res.string.step_watch_about
    TopicStep.PRACTISE -> Res.string.step_practise_about
    TopicStep.SOLVE -> Res.string.step_solve_about
}

@Preview
@Composable
private fun TopicPreview() = AppTheme {
    val topic = DsaCurriculum.curriculum.topic("bubble")!!
    val planned = topic.lessons.take(6).map { it.id }.toSet()
    Surface {
        TopicScreen(
            TopicProgress.of(topic, setOf("bubble.theory"), planned),
            unitNumber = 4,
            unitTitleKey = "unit_sorting",
            visualiser = "bubble_sort",
            readable = setOf("bubble.theory", "bubble.p1"),
            ratings = mapOf("bubble.p1" to Rating.SOLVED_WITH_HINTS),
            initialStep = TopicStep.SOLVE,
            actions = TopicActions({}, {}, {}, {}, {}, {}),
        )
    }
}
