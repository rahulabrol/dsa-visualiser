package com.rahulabrol.dsa.visualiser.progress

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.DsaCurriculum
import com.rahulabrol.dsa.visualiser.study.ProgressSummary
import com.rahulabrol.dsa.visualiser.study.Rating
import com.rahulabrol.dsa.visualiser.study.StudyCalendar
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.ProgressBar
import com.rahulabrol.dsa.visualiser.ui.ProgressRing
import com.rahulabrol.dsa.visualiser.ui.RowDivider
import com.rahulabrol.dsa.visualiser.ui.SectionHeader
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.ratingLabel
import com.rahulabrol.dsa.visualiser.visualiser.textOf
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.ic_code
import visualiser.composeapp.generated.resources.ic_menu_book
import visualiser.composeapp.generated.resources.ic_schedule
import visualiser.composeapp.generated.resources.percent
import visualiser.composeapp.generated.resources.progress_problems
import visualiser.composeapp.generated.resources.progress_ratings
import visualiser.composeapp.generated.resources.progress_ratings_empty
import visualiser.composeapp.generated.resources.progress_scope_course
import visualiser.composeapp.generated.resources.progress_scope_plan
import visualiser.composeapp.generated.resources.progress_time
import visualiser.composeapp.generated.resources.progress_time_value
import visualiser.composeapp.generated.resources.progress_title
import visualiser.composeapp.generated.resources.progress_topics
import visualiser.composeapp.generated.resources.progress_unit_value
import visualiser.composeapp.generated.resources.progress_units
import visualiser.composeapp.generated.resources.progress_value_of
import visualiser.composeapp.generated.resources.today_progress

/**
 * The Progress tab: the study calendar first, then overall completion, time studied, topics and problems done, how problems
 * went, and each unit's progress. Every bar and ring has its number in words beside it.
 *
 * @param hasPlan whether the numbers cover a plan or (without one) the whole course.
 */
@Composable
fun ProgressScreen(summary: ProgressSummary, calendar: StudyCalendar, hasPlan: Boolean, tabBar: @Composable () -> Unit = {}) {
    AppScaffold(title = stringResource(Res.string.progress_title), largeTitle = true, bottomBar = tabBar) { padding ->
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = Space.edge,
                end = Space.edge,
                top = padding.calculateTopPadding(),
                bottom = padding.calculateBottomPadding() + Space.section,
            ),
            verticalArrangement = Arrangement.spacedBy(Space.gap),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            item { CalendarCard(calendar, Modifier.contentWidth()) }
            item { Overall(summary, hasPlan, Modifier.contentWidth()) }
            item {
                Row(Modifier.contentWidth(), horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                    val hours = summary.minutesStudied / 60
                    Stat(Res.drawable.ic_schedule, stringResource(Res.string.progress_time_value, hours, summary.minutesStudied % 60), stringResource(Res.string.progress_time), Modifier.weight(1f))
                }
            }
            item {
                Row(Modifier.contentWidth(), horizontalArrangement = Arrangement.spacedBy(Space.gap)) {
                    Stat(Res.drawable.ic_menu_book, stringResource(Res.string.progress_value_of, summary.topicsDone, summary.topicsTotal), stringResource(Res.string.progress_topics), Modifier.weight(1f))
                    Stat(Res.drawable.ic_code, stringResource(Res.string.progress_value_of, summary.problemsDone, summary.problemsTotal), stringResource(Res.string.progress_problems), Modifier.weight(1f))
                }
            }
            item { Ratings(summary.ratings, Modifier.contentWidth().padding(top = 8.dp)) }
            if (summary.units.isNotEmpty()) {
                item {
                    Column(Modifier.contentWidth().padding(top = 8.dp)) {
                        SectionHeader(stringResource(Res.string.progress_units))
                        AppCard(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                            summary.units.forEachIndexed { index, unit ->
                                if (index > 0) RowDivider()
                                Column(Modifier.padding(horizontal = Space.edge, vertical = 12.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(textOf(unit.titleKey), style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                                        Text(
                                            stringResource(Res.string.progress_unit_value, unit.done, unit.total),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    ProgressBar(
                                        unit.fraction,
                                        height = 6.dp,
                                        color = if (unit.done == unit.total) AppTheme.colors.success else MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun Overall(summary: ProgressSummary, hasPlan: Boolean, modifier: Modifier) {
    AppCard(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(summary.fraction, size = 96.dp, stroke = 9.dp) {
                Text(stringResource(Res.string.percent, (summary.fraction * 100).toInt()), style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.width(Space.edge + 4.dp))
            Column(Modifier.weight(1f)) {
                Text(stringResource(Res.string.today_progress, summary.tasksDone, summary.tasksTotal), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(if (hasPlan) Res.string.progress_scope_plan else Res.string.progress_scope_course),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Stat(icon: DrawableResource, value: String, label: String, modifier: Modifier) {
    AppCard(modifier.semantics(mergeDescendants = true) {}) {
        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimaryContainer) {
            AppIcon(icon, null, Modifier.padding(6.dp), size = 20.dp)
        }
        Spacer(Modifier.height(10.dp))
        Text(value, style = MaterialTheme.typography.headlineSmall)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** One bar per rating, each labelled with its word and count; hard ones come back on revision days. */
@Composable
private fun Ratings(ratings: Map<Rating, Int>, modifier: Modifier) {
    Column(modifier) {
        SectionHeader(stringResource(Res.string.progress_ratings))
        AppCard(Modifier.fillMaxWidth()) {
            val total = ratings.values.sum()
            if (total == 0) {
                Text(stringResource(Res.string.progress_ratings_empty), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Rating.entries.forEach { rating ->
                        val count = ratings[rating] ?: 0
                        Column(Modifier.semantics(mergeDescendants = true) {}) {
                            Row {
                                Text(ratingLabel(rating), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(count.toString(), style = MaterialTheme.typography.labelLarge)
                            }
                            Spacer(Modifier.height(6.dp))
                            ProgressBar(count.toFloat() / total, height = 6.dp, color = ratingColor(rating))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ratingColor(rating: Rating): Color = when (rating) {
    Rating.SOLVED -> AppTheme.colors.easy
    Rating.SOLVED_WITH_HINTS -> AppTheme.colors.medium
    Rating.NOT_SOLVED -> AppTheme.colors.hard
}

@Preview
@Composable
private fun ProgressPreview() = AppTheme {
    val summary = ProgressSummary.of(
        DsaCurriculum.curriculum,
        setOf("course.theory", "bigo.theory", "bubble.theory", "bubble.p1"),
        mapOf("bubble.p1" to Rating.SOLVED_WITH_HINTS),
        null,
    )
    Surface { ProgressScreen(summary, previewCalendar(), hasPlan = true) }
}
