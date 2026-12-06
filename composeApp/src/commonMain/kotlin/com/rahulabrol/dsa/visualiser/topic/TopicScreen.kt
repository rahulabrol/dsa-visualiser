package com.rahulabrol.dsa.visualiser.topic

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import com.rahulabrol.dsa.visualiser.study.Tier
import com.rahulabrol.dsa.visualiser.ui.Badge
import org.jetbrains.compose.resources.DrawableResource
import visualiser.composeapp.generated.resources.*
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

class TopicActions(
    val toggleDone: (lessonId: String) -> Unit,
    val read: (lessonId: String) -> Unit,
    val openProblem: (problemId: String) -> Unit,
    val watch: (algorithmId: String) -> Unit,
    val openTopic: (topicId: String) -> Unit,
    val back: () -> Unit,
)

/**
 * One topic on one page: a header, then its four steps (Learn → Watch → Practise → Solve) down a
 * path, each with its time, status and actions, so the whole topic reads at a glance. The step
 * to do next is outlined and labelled "Up next".
 *
 * @param visualiser the algorithm this topic's Watch step opens, if it exists yet.
 * @param readable lesson ids that have written content to open in the reader or problem screen.
 * @param ratings self-ratings of this topic's problems, shown in the Solve list.
 * @param initialStep the step to scroll to (e.g. from a Today task); defaults to the first one
 *   with work left.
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
    val upNext = progress.firstOpenStep.takeUnless { TopicStep.entries.all(progress::isComplete) }
    val focus = initialStep ?: upNext
    val requesters = remember(topic.id) { TopicStep.entries.associateWith { BringIntoViewRequester() } }
    LaunchedEffect(topic.id) {
        if (focus != null && focus != TopicStep.LEARN) requesters.getValue(focus).bringIntoView()
    }

    AppScaffold(onBack = actions.back, collapsedTitle = textOf(topic.titleKey)) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.contentWidth().padding(horizontal = Space.edge)) {
                Header(progress, unitNumber, unitTitleKey, actions.openTopic)
                Spacer(Modifier.height(Space.section))
                TopicStep.entries.forEachIndexed { index, step ->
                    StepNode(
                        number = index + 1,
                        step = step,
                        progress = progress,
                        isLast = index == TopicStep.entries.lastIndex,
                        upNext = step == upNext,
                        visualiser = if (step == TopicStep.WATCH) visualiser else null,
                        readable = readable,
                        ratings = ratings,
                        actions = actions,
                        modifier = Modifier.bringIntoViewRequester(requesters.getValue(step)),
                    )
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
    Column {
        Text(
            stringResource(Res.string.topic_unit, unitNumber, textOf(unitTitleKey)),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            textOf(topic.titleKey),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        )
        val steps = TopicStep.entries
        val doneSteps = steps.count(progress::isComplete)
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            if (topic.tier != Tier.CORE) TierPill(topic.tier)
            Text(
                stringResource(Res.string.topic_steps_done, doneSteps, steps.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(Modifier.height(8.dp))
        ProgressBar(doneSteps.toFloat() / steps.size, color = AppTheme.colors.success, height = 6.dp)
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

/**
 * One step: its stop on the path (number, or a tick once complete) and a card with what the step
 * is, its time and status, and its actions. Solve lists the problems inside the card.
 */
@Composable
private fun StepNode(
    number: Int,
    step: TopicStep,
    progress: TopicProgress,
    isLast: Boolean,
    upNext: Boolean,
    visualiser: String?,
    readable: Set<String>,
    ratings: Map<String, Rating>,
    actions: TopicActions,
    modifier: Modifier,
) {
    val complete = progress.isComplete(step)
    val items = progress.items(step)
    val scheme = MaterialTheme.colorScheme
    val rail = scheme.outlineVariant
    Row(modifier.height(IntrinsicSize.Min)) {
        Box(Modifier.width(32.dp).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
            Canvas(Modifier.fillMaxSize()) {
                val x = size.width / 2
                if (!isLast) drawLine(rail, Offset(x, 30.dp.toPx()), Offset(x, size.height), 2.dp.toPx())
            }
            Surface(
                Modifier.padding(top = 14.dp).size(30.dp),
                shape = CircleShape,
                color = when {
                    complete -> AppTheme.colors.success
                    upNext -> scheme.primary
                    else -> scheme.surfaceContainerHigh
                },
                contentColor = if (complete || upNext) scheme.surface else scheme.onSurfaceVariant,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // A tick, not just colour, marks a finished step.
                    if (complete) AppIcon(Res.drawable.ic_check, stringResource(Res.string.step_complete, stringResource(stepLabel(step))), size = 18.dp)
                    else Text(number.toString(), style = MaterialTheme.typography.labelLarge)
                }
            }
        }
        AppCard(
            Modifier.weight(1f).padding(start = 10.dp, bottom = Space.gap),
            padding = PaddingValues(start = Space.edge, end = Space.edge, top = 14.dp, bottom = if (step == TopicStep.SOLVE) 4.dp else Space.edge),
            outline = if (upNext) scheme.primary else null,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AppIcon(kindIcon(step.kind), null, size = 20.dp, tint = scheme.primary)
                Text(stringResource(stepLabel(step)), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
                if (upNext) Badge(stringResource(Res.string.step_up_next), scheme.primary, scheme.onPrimary)
                Spacer(Modifier.weight(1f))
                if (step != TopicStep.SOLVE) {
                    val minutes = items.filter { it.inPlan != false }.sumOf { it.lesson.minutes }
                    IconText(Res.drawable.ic_schedule, stringResource(Res.string.task_minutes, minutes))
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(stringResource(stepAbout(step)), style = MaterialTheme.typography.bodyMedium, color = scheme.onSurfaceVariant)
            Spacer(Modifier.height(Space.gap))
            if (step == TopicStep.SOLVE) {
                SolveList(items, readable, ratings, actions)
            } else {
                items.forEach { item -> LessonActions(item, visualiser, item.lesson.id in readable, primary = upNext, actions = actions) }
            }
        }
    }
}

/** What a learner can do with one lesson: open it (or see it's coming soon) and tick it off. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LessonActions(item: LessonItem, visualiser: String?, readable: Boolean, primary: Boolean, actions: TopicActions) {
    val hasContent = visualiser != null || readable
    if (!hasContent) {
        val scheme = MaterialTheme.colorScheme
        Badge(stringResource(Res.string.lesson_soon), scheme.surfaceContainerHigh, scheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        val open: (@Composable () -> Unit)? = when {
            visualiser != null -> {
                { OpenButton(stringResource(Res.string.lesson_open_visualiser), Res.drawable.ic_play_arrow_fill1, primary) { actions.watch(visualiser) } }
            }
            readable -> {
                val label = stringResource(if (item.done) Res.string.lesson_read_again else Res.string.lesson_read)
                ({ OpenButton(label, Res.drawable.ic_menu_book, primary && !item.done) { actions.read(item.lesson.id) } })
            }
            else -> null
        }
        open?.invoke()
        DoneButton(item.done) { actions.toggleDone(item.lesson.id) }
    }
}

/** The step to do next gets the one filled button on the page; the rest are quieter. */
@Composable
private fun OpenButton(text: String, icon: DrawableResource, primary: Boolean, onClick: () -> Unit) {
    if (primary) PrimaryButton(text, onClick, icon = icon) else TonalButton(text, onClick, icon = icon)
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
private fun ColumnScope.SolveList(items: List<LessonItem>, readable: Set<String>, ratings: Map<String, Rating>, actions: TopicActions) {
    val planned = items.filter { it.inPlan != false }
    Column {
        Text(
            stringResource(Res.string.solve_progress, planned.count { it.done }, planned.size),
            style = MaterialTheme.typography.labelLarge,
        )
        Spacer(Modifier.height(8.dp))
        ProgressBar(planned.count { it.done }.toFloat() / planned.size.coerceAtLeast(1), color = AppTheme.colors.success, height = 6.dp)
    }
    Spacer(Modifier.height(Space.gap))
    // Inside the Solve card already: rows run edge to edge of it, no card within a card.
    Column {
        items.forEach { item ->
            RowDivider()
            ProblemRow(item, item.lesson.id in readable, ratings[item.lesson.id], actions)
        }
    }
    if (items.any { it.inPlan == false }) {
        RowDivider()
        Text(
            stringResource(Res.string.problem_extra_about),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(vertical = Space.gap),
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
        Modifier.fillMaxWidth().heightIn(min = 64.dp).then(rowAction),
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
        // "Extra practice" already says the plan left it out; the tier label would repeat that.
        if (item.lesson.tier != Tier.CORE && item.inPlan != false) TierPill(item.lesson.tier)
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
