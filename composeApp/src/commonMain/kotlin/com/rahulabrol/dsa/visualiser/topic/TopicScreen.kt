package com.rahulabrol.dsa.visualiser.topic

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.LessonItem
import com.rahulabrol.dsa.visualiser.study.Rating
import com.rahulabrol.dsa.visualiser.study.TopicProgress
import com.rahulabrol.dsa.visualiser.study.TopicStep
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.DoneToggle
import com.rahulabrol.dsa.visualiser.ui.IconText
import com.rahulabrol.dsa.visualiser.ui.PrimaryButton
import com.rahulabrol.dsa.visualiser.ui.ProgressBar
import com.rahulabrol.dsa.visualiser.ui.RowDivider
import com.rahulabrol.dsa.visualiser.ui.SecondaryButton
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.TierPill
import com.rahulabrol.dsa.visualiser.ui.TonalButton
import com.rahulabrol.dsa.visualiser.ui.kindIcon
import com.rahulabrol.dsa.visualiser.ui.rememberHaptics
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.ratingLabel
import com.rahulabrol.dsa.visualiser.visualiser.textOf
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.ic_check
import visualiser.composeapp.generated.resources.ic_check_circle_fill1
import visualiser.composeapp.generated.resources.ic_chevron_right
import visualiser.composeapp.generated.resources.ic_menu_book
import visualiser.composeapp.generated.resources.ic_play_arrow_fill1
import visualiser.composeapp.generated.resources.ic_schedule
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

    AppScaffold(onBack = actions.back, collapsedTitle = textOf(topic.titleKey)) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.contentWidth()) {
                Header(progress, unitNumber, unitTitleKey, actions.openTopic)
                // Scrollable so labels never truncate at 360dp or large font scales.
                PrimaryScrollableTabRow(
                    selectedTabIndex = selected.ordinal,
                    edgePadding = Space.edge,
                    containerColor = MaterialTheme.colorScheme.background,
                    divider = { HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) },
                    modifier = Modifier.padding(top = 16.dp),
                ) {
                    TopicStep.entries.forEach { step ->
                        StepTab(step, step == selected, progress.isComplete(step)) { selected = step }
                    }
                }
                Crossfade(selected, label = "step") { step ->
                    Column(Modifier.padding(Space.edge), verticalArrangement = Arrangement.spacedBy(Space.gap)) {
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
                Spacer(Modifier.height(Space.section))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Header(progress: TopicProgress, unitNumber: Int, unitTitleKey: String, openTopic: (String) -> Unit) {
    val topic = progress.topic
    Column(Modifier.padding(horizontal = Space.edge)) {
        Text(
            stringResource(Res.string.topic_unit, unitNumber, textOf(unitTitleKey)),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            textOf(topic.titleKey),
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        )
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            TierPill(topic.tier)
            Spacer(Modifier.width(12.dp))
            IconText(Res.drawable.ic_schedule, stringResource(Res.string.topic_total, topic.lessons.sumOf { it.minutes }))
        }
        if (topic.prerequisites.isNotEmpty()) {
            Text(
                stringResource(Res.string.topic_before),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 16.dp, bottom = 4.dp),
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                topic.prerequisites.forEach { id ->
                    val title = textOf(DsaCurriculum.curriculum.topic(id)?.titleKey ?: id)
                    val label = stringResource(Res.string.topic_open, title)
                    AssistChip(
                        onClick = { openTopic(id) },
                        label = { Text(title, style = MaterialTheme.typography.labelLarge) },
                        trailingIcon = { AppIcon(Res.drawable.ic_chevron_right, null, size = 18.dp) },
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                    AppIcon(Res.drawable.ic_check_circle_fill1, null, size = 16.dp, tint = AppTheme.colors.success)
                    Spacer(Modifier.width(6.dp))
                }
                Text(label, style = MaterialTheme.typography.titleSmall, maxLines = 1)
            }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonCard(step: TopicStep, item: LessonItem, visualiser: String?, readable: Boolean, actions: TopicActions) {
    AppCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
                AppIcon(kindIcon(item.lesson.kind), null, Modifier.padding(10.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(stepLabel(step)), style = MaterialTheme.typography.titleMedium)
                IconText(Res.drawable.ic_schedule, stringResource(Res.string.task_minutes, item.lesson.minutes))
            }
            if (item.done) {
                AppIcon(Res.drawable.ic_check_circle_fill1, stringResource(Res.string.lesson_done), tint = AppTheme.colors.success)
            }
        }
        Spacer(Modifier.height(Space.gap))
        if (visualiser == null && !readable) {
            Text(stringResource(Res.string.lesson_coming_soon), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(Space.gap))
        }
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                visualiser != null -> PrimaryButton(stringResource(Res.string.lesson_open_visualiser), { actions.watch(visualiser) }, icon = Res.drawable.ic_play_arrow_fill1)
                readable -> PrimaryButton(
                    stringResource(if (item.done) Res.string.lesson_read_again else Res.string.lesson_read),
                    { actions.read(item.lesson.id) },
                    icon = Res.drawable.ic_menu_book,
                )
            }
            DoneButton(item.done) { actions.toggleDone(item.lesson.id) }
        }
    }
}

@Composable
private fun DoneButton(done: Boolean, onClick: () -> Unit) {
    val haptics = rememberHaptics()
    val toggle = {
        haptics.toggle(!done)
        onClick()
    }
    if (done) {
        TonalButton(stringResource(Res.string.lesson_done), toggle, icon = Res.drawable.ic_check)
    } else {
        SecondaryButton(stringResource(Res.string.lesson_mark_done), toggle)
    }
}

@Composable
private fun SolveList(items: List<LessonItem>, readable: Set<String>, ratings: Map<String, Rating>, actions: TopicActions) {
    val planned = items.filter { it.inPlan != false }
    Column {
        Text(
            stringResource(Res.string.solve_progress, planned.count { it.done }, planned.size),
            style = MaterialTheme.typography.labelLarge,
        )
        Spacer(Modifier.height(8.dp))
        ProgressBar(planned.count { it.done }.toFloat() / planned.size.coerceAtLeast(1), color = AppTheme.colors.success, height = 6.dp)
    }
    AppCard(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
        items.forEachIndexed { index, item ->
            if (index > 0) RowDivider(inset = 60.dp)
            ProblemRow(item, item.lesson.id in readable, ratings[item.lesson.id], actions)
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
 * A problem: the round toggle ticks it; the row opens the problem when it has content. Subtitle:
 * the learner's rating if any, else whether it is extra practice or still being written.
 */
@Composable
private fun ProblemRow(item: LessonItem, readable: Boolean, rating: Rating?, actions: TopicActions) {
    val number = item.lesson.id.substringAfterLast(".p").toIntOrNull() ?: 1
    val title = stringResource(Res.string.problem_n, number)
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
        Modifier
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).then(rowAction).padding(start = 6.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DoneToggle(item.done, { actions.toggleDone(item.lesson.id) }, stringResource(Res.string.task_mark_done, title))
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (item.done) TextDecoration.LineThrough else null,
                color = if (readable || item.done) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        TierPill(item.lesson.tier)
        if (readable) {
            AppIcon(Res.drawable.ic_chevron_right, null, Modifier.padding(start = 4.dp), tint = MaterialTheme.colorScheme.outline)
        } else {
            Spacer(Modifier.width(28.dp))
        }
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
