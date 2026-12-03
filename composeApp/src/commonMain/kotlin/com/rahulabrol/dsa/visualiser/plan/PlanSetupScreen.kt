package com.rahulabrol.dsa.visualiser.plan

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.Duration
import com.rahulabrol.dsa.visualiser.study.SetupState
import com.rahulabrol.dsa.visualiser.study.StartChoice
import com.rahulabrol.dsa.visualiser.study.StudyDays
import com.rahulabrol.dsa.visualiser.study.StudyPlan
import com.rahulabrol.dsa.visualiser.study.dateFrom
import com.rahulabrol.dsa.visualiser.study.lastOffset
import com.rahulabrol.dsa.visualiser.study.problemCount
import com.rahulabrol.dsa.visualiser.study.topicCount
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.Badge
import com.rahulabrol.dsa.visualiser.ui.ChoiceChip
import com.rahulabrol.dsa.visualiser.ui.PrimaryButton
import com.rahulabrol.dsa.visualiser.ui.SectionHeader
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.rememberHaptics
import com.rahulabrol.dsa.visualiser.ui.formatDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.duration_one_month
import visualiser.composeapp.generated.resources.duration_one_year
import visualiser.composeapp.generated.resources.duration_recommended
import visualiser.composeapp.generated.resources.duration_six_months
import visualiser.composeapp.generated.resources.duration_three_months
import visualiser.composeapp.generated.resources.pace_hours
import visualiser.composeapp.generated.resources.pace_minutes
import visualiser.composeapp.generated.resources.plan_overflow
import visualiser.composeapp.generated.resources.plan_summary
import visualiser.composeapp.generated.resources.setup_confirm
import visualiser.composeapp.generated.resources.setup_days
import visualiser.composeapp.generated.resources.setup_duration
import visualiser.composeapp.generated.resources.setup_ends
import visualiser.composeapp.generated.resources.setup_keeps_progress
import visualiser.composeapp.generated.resources.setup_one_month_every_day
import visualiser.composeapp.generated.resources.setup_start
import visualiser.composeapp.generated.resources.setup_title
import visualiser.composeapp.generated.resources.start_next_monday
import visualiser.composeapp.generated.resources.start_today
import visualiser.composeapp.generated.resources.start_tomorrow
import visualiser.composeapp.generated.resources.study_every_day
import visualiser.composeapp.generated.resources.study_weekdays

class SetupActions(
    val selectDuration: (Duration) -> Unit,
    val selectStudyDays: (StudyDays) -> Unit,
    val selectStart: (StartChoice) -> Unit,
    val confirm: () -> Unit,
    val back: () -> Unit,
)

/** Duration cards with a live preview of each plan, then study days and start date. */
@Composable
fun PlanSetupScreen(state: SetupState, today: LocalDate, hasProgress: Boolean, actions: SetupActions) {
    AppScaffold(
        title = stringResource(Res.string.setup_title),
        onBack = actions.back,
        bottomBar = { ConfirmBar(state, today, actions.confirm) },
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(Modifier.contentWidth().padding(horizontal = Space.edge), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionHeader(stringResource(Res.string.setup_duration), Modifier.padding(top = 8.dp))
                Column(Modifier.selectableGroup(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Duration.entries.forEach { duration ->
                        DurationCard(duration, state.previews[duration], selected = duration == state.duration) {
                            actions.selectDuration(duration)
                        }
                    }
                }

                SectionHeader(stringResource(Res.string.setup_days), Modifier.padding(top = Space.gap))
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChoiceChip(stringResource(Res.string.study_every_day), state.studyDays == StudyDays.EVERY_DAY, {
                        actions.selectStudyDays(StudyDays.EVERY_DAY)
                    })
                    ChoiceChip(stringResource(Res.string.study_weekdays), state.studyDays == StudyDays.WEEKDAYS, {
                        actions.selectStudyDays(StudyDays.WEEKDAYS)
                    }, enabled = state.weekdaysAllowed)
                }
                if (!state.weekdaysAllowed) Note(stringResource(Res.string.setup_one_month_every_day))

                SectionHeader(stringResource(Res.string.setup_start), Modifier.padding(top = Space.gap))
                Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StartChoice.entries.forEach { choice ->
                        ChoiceChip(startLabel(choice), state.start == choice, { actions.selectStart(choice) })
                    }
                }
                if (hasProgress) Note(stringResource(Res.string.setup_keeps_progress))
                Spacer(Modifier.height(Space.section))
            }
        }
    }
}

@Composable
private fun Note(text: String) {
    Text(text, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** Pinned at the bottom: when the chosen plan ends, and the button to start it. */
@Composable
private fun ConfirmBar(state: SetupState, today: LocalDate, onConfirm: () -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Column(Modifier.contentWidth().padding(horizontal = Space.edge, vertical = 12.dp)) {
                val plan = state.selected
                if (plan != null) {
                    val end = state.start.dateFrom(today).plus(plan.lastOffset, DateTimeUnit.DAY)
                    Text(
                        stringResource(Res.string.setup_ends, formatDate(end)),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                PrimaryButton(stringResource(Res.string.setup_confirm), onConfirm, Modifier.fillMaxWidth(), enabled = plan != null)
            }
        }
    }
}

@Composable
private fun DurationCard(duration: Duration, preview: StudyPlan?, selected: Boolean, onClick: () -> Unit) {
    val haptics = rememberHaptics()
    val border by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant)
    Surface(
        Modifier
            .fillMaxWidth()
            .selectable(selected = selected, role = Role.RadioButton, onClick = { haptics.tick(); onClick() }),
        shape = MaterialTheme.shapes.large,
        // Selection is shown by the radio button and a thicker border, not by colour alone.
        border = BorderStroke(if (selected) 2.dp else 1.dp, border),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(Modifier.padding(start = 4.dp, end = Space.edge, top = 14.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null, modifier = Modifier.padding(horizontal = 8.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(durationLabel(duration), style = MaterialTheme.typography.titleMedium)
                    if (duration == Duration.SIX_MONTHS) {
                        Spacer(Modifier.width(8.dp))
                        Badge(stringResource(Res.string.duration_recommended), MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.onPrimary)
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text(paceLabel(preview?.dailyMinutes ?: duration.dailyMinutes), style = MaterialTheme.typography.bodyMedium)
                Text(
                    if (preview == null) " " else stringResource(Res.string.plan_summary, preview.topicCount, preview.problemCount),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (preview != null && !preview.fits) {
                    Text(
                        stringResource(Res.string.plan_overflow, preview.overflowDays),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
fun durationLabel(duration: Duration): String = stringResource(
    when (duration) {
        Duration.ONE_MONTH -> Res.string.duration_one_month
        Duration.THREE_MONTHS -> Res.string.duration_three_months
        Duration.SIX_MONTHS -> Res.string.duration_six_months
        Duration.ONE_YEAR -> Res.string.duration_one_year
    },
)

/** "About 45 min a day" below an hour, "About 1.5 h a day" above. */
@Composable
fun paceLabel(minutes: Int): String {
    if (minutes < 60) return stringResource(Res.string.pace_minutes, minutes)
    val halfHours = (minutes + 15) / 30
    val hours = if (halfHours % 2 == 0) "${halfHours / 2}" else "${halfHours / 2}.5"
    return stringResource(Res.string.pace_hours, hours)
}

@Composable
private fun startLabel(choice: StartChoice): String = stringResource(
    when (choice) {
        StartChoice.TODAY -> Res.string.start_today
        StartChoice.TOMORROW -> Res.string.start_tomorrow
        StartChoice.NEXT_MONDAY -> Res.string.start_next_monday
    },
)

@Preview
@Composable
private fun PlanSetupPreview() = AppTheme {
    Surface {
        PlanSetupScreen(SetupState(), LocalDate(2026, 12, 4), hasProgress = false, SetupActions({}, {}, {}, {}, {}))
    }
}
