package com.rahulabrol.dsa.visualiser.lesson

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.content.Card
import com.rahulabrol.dsa.visualiser.content.LessonDoc
import com.rahulabrol.dsa.visualiser.content.LessonParser
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.TopBar
import com.rahulabrol.dsa.visualiser.ui.blocks.LessonBlock
import com.rahulabrol.dsa.visualiser.ui.contentWidth
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.lesson_card_of
import visualiser.composeapp.generated.resources.lesson_close
import visualiser.composeapp.generated.resources.lesson_failed
import visualiser.composeapp.generated.resources.lesson_finish
import visualiser.composeapp.generated.resources.lesson_missing
import visualiser.composeapp.generated.resources.lesson_next
import visualiser.composeapp.generated.resources.lesson_previous

class LessonActions(
    /** Marks the lesson done and leaves the reader. */
    val finish: () -> Unit,
    val back: () -> Unit,
)

/**
 * Reads a lesson as swipeable cards, one idea per card. Buttons do the same as swiping, so the
 * reader works without gestures (keyboard, switch access, TalkBack).
 */
@Composable
fun LessonReaderScreen(state: LessonUiState, done: Boolean, actions: LessonActions) {
    Column(Modifier.fillMaxSize().safeContentPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        when (state) {
            LessonUiState.Loading -> {
                Column(Modifier.contentWidth()) { TopBar(null, actions.back) }
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            }
            LessonUiState.Missing, LessonUiState.Failed -> {
                Column(Modifier.contentWidth()) { TopBar(null, actions.back) }
                Text(
                    stringResource(if (state == LessonUiState.Failed) Res.string.lesson_failed else Res.string.lesson_missing),
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.contentWidth().padding(16.dp),
                )
            }
            is LessonUiState.Ready -> Reader(state.doc, done, actions)
        }
    }
}

@Composable
private fun ColumnScope.Reader(doc: LessonDoc, done: Boolean, actions: LessonActions) {
    val pager = rememberPagerState { doc.cards.size }
    val scope = rememberCoroutineScope()
    val page = pager.currentPage
    val last = page == doc.cards.lastIndex

    Column(Modifier.contentWidth()) { TopBar(doc.title, actions.back) }
    HorizontalPager(pager, Modifier.weight(1f).contentWidth(), beyondViewportPageCount = 0, key = { it }) { index ->
        CardPage(doc.cards[index])
    }
    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    Column(Modifier.contentWidth().padding(horizontal = 16.dp, vertical = 10.dp)) {
        val counter = stringResource(Res.string.lesson_card_of, page + 1, doc.cards.size)
        Row(
            Modifier.fillMaxWidth().semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Dots(doc.cards.size, page)
            Spacer(Modifier.width(12.dp))
            Text(counter, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(
                onClick = { scope.launch { pager.animateScrollToPage(page - 1) } },
                enabled = page > 0,
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text(stringResource(Res.string.lesson_previous)) }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = {
                    when {
                        !last -> scope.launch { pager.animateScrollToPage(page + 1) }
                        done -> actions.back()
                        else -> actions.finish()
                    }
                },
                modifier = Modifier.heightIn(min = 48.dp),
            ) {
                Text(
                    stringResource(
                        when {
                            !last -> Res.string.lesson_next
                            done -> Res.string.lesson_close
                            else -> Res.string.lesson_finish
                        },
                    ),
                )
            }
        }
    }
}

@Composable
private fun CardPage(card: Card) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        card.blocks.forEach { LessonBlock(it) }
        Spacer(Modifier.height(16.dp))
    }
}

/** Position dots; the current one is wider, so it reads without colour. */
@Composable
private fun Dots(count: Int, current: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
        repeat(count) { index ->
            val active = index == current
            val width by animateDpAsState(if (active) 22.dp else 8.dp)
            val color by animateColorAsState(
                if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
            )
            Box(Modifier.size(width = width, height = 8.dp).clip(CircleShape).background(color))
        }
    }
}

@Preview
@Composable
private fun LessonReaderPreview() = AppTheme {
    val doc = LessonParser.parse(
        "# Bubble sort\n## The idea\nCompare **neighbours** and swap them.\n:::tip\nWatch the tallest bar.\n:::\n```\nif a[j] > a[j + 1]\n```\n---\n- one\n- two",
    ).doc
    Surface { LessonReaderScreen(LessonUiState.Ready(doc), done = false, LessonActions({}, {})) }
}
