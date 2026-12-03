package com.rahulabrol.dsa.visualiser.problem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.content.ProblemDoc
import com.rahulabrol.dsa.visualiser.content.ProblemParser
import com.rahulabrol.dsa.visualiser.study.Rating
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppCard
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.Badge
import com.rahulabrol.dsa.visualiser.ui.ChoiceChip
import com.rahulabrol.dsa.visualiser.ui.DifficultyBadge
import com.rahulabrol.dsa.visualiser.ui.IconText
import com.rahulabrol.dsa.visualiser.ui.SecondaryButton
import com.rahulabrol.dsa.visualiser.ui.SectionHeader
import com.rahulabrol.dsa.visualiser.ui.Space
import com.rahulabrol.dsa.visualiser.ui.blocks.CodeBlock
import com.rahulabrol.dsa.visualiser.ui.blocks.LessonBlock
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import com.rahulabrol.dsa.visualiser.ui.ratingLabel
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.ic_check_circle_fill1
import visualiser.composeapp.generated.resources.ic_code
import visualiser.composeapp.generated.resources.ic_lightbulb
import visualiser.composeapp.generated.resources.ic_schedule
import visualiser.composeapp.generated.resources.problem_space
import visualiser.composeapp.generated.resources.problem_time
import visualiser.composeapp.generated.resources.language_cpp
import visualiser.composeapp.generated.resources.language_java
import visualiser.composeapp.generated.resources.language_python
import visualiser.composeapp.generated.resources.lesson_failed
import visualiser.composeapp.generated.resources.lesson_missing
import visualiser.composeapp.generated.resources.problem_approach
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
    AppScaffold(onBack = actions.back, collapsedTitle = (state as? ProblemUiState.Ready)?.doc?.title) { padding ->
        when (state) {
            ProblemUiState.Loading -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                CircularProgressIndicator(Modifier.padding(top = 64.dp))
            }
            ProblemUiState.Missing, ProblemUiState.Failed -> Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                Text(
                    stringResource(if (state == ProblemUiState.Failed) Res.string.lesson_failed else Res.string.lesson_missing),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.contentWidth().padding(Space.edge),
                )
            }
            is ProblemUiState.Ready -> Column(
                Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    Modifier.contentWidth().padding(horizontal = Space.edge),
                    verticalArrangement = Arrangement.spacedBy(Space.section),
                ) {
                    Header(state.doc, label, minutes)
                    Section(Res.string.problem_statement) { state.doc.statement.forEach { LessonBlock(it) } }
                    if (state.doc.examples.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(Space.gap)) {
                            state.doc.examples.forEachIndexed { index, example ->
                                Boxed(stringResource(Res.string.problem_example_n, index + 1)) { example.forEach { LessonBlock(it) } }
                            }
                        }
                    }
                    if (state.doc.constraints.isNotEmpty()) {
                        Section(Res.string.problem_constraints) { state.doc.constraints.forEach { LessonBlock(it) } }
                    }
                    Hints(state, actions)
                    Reveal(Res.string.problem_approach, Res.string.problem_show_approach, Res.drawable.ic_lightbulb, state.approachShown, actions.showApproach) {
                        state.doc.approach.forEach { LessonBlock(it) }
                    }
                    Reveal(Res.string.problem_solution, Res.string.problem_show_solution, Res.drawable.ic_code, state.solutionShown, actions.showSolution) {
                        Solutions(state.doc, language, actions.selectLanguage)
                    }
                    RatingPicker(rating, state.usedHelp, actions.rate)
                    Spacer(Modifier.height(Space.gap))
                }
            }
        }
    }
}

@Composable
private fun Header(doc: ProblemDoc, label: String, minutes: Int) {
    Column(Modifier.padding(top = 4.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            doc.title,
            style = MaterialTheme.typography.headlineLarge,
            modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        )
        Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            DifficultyBadge(doc.difficulty)
            Spacer(Modifier.width(12.dp))
            IconText(Res.drawable.ic_schedule, stringResource(Res.string.task_minutes, minutes))
        }
    }
}

@Composable
private fun Section(title: StringResource, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(stringResource(title), Modifier.padding(bottom = 0.dp))
        content()
    }
}

@Composable
private fun Boxed(title: String, content: @Composable () -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        Text(title, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) { content() }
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
            SecondaryButton(
                stringResource(Res.string.problem_show_hint, state.hintsShown + 1, state.doc.hints.size),
                actions.showNextHint,
                icon = Res.drawable.ic_lightbulb,
            )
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
private fun Reveal(
    title: StringResource,
    button: StringResource,
    icon: DrawableResource,
    shown: Boolean,
    onShow: () -> Unit,
    content: @Composable () -> Unit,
) {
    Section(title) {
        if (shown) {
            Column(
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) { content() }
        } else {
            SecondaryButton(stringResource(button), onShow, icon = icon)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Solutions(doc: ProblemDoc, language: String, onSelect: (String) -> Unit) {
    val shown = doc.solution(language) ?: doc.solutions.firstOrNull()
    FlowRow(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        doc.solutions.forEach { solution ->
            ChoiceChip(stringResource(languageLabel(solution.language)), solution == shown, { onSelect(solution.language) })
        }
    }
    shown?.let { CodeBlock(it.code) }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        val scheme = MaterialTheme.colorScheme
        Badge(stringResource(Res.string.problem_time, doc.time), scheme.surfaceContainerHigh, scheme.onSurface)
        Badge(stringResource(Res.string.problem_space, doc.space), scheme.surfaceContainerHigh, scheme.onSurface)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RatingPicker(rating: Rating?, usedHelp: Boolean, onRate: (Rating) -> Unit) {
    AppCard(Modifier.fillMaxWidth()) {
        SectionHeader(stringResource(Res.string.problem_rate), Modifier.padding(top = 0.dp))
        Text(
            stringResource(if (usedHelp) Res.string.problem_rate_used_help else Res.string.problem_rate_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        FlowRow(
            Modifier.selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Rating.entries.forEach { option ->
                ChoiceChip(ratingLabel(option), option == rating, { onRate(option) })
            }
        }
        if (rating != null) {
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite }) {
                AppIcon(Res.drawable.ic_check_circle_fill1, null, size = 18.dp, tint = AppTheme.colors.success)
                Spacer(Modifier.width(6.dp))
                Text(stringResource(Res.string.problem_rated), style = MaterialTheme.typography.bodySmall)
            }
        }
    }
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
