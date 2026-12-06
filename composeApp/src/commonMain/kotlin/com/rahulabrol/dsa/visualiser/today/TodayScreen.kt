package com.rahulabrol.dsa.visualiser.today

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.DayKind
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.Duration
import com.rahulabrol.dsa.visualiser.study.LessonTask
import com.rahulabrol.dsa.visualiser.study.PlanDay
import com.rahulabrol.dsa.visualiser.study.PlanGenerator
import com.rahulabrol.dsa.visualiser.study.PlanOptions
import com.rahulabrol.dsa.visualiser.study.StudyState
import com.rahulabrol.dsa.visualiser.study.Task
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.DoneToggle
import com.rahulabrol.dsa.visualiser.ui.EmptyState
import com.rahulabrol.dsa.visualiser.ui.IconText
import com.rahulabrol.dsa.visualiser.ui.PrimaryButton
import com.rahulabrol.dsa.visualiser.ui.ProgressRing
import com.rahulabrol.dsa.visualiser.ui.RowDivider
import com.rahulabrol.dsa.visualiser.ui.SecondaryButton
import com.rahulabrol.dsa.visualiser.ui.SectionHeader
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.formatWeekdayDate
import com.rahulabrol.dsa.visualiser.ui.taskIcon
import com.rahulabrol.dsa.visualiser.ui.taskKindLabel
import com.rahulabrol.dsa.visualiser.ui.taskTitle
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import com.rahulabrol.dsa.visualiser.ui.Badge
import visualiser.composeapp.generated.resources.ic_local_fire_department_fill1
import visualiser.composeapp.generated.resources.ic_play_arrow_fill1
import visualiser.composeapp.generated.resources.lesson_soon
import visualiser.composeapp.generated.resources.today_soon_body
import visualiser.composeapp.generated.resources.today_soon_title
import visualiser.composeapp.generated.resources.today_start
import visualiser.composeapp.generated.resources.today_streak
import visualiser.composeapp.generated.resources.today_up_next
import visualiser.composeapp.generated.resources.action_cancel
import visualiser.composeapp.generated.resources.action_watch_named
import visualiser.composeapp.generated.resources.ic_chevron_right
import visualiser.composeapp.generated.resources.ic_edit_calendar
import visualiser.composeapp.generated.resources.ic_play_circle
import visualiser.composeapp.generated.resources.ic_route
import visualiser.composeapp.generated.resources.ic_schedule
import visualiser.composeapp.generated.resources.new_plan_body
import visualiser.composeapp.generated.resources.new_plan_confirm
import visualiser.composeapp.generated.resources.new_plan_title
import visualiser.composeapp.generated.resources.percent
import visualiser.composeapp.generated.resources.task_kind_minutes
import visualiser.composeapp.generated.resources.task_mark_done
import visualiser.composeapp.generated.resources.today_all_done
import visualiser.composeapp.generated.resources.today_behind
import visualiser.composeapp.generated.resources.today_catch_up
import visualiser.composeapp.generated.resources.today_day_of
import visualiser.composeapp.generated.resources.today_empty_action
import visualiser.composeapp.generated.resources.today_empty_body
import visualiser.composeapp.generated.resources.today_empty_title
import visualiser.composeapp.generated.resources.today_finished
import visualiser.composeapp.generated.resources.today_minutes
import visualiser.composeapp.generated.resources.today_new_plan
import visualiser.composeapp.generated.resources.today_progress
import visualiser.composeapp.generated.resources.today_replan
import visualiser.composeapp.generated.resources.today_replan_extend
import visualiser.composeapp.generated.resources.today_replan_overflow
import visualiser.composeapp.generated.resources.today_replan_trim
import visualiser.composeapp.generated.resources.today_rest
import visualiser.composeapp.generated.resources.today_revision
import visualiser.composeapp.generated.resources.today_starts_on
import visualiser.composeapp.generated.resources.today_title
import visualiser.composeapp.generated.resources.today_upcoming
import visualiser.composeapp.generated.resources.today_upcoming_day
import visualiser.composeapp.generated.resources.today_work
import visualiser.composeapp.generated.resources.topic_open

class TodayActions(
    val toggleDone: (taskId: String) -> Unit,
    val watch: (algorithmId: String) -> Unit,
    val openTask: (Task) -> Unit,
    /** Opens the task's content directly: the lesson, the visualiser or the problem. */
    val start: (Task) -> Unit,
    val replan: () -> Unit,
    val acceptReplan: (trim: Boolean) -> Unit,
    val dismissReplan: () -> Unit,
    val newPlan: () -> Unit,
)

/**
 * The home tab. It leads with one clear next step ("Up next" and a Start button, with the
 * streak), then today's work (ready tasks first, unwritten ones grouped below), the plan's
 * overall progress, and what comes next. Missed work is reported plainly with a way to re-plan.
 * Without a plan it invites the learner to make one.
 *
 * @param visualiserFor the algorithm a task's "Watch" lesson can open now, if any.
 * @param hasContent whether the task has something to open yet (else "coming soon").
 * @param tabBar the app's bottom bar, drawn by this screen's scaffold.
 */
@Composable
fun TodayScreen(
    state: StudyState,
    visualiserFor: (Task) -> String?,
    hasContent: (Task) -> Boolean,
    actions: TodayActions,
    tabBar: @Composable () -> Unit = {},
) {
    val plan = state.plan
    var confirmNewPlan by rememberSaveable { mutableStateOf(false) }
    AppScaffold(
        title = stringResource(Res.string.today_title),
        largeTitle = true,
        actions = {
            if (plan != null) {
                IconButton({ confirmNewPlan = true }) { AppIcon(Res.drawable.ic_edit_calendar, stringResource(Res.string.today_new_plan)) }
            }
        },
        bottomBar = tabBar,
    ) { padding ->
        if (plan == null) {
            Column(Modifier.fillMaxSize().padding(padding), horizontalAlignment = Alignment.CenterHorizontally) {
                EmptyState(
                    icon = Res.drawable.ic_route,
                    title = stringResource(Res.string.today_empty_title),
                    body = stringResource(Res.string.today_empty_body),
                    modifier = Modifier.contentWidth().padding(top = 24.dp),
                ) { PrimaryButton(stringResource(Res.string.today_empty_action), actions.newPlan) }
            }
            return@AppScaffold
        }
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Space.edge,
                end = Space.edge,
                top = padding.calculateTopPadding() + 4.dp,
                bottom = padding.calculateBottomPadding() + Space.section,
            ),
            verticalArrangement = Arrangement.spacedBy(Space.gap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            val next = state.nextTask(hasContent)
            if (next != null) item { NextCard(next, state.calendar.streak, actions.start, Modifier.contentWidth()) }
            if (state.behind > 0 && !state.finished) item { BehindCard(state.behind, actions.replan, Modifier.contentWidth()) }
            item {
                Column(Modifier.contentWidth().padding(top = 8.dp)) {
                    if (state.finished) {
                        AppCard(Modifier.fillMaxWidth()) { Text(stringResource(Res.string.today_finished), style = MaterialTheme.typography.bodyLarge) }
                    } else {
                        TodayWork(state, visualiserFor, hasContent, actions)
                    }
                }
            }
            // Overall progress comes after today's work: useful, but not the first thing to see.
            item { PlanCard(state, plan.options.totalDays, Modifier.contentWidth().padding(top = 8.dp)) }
            val upcoming = state.upcoming(5)
            if (upcoming.isNotEmpty() && !state.finished) {
                item {
                    Column(Modifier.contentWidth().padding(top = 8.dp)) {
                        SectionHeader(stringResource(Res.string.today_upcoming))
                        AppCard(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                            upcoming.forEachIndexed { index, day ->
                                if (index > 0) RowDivider()
                                UpcomingRow(state, day)
                            }
                        }
                    }
                }
            }
        }
    }

    state.replanOffer?.let { offer ->
        AlertDialog(
            onDismissRequest = actions.dismissReplan,
            text = { Text(stringResource(Res.string.today_replan_overflow, offer.extend.overflowDays)) },
            confirmButton = { TextButton({ actions.acceptReplan(true) }) { Text(stringResource(Res.string.today_replan_trim)) } },
            dismissButton = { TextButton({ actions.acceptReplan(false) }) { Text(stringResource(Res.string.today_replan_extend)) } },
        )
    }
    if (confirmNewPlan) {
        AlertDialog(
            onDismissRequest = { confirmNewPlan = false },
            title = { Text(stringResource(Res.string.new_plan_title)) },
            text = { Text(stringResource(Res.string.new_plan_body)) },
            confirmButton = {
                TextButton({
                    confirmNewPlan = false
                    actions.newPlan()
                }) { Text(stringResource(Res.string.new_plan_confirm)) }
            },
            dismissButton = { TextButton({ confirmNewPlan = false }) { Text(stringResource(Res.string.action_cancel)) } },
        )
    }
}

/** One clear next step: what it is, how long, a Start button, and the current streak. */
@Composable
private fun NextCard(task: Task, streak: Int, onStart: (Task) -> Unit, modifier: Modifier) {
    val scheme = MaterialTheme.colorScheme
    AppCard(modifier, outline = scheme.primary) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(Res.string.today_up_next),
                style = MaterialTheme.typography.labelLarge,
                color = scheme.primary,
                modifier = Modifier.weight(1f),
            )
            if (streak > 0) {
                // The flame and the words carry it; colour only adds to it.
                IconText(
                    Res.drawable.ic_local_fire_department_fill1,
                    stringResource(Res.string.today_streak, streak),
                    color = AppTheme.colors.medium,
                )
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(taskTitle(task), style = MaterialTheme.typography.titleLarge, modifier = Modifier.semantics { heading() })
        Spacer(Modifier.height(4.dp))
        IconText(taskIcon(task), stringResource(Res.string.task_kind_minutes, taskKindLabel(task), task.minutes))
        Spacer(Modifier.height(Space.edge))
        PrimaryButton(stringResource(Res.string.today_start), { onStart(task) }, Modifier.fillMaxWidth(), icon = Res.drawable.ic_play_arrow_fill1)
    }
}

/** Where you are: a ring with the percentage, the day, and the count in words. */
@Composable
private fun PlanCard(state: StudyState, totalDays: Int, modifier: Modifier) {
    val fraction = if (state.totalTasks == 0) 0f else state.doneTasks.toFloat() / state.totalTasks
    AppCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(fraction, size = 56.dp, stroke = 6.dp) {
                Text(stringResource(Res.string.percent, (fraction * 100).toInt()), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(Space.edge))
            Column(Modifier.weight(1f)) {
                val start = state.start
                Text(
                    when {
                        state.offset < 0 && start != null -> stringResource(Res.string.today_starts_on, formatWeekdayDate(start))
                        else -> stringResource(Res.string.today_day_of, minOf(state.offset + 1, totalDays), totalDays)
                    },
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() },
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    stringResource(Res.string.today_progress, state.doneTasks, state.totalTasks),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun BehindCard(count: Int, onReplan: () -> Unit, modifier: Modifier) {
    AppCard(modifier, color = AppTheme.colors.mediumContainer) {
        Row(verticalAlignment = Alignment.Top) {
            AppIcon(Res.drawable.ic_schedule, null, tint = AppTheme.colors.medium)
            Spacer(Modifier.width(12.dp))
            Column {
                Text(stringResource(Res.string.today_behind, count), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(10.dp))
                SecondaryButton(stringResource(Res.string.today_replan), onReplan)
            }
        }
    }
}

@Composable
private fun TodayWork(state: StudyState, visualiserFor: (Task) -> String?, hasContent: (Task) -> Boolean, actions: TodayActions) {
    val day = state.todayPlan
    SectionHeader(stringResource(Res.string.today_work)) {
        if (day != null && day.tasks.isNotEmpty() && state.offset >= 0) {
            IconText(Res.drawable.ic_schedule, stringResource(Res.string.today_minutes, day.minutes))
        }
    }
    AppCard(Modifier.fillMaxWidth().animateContentSize(), padding = PaddingValues(0.dp)) {
        when {
            day == null || state.offset < 0 -> {
                val next = state.nextStudyDay?.let { state.dateOf(it.offset) }
                if (next != null) CardText(stringResource(Res.string.today_rest, formatWeekdayDate(next)))
            }
            day.kind == DayKind.REVISION -> CardText(stringResource(Res.string.today_revision))
            day.kind == DayKind.CATCH_UP -> CardText(stringResource(Res.string.today_catch_up))
            else -> {
                // Ready tasks first. Unwritten ones follow as their own group, clearly marked, so
                // day one doesn't look like it's all "coming soon" work.
                val (ready, soon) = day.tasks.partition(hasContent)
                ready.forEachIndexed { index, task ->
                    if (index > 0) RowDivider(inset = 60.dp)
                    TaskRow(task, task.id in state.done, visualiserFor(task), hasContent = true, actions = actions)
                }
                if (soon.isNotEmpty()) {
                    if (ready.isNotEmpty()) RowDivider()
                    SoonHeader()
                    soon.forEach { task ->
                        RowDivider(inset = 60.dp)
                        TaskRow(task, task.id in state.done, visualiser = null, hasContent = false, actions = actions)
                    }
                }
                if (day.tasks.all { it.id in state.done }) {
                    RowDivider()
                    CardText(stringResource(Res.string.today_all_done))
                }
            }
        }
    }
}

/** Heads the group of tasks whose lessons are still being written, and says what to do. */
@Composable
private fun SoonHeader() {
    val scheme = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().padding(start = Space.edge, end = Space.edge, top = 14.dp, bottom = 10.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(Res.string.today_soon_title), style = MaterialTheme.typography.titleSmall)
            Badge(stringResource(Res.string.lesson_soon), scheme.surfaceContainerHigh, scheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(2.dp))
        Text(stringResource(Res.string.today_soon_body), style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
    }
}

@Composable
private fun CardText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(Space.edge))
}

/**
 * A task: the round toggle ticks it; the rest of the row opens it (its topic at the right step,
 * or the problem). Tasks without content yet (and unit tests, which have no screen) only tick.
 */
@Composable
private fun TaskRow(task: Task, done: Boolean, visualiser: String?, hasContent: Boolean, actions: TodayActions) {
    val title = taskTitle(task)
    val opens = task is LessonTask && hasContent
    val rowModifier = if (opens) {
        Modifier.clickable(role = Role.Button, onClickLabel = stringResource(Res.string.topic_open, title)) { actions.openTask(task) }
    } else {
        Modifier
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).then(rowModifier).padding(start = 6.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DoneToggle(done, { actions.toggleDone(task.id) }, stringResource(Res.string.task_mark_done, title))
        Spacer(Modifier.width(6.dp))
        Column(Modifier.weight(1f).padding(vertical = 10.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (done) TextDecoration.LineThrough else null,
                color = if (done || !hasContent) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            IconText(
                taskIcon(task),
                // "Coming soon" is said once, in the group's header, not on every row.
                stringResource(Res.string.task_kind_minutes, taskKindLabel(task), task.minutes),
            )
        }
        when {
            visualiser != null -> IconButton({ actions.watch(visualiser) }) {
                AppIcon(Res.drawable.ic_play_circle, stringResource(Res.string.action_watch_named, title), tint = MaterialTheme.colorScheme.primary)
            }
            opens -> AppIcon(Res.drawable.ic_chevron_right, null, Modifier.padding(end = 4.dp), tint = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
private fun UpcomingRow(state: StudyState, day: PlanDay) {
    val date = state.dateOf(day.offset) ?: return
    Text(
        stringResource(Res.string.today_upcoming_day, formatWeekdayDate(date), day.tasks.size, day.minutes),
        style = MaterialTheme.typography.bodyMedium,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Space.edge, vertical = 14.dp),
    )
}

@Preview
@Composable
private fun TodayPreview() = AppTheme {
    val plan = PlanGenerator.generate(DsaCurriculum.curriculum, PlanOptions.of(Duration.SIX_MONTHS))
    val state = StudyState(plan = plan, start = LocalDate(2026, 12, 1), today = LocalDate(2026, 12, 4), done = setOf("course.theory"))
    Surface { TodayScreen(state, { null }, { false }, TodayActions({}, {}, {}, {}, {}, {}, {}, {})) }
}

@Preview
@Composable
private fun TodayEmptyPreview() = AppTheme {
    Surface { TodayScreen(StudyState(today = LocalDate(2026, 12, 4)), { null }, { false }, TodayActions({}, {}, {}, {}, {}, {}, {}, {})) }
}
