package com.rahulabrol.dsa.visualiser.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.study.LessonKind
import com.rahulabrol.dsa.visualiser.study.LessonTask
import com.rahulabrol.dsa.visualiser.study.Rating
import com.rahulabrol.dsa.visualiser.study.Task
import com.rahulabrol.dsa.visualiser.study.Tier
import com.rahulabrol.dsa.visualiser.study.UnitTestTask
import com.rahulabrol.dsa.visualiser.study.weekday
import com.rahulabrol.dsa.visualiser.visualiser.textOf
import kotlinx.datetime.LocalDate
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.date_day_month
import visualiser.composeapp.generated.resources.ic_code
import visualiser.composeapp.generated.resources.ic_emoji_events_fill1
import visualiser.composeapp.generated.resources.ic_menu_book
import visualiser.composeapp.generated.resources.ic_play_circle
import visualiser.composeapp.generated.resources.ic_quiz
import visualiser.composeapp.generated.resources.task_kind_practice
import visualiser.composeapp.generated.resources.task_kind_problem
import visualiser.composeapp.generated.resources.task_kind_theory
import visualiser.composeapp.generated.resources.task_kind_unit_test
import visualiser.composeapp.generated.resources.task_kind_visual
import visualiser.composeapp.generated.resources.date_weekday_day_month
import visualiser.composeapp.generated.resources.months_short
import visualiser.composeapp.generated.resources.rating_not_solved
import visualiser.composeapp.generated.resources.rating_solved
import visualiser.composeapp.generated.resources.rating_solved_with_hints
import visualiser.composeapp.generated.resources.task_practice
import visualiser.composeapp.generated.resources.task_problem
import visualiser.composeapp.generated.resources.task_theory
import visualiser.composeapp.generated.resources.task_unit_test
import visualiser.composeapp.generated.resources.task_visual
import visualiser.composeapp.generated.resources.tier_advanced
import visualiser.composeapp.generated.resources.tier_core
import visualiser.composeapp.generated.resources.tier_extra
import visualiser.composeapp.generated.resources.tier_standard
import visualiser.composeapp.generated.resources.weekdays_short

/** Content width cap: phones use the full width, tablets and desktop get a readable column. */
val ContentMaxWidth = 640.dp

fun Modifier.contentWidth() = this.widthIn(max = ContentMaxWidth).fillMaxWidth()

@Composable
fun formatDate(date: LocalDate): String {
    val months = stringArrayResource(Res.array.months_short)
    return stringResource(Res.string.date_day_month, date.day, months.getOrElse(date.month.ordinal) { "" })
}

@Composable
fun formatWeekdayDate(date: LocalDate): String {
    val months = stringArrayResource(Res.array.months_short)
    val weekdays = stringArrayResource(Res.array.weekdays_short)
    return stringResource(
        Res.string.date_weekday_day_month,
        weekdays.getOrElse(date.weekday().ordinal) { "" },
        date.day,
        months.getOrElse(date.month.ordinal) { "" },
    )
}

@Composable
fun tierLabel(tier: Tier): String = stringResource(
    when (tier) {
        Tier.CORE -> Res.string.tier_core
        Tier.STANDARD -> Res.string.tier_standard
        Tier.ADVANCED -> Res.string.tier_advanced
        Tier.EXTRA -> Res.string.tier_extra
    },
)

@Composable
fun ratingLabel(rating: Rating): String = stringResource(
    when (rating) {
        Rating.SOLVED -> Res.string.rating_solved
        Rating.SOLVED_WITH_HINTS -> Res.string.rating_solved_with_hints
        Rating.NOT_SOLVED -> Res.string.rating_not_solved
    },
)

/** "Learn: Two pointers", "Problem 2: Two pointers", "Unit test: Arrays". */
@Composable
fun taskTitle(task: Task): String = when (task) {
    is LessonTask -> {
        val topic = textOf("topic_${task.topicId}")
        when (task.lesson.kind) {
            LessonKind.THEORY -> stringResource(Res.string.task_theory, topic)
            LessonKind.VISUAL -> stringResource(Res.string.task_visual, topic)
            LessonKind.PRACTICE -> stringResource(Res.string.task_practice, topic)
            LessonKind.PROBLEM -> stringResource(Res.string.task_problem, topic, problemNumber(task))
        }
    }
    is UnitTestTask -> stringResource(Res.string.task_unit_test, textOf("unit_${task.unitId}"))
}

/** Problem ids end in `.p<n>`; the number shown is that n. */
private fun problemNumber(task: LessonTask): Int = task.lesson.id.substringAfterLast(".p").toIntOrNull() ?: 1

/** The icon for each kind of task, used next to its title. */
fun taskIcon(task: Task): DrawableResource = when (task) {
    is LessonTask -> kindIcon(task.lesson.kind)
    is UnitTestTask -> Res.drawable.ic_emoji_events_fill1
}

fun kindIcon(kind: LessonKind): DrawableResource = when (kind) {
    LessonKind.THEORY -> Res.drawable.ic_menu_book
    LessonKind.VISUAL -> Res.drawable.ic_play_circle
    LessonKind.PRACTICE -> Res.drawable.ic_quiz
    LessonKind.PROBLEM -> Res.drawable.ic_code
}

/** "Learn", "Watch", "Practise", "Solve", "Unit test". */
@Composable
fun taskKindLabel(task: Task): String = stringResource(
    when (task) {
        is UnitTestTask -> Res.string.task_kind_unit_test
        is LessonTask -> when (task.lesson.kind) {
            LessonKind.THEORY -> Res.string.task_kind_theory
            LessonKind.VISUAL -> Res.string.task_kind_visual
            LessonKind.PRACTICE -> Res.string.task_kind_practice
            LessonKind.PROBLEM -> Res.string.task_kind_problem
        }
    },
)
