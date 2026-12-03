package com.rahulabrol.dsa.visualiser.problem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.content.Difficulty
import com.rahulabrol.dsa.visualiser.content.ProblemDoc
import com.rahulabrol.dsa.visualiser.content.ProblemParser
import com.rahulabrol.dsa.visualiser.study.Rating
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.TopBar
import com.rahulabrol.dsa.visualiser.ui.blocks.CodeBlock
import com.rahulabrol.dsa.visualiser.ui.blocks.LessonBlock
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.ratingLabel
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.difficulty_easy
import visualiser.composeapp.generated.resources.difficulty_hard
import visualiser.composeapp.generated.resources.difficulty_medium
import visualiser.composeapp.generated.resources.language_cpp
import visualiser.composeapp.generated.resources.language_java
import visualiser.composeapp.generated.resources.language_python
import visualiser.composeapp.generated.resources.lesson_failed
import visualiser.composeapp.generated.resources.lesson_missing
import visualiser.composeapp.generated.resources.problem_approach
import visualiser.composeapp.generated.resources.problem_complexity
import visualiser.composeapp.generated.resources.problem_constraints
import visualiser.composeapp.generated.resources.problem_example_n
import visualiser.composeapp.generated.resources.problem_hint_n
import visualiser.composeapp.generated.resources.problem_hints
import visualiser.composeapp.generated.resources.problem_no_more_hints
import visualiser.composeapp.generated.resources.problem_rate
import visualiser.composeapp.generated.resources.problem_rate_hint
import visualiser.composeapp.generated.resources.problem_rate_used_help
import visualiser.composeapp.generated.resources.problem_rated
import visualiser.composeapp.generated.resources.problem_show_approach
import visualiser.composeapp.generated.resources.problem_show_hint
import visualiser.composeapp.generated.resources.problem_show_solution
import visualiser.composeapp.generated.resources.problem_solution
import visualiser.composeapp.generated.resources.problem_statement
import visualiser.composeapp.generated.resources.problem_try_first
import visualiser.composeapp.generated.resources.task_minutes

class ProblemActions(
    val showNextHint: () -> Unit,
    val showApproach: () -> Unit,
    val showSolution: () -> Unit,
    val selectLanguage: (String) -> Unit,
    val rate: (Rating) -> Unit,
    val back: () -> Unit,
)

/**
 * A coding problem. Help is revealed one stage at a time (hints in order, then the approach,
 * then the code), so the learner takes only what they need, then rates the attempt honestly.
 *
 * @param label e.g. "Problem 1: Bubble sort", shown above the title.
 */
@Composable
fun ProblemScreen(
    state: ProblemUiState,
    label: String,
    minutes: Int,
    language: String,
    rating: Rating?,
    actions: ProblemActions,
) {
    Column(Modifier.fillMaxSize().safeContentPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        Column(Modifier.contentWidth()) { TopBar(null, actions.back) }
        when (state) {
            ProblemUiState.Loading -> Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            ProblemUiState.Missing, ProblemUiState.Failed -> Text(
                stringResource(if (state == ProblemUiState.Failed) Res.string.lesson_failed else Res.string.lesson_missing),
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.contentWidth().padding(16.dp),
            )
            is ProblemUiState.Ready -> Column(
                Modifier.weight(1f).contentWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Header(state.doc, label, minutes)
                Section(Res.string.problem_statement) { state.doc.statement.forEach { LessonBlock(it) } }
                state.doc.examples.forEachIndexed { index, example ->
                    Boxed(stringResource(Res.string.problem_example_n, index + 1)) { example.forEach { LessonBlock(it) } }
                }
                if (state.doc.constraints.isNotEmpty()) {
                    Section(Res.string.problem_constraints) { state.doc.constraints.forEach { LessonBlock(it) } }
                }
                Hints(state, actions)
                Reveal(Res.string.problem_approach, Res.string.problem_show_approach, state.approachShown, actions.showApproach) {
                    state.doc.approach.forEach { LessonBlock(it) }
                }
                Reveal(Res.string.problem_solution, Res.string.problem_show_solution, state.solutionShown, actions.showSolution) {
                    Solutions(state.doc, language, actions.selectLanguage)
                }
                RatingPicker(rating, state.usedHelp, actions.rate)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun Header(doc: ProblemDoc, label: String, minutes: Int) {
    Column(Modifier.padding(top = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            doc.title,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        )
        Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Pill(stringResource(difficultyLabel(doc.difficulty)))
            Spacer(Modifier.width(10.dp))
            Text(
                stringResource(Res.string.task_minutes, minutes),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.semantics { heading() })
}

@Composable
private fun Section(title: StringResource, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionTitle(stringResource(title))
        content()
    }
}

@Composable
private fun Boxed(title: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            content()
        }
    }
}

@Composable
private fun Hints(state: ProblemUiState.Ready, actions: ProblemActions) {
    Section(Res.string.problem_hints) {
        if (state.hintsShown == 0) {
            Text(
                stringResource(Res.string.problem_try_first),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        state.doc.hints.take(state.hintsShown).forEachIndexed { index, hint ->
            AnimatedVisibility(true, enter = fadeIn() + expandVertically()) {
                Boxed(stringResource(Res.string.problem_hint_n, index + 1)) { hint.forEach { LessonBlock(it) } }
            }
        }
        if (state.moreHints) {
            OutlinedButton(actions.showNextHint, Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(Res.string.problem_show_hint, state.hintsShown + 1, state.doc.hints.size))
            }
        } else {
            Text(
                stringResource(Res.string.problem_no_more_hints),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** A section hidden behind a button, so spoilers are a deliberate choice. */
@Composable
private fun Reveal(title: StringResource, button: StringResource, shown: Boolean, onShow: () -> Unit, content: @Composable () -> Unit) {
    Section(title) {
        if (shown) {
            Column(
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { content() }
        } else {
            OutlinedButton(onShow, Modifier.heightIn(min = 48.dp)) { Text(stringResource(button)) }
        }
    }
}

@Composable
private fun Solutions(doc: ProblemDoc, language: String, onSelect: (String) -> Unit) {
    val shown = doc.solution(language) ?: doc.solutions.firstOrNull()
    Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        doc.solutions.forEach { solution ->
            Choice(stringResource(languageLabel(solution.language)), solution == shown) { onSelect(solution.language) }
        }
    }
    shown?.let { CodeBlock(it.code) }
    Text(
        stringResource(Res.string.problem_complexity, doc.time, doc.space),
        style = MaterialTheme.typography.bodyMedium,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RatingPicker(rating: Rating?, usedHelp: Boolean, onRate: (Rating) -> Unit) {
    Section(Res.string.problem_rate) {
        Text(
            stringResource(if (usedHelp) Res.string.problem_rate_used_help else Res.string.problem_rate_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FlowRow(
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Rating.entries.forEach { option ->
                Choice(ratingLabel(option), option == rating) { onRate(option) }
            }
        }
        if (rating != null) {
            Text(
                stringResource(Res.string.problem_rated),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            )
        }
    }
}

/** A choice chip; the selected one gets a tick, so it never relies on colour. */
@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        leadingIcon = if (selected) ({ Tick() }) else null,
        modifier = Modifier.heightIn(min = 48.dp),
    )
}

@Composable
private fun Tick() {
    val color = LocalContentColor.current
    Canvas(Modifier.size(18.dp)) {
        val w = size.width
        drawPath(
            Path().apply { moveTo(w * 0.2f, w * 0.52f); lineTo(w * 0.42f, w * 0.72f); lineTo(w * 0.8f, w * 0.3f) },
            color,
            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

@Composable
private fun Pill(text: String) {
    Surface(shape = RoundedCornerShape(50), color = MaterialTheme.colorScheme.secondaryContainer) {
        Text(text, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp))
    }
}

private fun difficultyLabel(difficulty: Difficulty) = when (difficulty) {
    Difficulty.EASY -> Res.string.difficulty_easy
    Difficulty.MEDIUM -> Res.string.difficulty_medium
    Difficulty.HARD -> Res.string.difficulty_hard
}

/** Labels for [ProblemDoc.LANGUAGES] (ContentFilesTest guarantees no other ids ship). */
private fun languageLabel(id: String): StringResource = when (id) {
    "cpp" -> Res.string.language_cpp
    "java" -> Res.string.language_java
    else -> Res.string.language_python
}

@Preview
@Composable
private fun ProblemPreview() = AppTheme {
    val doc = ProblemParser.parse(
        "# Pair with a given sum\n::problem{difficulty=easy}\n::statement\nFind two values.\n::example\n**Input:** `[1, 2]`\n" +
            "::hint\nIt is sorted.\n::hint\nUse two pointers.\n::approach\nMove inwards.\n::solution{lang=cpp}\n```\nint x;\n```\n" +
            "::complexity{time=O(n) space=O(1)}",
    ).doc
    Surface {
        ProblemScreen(
            ProblemUiState.Ready(doc, hintsShown = 1, solutionShown = true),
            label = "Problem 1: Two pointers",
            minutes = 20,
            language = "cpp",
            rating = Rating.SOLVED_WITH_HINTS,
            actions = ProblemActions({}, {}, {}, {}, {}, {}),
        )
    }
}
