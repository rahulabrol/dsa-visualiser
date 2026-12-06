package com.rahulabrol.dsa.visualiser.progress

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.rahulabrol.dsa.visualiser.study.DayStatus
import com.rahulabrol.dsa.visualiser.study.StudyCalendar
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.formatDate
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.isoDayNumber
import kotlinx.datetime.plus
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.calendar_day_status
import visualiser.composeapp.generated.resources.calendar_finish
import visualiser.composeapp.generated.resources.calendar_legend_missed
import visualiser.composeapp.generated.resources.calendar_legend_planned
import visualiser.composeapp.generated.resources.calendar_legend_studied
import visualiser.composeapp.generated.resources.calendar_legend_today
import visualiser.composeapp.generated.resources.calendar_missed
import visualiser.composeapp.generated.resources.calendar_month_year
import visualiser.composeapp.generated.resources.calendar_next
import visualiser.composeapp.generated.resources.calendar_no_plan
import visualiser.composeapp.generated.resources.calendar_previous
import visualiser.composeapp.generated.resources.calendar_start
import visualiser.composeapp.generated.resources.calendar_status_finish
import visualiser.composeapp.generated.resources.calendar_status_missed
import visualiser.composeapp.generated.resources.calendar_status_planned
import visualiser.composeapp.generated.resources.calendar_status_start
import visualiser.composeapp.generated.resources.calendar_status_studied
import visualiser.composeapp.generated.resources.calendar_status_today
import visualiser.composeapp.generated.resources.calendar_streak
import visualiser.composeapp.generated.resources.calendar_studied
import visualiser.composeapp.generated.resources.calendar_today
import visualiser.composeapp.generated.resources.ic_check
import visualiser.composeapp.generated.resources.ic_check_circle_fill1
import visualiser.composeapp.generated.resources.ic_chevron_right
import visualiser.composeapp.generated.resources.ic_close
import visualiser.composeapp.generated.resources.ic_local_fire_department_fill1
import visualiser.composeapp.generated.resources.months_full
import visualiser.composeapp.generated.resources.weekdays_short

/** Weeks shown per month: always six, so the card keeps its height when you change month. */
private const val WEEKS = 6
private val MaxCircle = 40.dp
private val CaptionHeight = 14.dp

/** A month as `year * 12 + monthIndex`, so months can be counted and paged through. */
private fun monthKey(date: LocalDate) = date.year * 12 + date.month.ordinal
private fun firstOfMonth(key: Int) = LocalDate(key / 12, key % 12 + 1, 1)
private fun LocalDate.epoch() = toEpochDays().toLong()

/**
 * The study calendar: your streak and totals, then a month you can swipe through. Studied days
 * are green with a tick, missed days red with a cross (shape as well as colour), today has a
 * ring, planned days a dot, and the plan's first and last days are labelled.
 */
@Composable
fun CalendarCard(calendar: StudyCalendar, modifier: Modifier = Modifier) {
    val today = LocalDate.fromEpochDays(calendar.today)
    val firstMonth = monthKey(LocalDate.fromEpochDays(calendar.range.first))
    val lastMonth = monthKey(LocalDate.fromEpochDays(calendar.range.last))
    val todayPage = monthKey(today) - firstMonth
    val pager = rememberPagerState(initialPage = todayPage) { lastMonth - firstMonth + 1 }
    val scope = rememberCoroutineScope()
    val months = stringArrayResource(Res.array.months_full)

    AppCard(modifier) {
        Stats(calendar)
        Spacer(Modifier.height(18.dp))

        // Month header: name on the left, Today and arrows on the right.
        val shown = firstOfMonth(firstMonth + pager.currentPage)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                stringResource(Res.string.calendar_month_year, months.getOrElse(shown.month.ordinal) { "" }, shown.year),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f).semantics { heading() },
            )
            AnimatedVisibility(pager.currentPage != todayPage, enter = fadeIn(), exit = fadeOut()) {
                TextButton({ scope.launch { pager.animateScrollToPage(todayPage) } }) {
                    Text(stringResource(Res.string.calendar_today))
                }
            }
            IconButton(
                { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
                enabled = pager.currentPage > 0,
            ) { AppIcon(Res.drawable.ic_chevron_right, stringResource(Res.string.calendar_previous), Modifier.rotate(180f)) }
            IconButton(
                { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
                enabled = pager.currentPage < pager.pageCount - 1,
            ) { AppIcon(Res.drawable.ic_chevron_right, stringResource(Res.string.calendar_next)) }
        }
        Spacer(Modifier.height(8.dp))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val column = maxWidth / 7
            val circle = min(column - 4.dp, MaxCircle)
            Column {
                WeekdayHeader()
                Spacer(Modifier.height(6.dp))
                HorizontalPager(pager, Modifier.fillMaxWidth().height((circle + CaptionHeight + 6.dp) * WEEKS)) { page ->
                    MonthGrid(firstOfMonth(firstMonth + page), calendar, circle)
                }
            }
        }

        if (calendar.start == null) {
            Text(
                stringResource(Res.string.calendar_no_plan),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Legend()
    }
}

/** Streak, days studied and days missed, each with its own icon and word. */
@Composable
private fun Stats(calendar: StudyCalendar) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Stat(Res.drawable.ic_local_fire_department_fill1, calendar.streak, Res.string.calendar_streak, AppTheme.colors.medium, AppTheme.colors.mediumContainer, Modifier.weight(1f))
        Stat(Res.drawable.ic_check_circle_fill1, calendar.daysStudied, Res.string.calendar_studied, AppTheme.colors.success, AppTheme.colors.successContainer, Modifier.weight(1f))
        Stat(Res.drawable.ic_close, calendar.daysMissed, Res.string.calendar_missed, MaterialTheme.colorScheme.error, MaterialTheme.colorScheme.errorContainer, Modifier.weight(1f))
    }
}

@Composable
private fun Stat(icon: DrawableResource, value: Int, label: StringResource, tint: Color, container: Color, modifier: Modifier) {
    Surface(modifier.semantics(mergeDescendants = true) {}, shape = MaterialTheme.shapes.medium, color = container.copy(alpha = 0.55f)) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                AppIcon(icon, null, size = 18.dp, tint = tint)
                Spacer(Modifier.width(6.dp))
                Text(value.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Text(label.let { stringResource(it) }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
        }
    }
}

@Composable
private fun WeekdayHeader() {
    val names = stringArrayResource(Res.array.weekdays_short)
    Row(Modifier.fillMaxWidth().clearAndSetSemantics {}) {
        names.forEach { name ->
            Text(
                name,
                Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** One month, Monday first, in six rows of seven. */
@Composable
private fun MonthGrid(first: LocalDate, calendar: StudyCalendar, circle: Dp) {
    val lead = first.dayOfWeek.isoDayNumber - 1
    val length = (first.plus(1, DateTimeUnit.MONTH).epoch() - first.epoch()).toInt()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        repeat(WEEKS) { week ->
            Row(Modifier.fillMaxWidth()) {
                repeat(7) { weekday ->
                    val dayOfMonth = week * 7 + weekday - lead + 1
                    Box(Modifier.weight(1f), contentAlignment = Alignment.TopCenter) {
                        if (dayOfMonth in 1..length) {
                            val day = first.epoch() + dayOfMonth - 1
                            // Studied days next to each other (in the same week) join into one band.
                            val studied = calendar.status(day) == DayStatus.STUDIED
                            val joinLeft = studied && weekday > 0 && dayOfMonth > 1 && calendar.status(day - 1) == DayStatus.STUDIED
                            val joinRight = studied && weekday < 6 && dayOfMonth < length && calendar.status(day + 1) == DayStatus.STUDIED
                            DayCell(day, dayOfMonth, calendar, circle, joinLeft, joinRight)
                        } else {
                            Spacer(Modifier.height(circle + CaptionHeight))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(day: Long, dayOfMonth: Int, calendar: StudyCalendar, circle: Dp, joinLeft: Boolean, joinRight: Boolean) {
    val status = calendar.status(day)
    val isToday = day == calendar.today
    val isStart = day == calendar.start
    val isFinish = day == calendar.end
    val success = AppTheme.colors.success
    val band = success.copy(alpha = 0.22f)
    val scheme = MaterialTheme.colorScheme

    val (fill, text) = when (status) {
        // The surface colour reads well on the success green in both light and dark themes.
        DayStatus.STUDIED -> success to scheme.surface
        DayStatus.MISSED -> scheme.errorContainer to scheme.onErrorContainer
        DayStatus.TODAY -> Color.Transparent to scheme.primary
        DayStatus.PLANNED -> Color.Transparent to scheme.onSurface
        DayStatus.FREE -> Color.Transparent to scheme.onSurfaceVariant.copy(alpha = 0.7f)
    }

    val description = dayDescription(day, status, isStart, isFinish)
    Column(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(circle)
                .drawBehind {
                    // The band runs from this cell's centre to the neighbour's, behind the circles.
                    val h = circle.toPx()
                    val half = size.width / 2
                    if (joinLeft) drawRect(band, Offset(0f, 0f), Size(half, h))
                    if (joinRight) drawRect(band, Offset(half, 0f), Size(half, h))
                },
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier
                    .size(circle)
                    .clip(CircleShape)
                    .background(fill)
                    .then(
                        when {
                            isToday -> Modifier.border(2.dp, scheme.primary, CircleShape)
                            else -> Modifier
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    dayOfMonth.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (status == DayStatus.FREE) FontWeight.Normal else FontWeight.SemiBold,
                    color = text,
                )
            }
            when (status) {
                DayStatus.STUDIED -> Badge(Res.drawable.ic_check, scheme.surface, success, circle)
                DayStatus.MISSED -> Badge(Res.drawable.ic_close, scheme.error, scheme.onError, circle)
                else -> Unit
            }
        }
        Box(Modifier.height(CaptionHeight), contentAlignment = Alignment.Center) {
            when {
                isStart || isFinish -> Text(
                    stringResource(if (isStart) Res.string.calendar_start else Res.string.calendar_finish),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = scheme.primary,
                    maxLines = 1,
                )
                status == DayStatus.PLANNED || status == DayStatus.TODAY ->
                    Box(Modifier.size(5.dp).clip(CircleShape).background(scheme.primary.copy(alpha = 0.6f)))
            }
        }
    }
}

/** A small round mark on the circle's lower right: a tick or a cross, so colour is never the only cue. */
@Composable
private fun Badge(icon: DrawableResource, container: Color, content: Color, circle: Dp) {
    val size = (circle.value * 0.45f).coerceIn(15f, 18f).dp
    Box(
        Modifier
            .offset(x = circle / 2 - size / 3, y = circle / 2 - size / 3)
            .size(size)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(1.5.dp)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center,
    ) {
        AppIcon(icon, null, size = size - 5.dp, tint = content)
    }
}

@Composable
private fun dayDescription(day: Long, status: DayStatus, isStart: Boolean, isFinish: Boolean): String {
    val date = formatDate(LocalDate.fromEpochDays(day))
    val words = listOfNotNull(
        when (status) {
            DayStatus.STUDIED -> stringResource(Res.string.calendar_status_studied)
            DayStatus.MISSED -> stringResource(Res.string.calendar_status_missed)
            DayStatus.TODAY -> stringResource(Res.string.calendar_status_today)
            DayStatus.PLANNED -> stringResource(Res.string.calendar_status_planned)
            DayStatus.FREE -> null
        },
        if (isStart) stringResource(Res.string.calendar_status_start) else null,
        if (isFinish) stringResource(Res.string.calendar_status_finish) else null,
    )
    return words.fold(date) { text, word -> stringResource(Res.string.calendar_day_status, text, word) }
}

/** What each mark means, drawn the same way as in the grid. */
@Composable
private fun Legend() {
    val scheme = MaterialTheme.colorScheme
    val success = AppTheme.colors.success
    FlowRow(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        LegendItem(Res.string.calendar_legend_studied) {
            MiniDot(success) { AppIcon(Res.drawable.ic_check, null, size = 10.dp, tint = scheme.surface) }
        }
        LegendItem(Res.string.calendar_legend_missed) {
            MiniDot(scheme.error) { AppIcon(Res.drawable.ic_close, null, size = 10.dp, tint = scheme.onError) }
        }
        LegendItem(Res.string.calendar_legend_today) {
            Box(Modifier.size(14.dp).border(2.dp, scheme.primary, CircleShape))
        }
        LegendItem(Res.string.calendar_legend_planned) {
            Box(Modifier.size(14.dp), contentAlignment = Alignment.Center) {
                Box(Modifier.size(5.dp).clip(CircleShape).background(scheme.primary.copy(alpha = 0.6f)))
            }
        }
    }
}

@Composable
private fun MiniDot(color: Color, content: @Composable () -> Unit) {
    Box(Modifier.size(14.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) { content() }
}

@Composable
private fun LegendItem(label: StringResource, mark: @Composable () -> Unit) {
    Row(Modifier.semantics(mergeDescendants = true) {}, verticalAlignment = Alignment.CenterVertically) {
        mark()
        Spacer(Modifier.width(6.dp))
        Text(stringResource(label), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/** A plan that started 12 days ago on a weekday schedule, with a few misses. */
internal fun previewCalendar(today: LocalDate = LocalDate(2026, 12, 6)): StudyCalendar {
    val t = today.epoch()
    val start = t - 12
    val planned = (0..60).map { start + it }.filter { LocalDate.fromEpochDays(it).dayOfWeek.isoDayNumber <= 5 }.toSet()
    val studied = setOf(start, start + 1, start + 2, start + 4, start + 7, start + 8, start + 9, start + 10, start + 11)
    return StudyCalendar(today = t, start = start, end = start + 60, studied = studied, planned = planned)
}

@Preview
@Composable
private fun CalendarCardPreview() = AppTheme {
    Surface { CalendarCard(previewCalendar(), Modifier.padding(16.dp)) }
}

@Preview
@Composable
private fun CalendarCardDarkPreview() = AppTheme(dark = true) {
    Surface { CalendarCard(previewCalendar(), Modifier.padding(16.dp)) }
}
