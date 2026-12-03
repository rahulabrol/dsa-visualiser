package com.rahulabrol.dsa.visualiser.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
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
import org.jetbrains.compose.resources.stringArrayResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.action_back
import visualiser.composeapp.generated.resources.date_day_month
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
fun TopBar(
    title: String?,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    Row(Modifier.fillMaxWidth().height(56.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) BackButton(onBack) else Box(Modifier.padding(start = 4.dp))
        Text(
            title.orEmpty(),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp).semantics { heading() },
            maxLines = 1,
        )
        actions()
    }
}

@Composable
fun BackButton(onClick: () -> Unit) {
    val description = stringResource(Res.string.action_back)
    IconButton(onClick, Modifier.semantics { contentDescription = description }) {
        val tint = LocalContentColor.current
        Canvas(Modifier.size(24.dp)) {
            val w = size.width
            val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawLine(tint, Offset(w * 0.8f, w / 2), Offset(w * 0.2f, w / 2), 2.dp.toPx(), StrokeCap.Round)
            drawPath(Path().apply { moveTo(w * 0.48f, w * 0.22f); lineTo(w * 0.2f, w / 2); lineTo(w * 0.48f, w * 0.78f) }, tint, style = stroke)
        }
    }
}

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
