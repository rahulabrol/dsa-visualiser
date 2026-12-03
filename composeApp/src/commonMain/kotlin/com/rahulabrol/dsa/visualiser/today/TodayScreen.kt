package com.rahulabrol.dsa.visualiser.today

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.DayKind
import com.rahulabrol.dsa.visualiser.study.LessonTask
import com.rahulabrol.dsa.visualiser.study.Duration
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.PlanDay
import com.rahulabrol.dsa.visualiser.study.PlanGenerator
import com.rahulabrol.dsa.visualiser.study.PlanOptions
import com.rahulabrol.dsa.visualiser.study.StudyState
import com.rahulabrol.dsa.visualiser.study.Task
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.formatWeekdayDate
import com.rahulabrol.dsa.visualiser.ui.taskTitle
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.action_cancel
import visualiser.composeapp.generated.resources.new_plan_body
import visualiser.composeapp.generated.resources.new_plan_confirm
import visualiser.composeapp.generated.resources.new_plan_title
import visualiser.composeapp.generated.resources.roadmap_watch
import visualiser.composeapp.generated.resources.task_coming_soon
import visualiser.composeapp.generated.resources.task_mark_done
import visualiser.composeapp.generated.resources.task_minutes
import visualiser.composeapp.generated.resources.topic_open
import visualiser.composeapp.generated.resources.today_all_done
import visualiser.composeapp.generated.resources.today_behind
import visualiser.composeapp.generated.resources.today_catch_up
import visualiser.composeapp.generated.resources.today_day_of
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
import visualiser.composeapp.generated.resources.today_roadmap
import visualiser.composeapp.generated.resources.today_starts_on
import visualiser.composeapp.generated.resources.today_title
import visualiser.composeapp.generated.resources.today_upcoming
import visualiser.composeapp.generated.resources.today_upcoming_day

class TodayActions(
    val toggleDone: (taskId: String) -> Unit,
    val watch: (algorithmId: String) -> Unit,
    val openTask: (Task) -> Unit,
    val replan: () -> Unit,
    val acceptReplan: (trim: Boolean) -> Unit,
    val dismissReplan: () -> Unit,
    val openRoadmap: () -> Unit,
    val newPlan: () -> Unit,
)

/**
 * Home once a plan exists: where you are, today's tasks, and what comes next. Missed work is
 * reported plainly with a way to re-plan; there are no streaks to lose.
 *
 * @param visualiserFor the algorithm a task's "Watch" lesson can open now, if any.
 * @param hasContent whether the task has something to open yet (else "coming soon").
 */
@Composable
fun TodayScreen(state: StudyState, visualiserFor: (Task) -> String?, hasContent: (Task) -> Boolean, actions: TodayActions) {
    val plan = state.plan ?: return
    var confirmNewPlan by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().safeContentPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(Modifier.contentWidth().padding(horizontal = 8.dp).heightIn(min = 56.dp), verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.weight(1f))
            TextButton(actions.openRoadmap) { Text(stringResource(Res.string.today_roadmap)) }
            TextButton({ confirmNewPlan = true }) { Text(stringResource(Res.string.today_new_plan)) }
        }
        LazyColumn(
            Modifier.weight(1f).contentWidth().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item { Header(state, plan.options.totalDays) }
            if (state.behind > 0 && !state.finished) item { BehindBanner(state.behind, actions.replan) }
            item {
                when {
                    state.finished -> Message(stringResource(Res.string.today_finished))
                    else -> TodayCard(state, visualiserFor, hasContent, actions)
                }
            }
            val upcoming = state.upcoming(5)
            if (upcoming.isNotEmpty() && !state.finished) {
                item {
                    Text(
                        stringResource(Res.string.today_upcoming),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(top = 8.dp).semantics { heading() },
                    )
                }
                items(upcoming, key = { it.offset }) { day -> UpcomingRow(state, day) }
            }
            item { Spacer(Modifier.height(24.dp)) }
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

@Composable
private fun Header(state: StudyState, totalDays: Int) {
    Column(Modifier.padding(top = 4.dp)) {
        val start = state.start
        Text(
            when {
                state.offset < 0 && start != null -> stringResource(Res.string.today_starts_on, formatWeekdayDate(start))
                else -> stringResource(Res.string.today_day_of, minOf(state.offset + 1, totalDays), totalDays)
            },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.semantics { heading() },
        )
        Spacer(Modifier.height(10.dp))
        val fraction by animateFloatAsState(if (state.totalTasks == 0) 0f else state.doneTasks.toFloat() / state.totalTasks)
        LinearProgressIndicator(
            progress = { fraction },
            modifier = Modifier.fillMaxWidth().height(8.dp),
            drawStopIndicator = {},
        )
        Spacer(Modifier.height(6.dp))
        // The number is always spelled out next to the bar.
        Text(
            stringResource(Res.string.today_progress, state.doneTasks, state.totalTasks),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BehindBanner(count: Int, onReplan: () -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.secondaryContainer) {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text(stringResource(Res.string.today_behind, count), style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            OutlinedButton(onReplan) { Text(stringResource(Res.string.today_replan)) }
        }
    }
}

@Composable
private fun TodayCard(state: StudyState, visualiserFor: (Task) -> String?, hasContent: (Task) -> Boolean, actions: TodayActions) {
    val day = state.todayPlan
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = Modifier.fillMaxWidth().animateContentSize(),
    ) {
        Column(Modifier.padding(vertical = 12.dp)) {
            Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(Res.string.today_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f).semantics { heading() },
                )
                if (day != null && day.tasks.isNotEmpty()) {
                    Text(
                        stringResource(Res.string.today_minutes, day.minutes),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            when {
                day == null || state.offset < 0 -> {
                    val next = state.nextStudyDay?.let { state.dateOf(it.offset) }
                    if (next != null) CardText(stringResource(Res.string.today_rest, formatWeekdayDate(next)))
                }
                day.kind == DayKind.REVISION -> CardText(stringResource(Res.string.today_revision))
                day.kind == DayKind.CATCH_UP -> CardText(stringResource(Res.string.today_catch_up))
                else -> {
                    day.tasks.forEach { task -> TaskRow(task, task.id in state.done, visualiserFor(task), hasContent(task), actions) }
                    if (day.tasks.all { it.id in state.done }) CardText(stringResource(Res.string.today_all_done))
                }
            }
        }
    }
}

@Composable
private fun CardText(text: String) {
    Text(text, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
}

/**
 * A task: the checkbox ticks it; the rest of the row opens its topic at the right tab. Unit
 * tests have no screen yet, so their whole row ticks.
 */
@Composable
private fun TaskRow(task: Task, done: Boolean, visualiser: String?, hasContent: Boolean, actions: TodayActions) {
    val title = taskTitle(task)
    val markLabel = stringResource(Res.string.task_mark_done, title)
    val opensTopic = task is LessonTask
    val rowAction = if (opensTopic) {
        Modifier.clickable(role = Role.Button, onClickLabel = stringResource(Res.string.topic_open, title)) { actions.openTask(task) }
    } else {
        Modifier.toggleable(value = done, role = Role.Checkbox, onValueChange = { actions.toggleDone(task.id) })
            .semantics { contentDescription = markLabel }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .then(rowAction)
            .padding(start = 4.dp, end = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(
            checked = done,
            onCheckedChange = if (opensTopic) ({ actions.toggleDone(task.id) }) else null,
            // An interactive checkbox brings its own 48dp touch area; pad the plain one to match.
            modifier = if (opensTopic) Modifier.semantics { contentDescription = markLabel } else Modifier.padding(horizontal = 12.dp),
        )
        Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                textDecoration = if (done) TextDecoration.LineThrough else null,
                color = if (done) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
            Text(
                if (hasContent) {
                    stringResource(Res.string.task_minutes, task.minutes)
                } else {
                    stringResource(Res.string.task_coming_soon, task.minutes)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (visualiser != null) {
            TextButton({ actions.watch(visualiser) }) { Text(stringResource(Res.string.roadmap_watch)) }
        }
    }
}

@Composable
private fun UpcomingRow(state: StudyState, day: PlanDay) {
    val date = state.dateOf(day.offset) ?: return
    Text(
        stringResource(Res.string.today_upcoming_day, formatWeekdayDate(date), day.tasks.size, day.minutes),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun Message(text: String) {
    Surface(shape = RoundedCornerShape(16.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Text(text, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.fillMaxWidth().padding(16.dp))
    }
}

@Preview
@Composable
private fun TodayPreview() = AppTheme {
    val plan = PlanGenerator.generate(DsaCurriculum.curriculum, PlanOptions.of(Duration.SIX_MONTHS))
    val state = StudyState(plan = plan, start = LocalDate(2026, 12, 1), today = LocalDate(2026, 12, 4), done = setOf("course.theory"))
    Surface { TodayScreen(state, { null }, { false }, TodayActions({}, {}, {}, {}, {}, {}, {}, {})) }
}
