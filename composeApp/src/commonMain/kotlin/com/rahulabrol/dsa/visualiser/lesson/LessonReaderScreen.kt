package com.rahulabrol.dsa.visualiser.lesson

import androidx.compose.foundation.layout.PaddingValues
import com.rahulabrol.dsa.visualiser.ui.AppCard
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.rahulabrol.dsa.visualiser.ui.blocks.LessonBlock
import com.rahulabrol.dsa.visualiser.ui.AppScaffold
import com.rahulabrol.dsa.visualiser.ui.PrimaryButton
import com.rahulabrol.dsa.visualiser.ui.SecondaryButton
import com.rahulabrol.dsa.visualiser.ui.Space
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
    when (state) {
        is LessonUiState.Ready -> Reader(state.doc, done, actions)
        else -> AppScaffold(onBack = actions.back) { padding ->
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.TopCenter) {
                if (state == LessonUiState.Loading) {
                    CircularProgressIndicator(Modifier.padding(top = 64.dp))
                } else {
                    Text(
                        stringResource(if (state == LessonUiState.Failed) Res.string.lesson_failed else Res.string.lesson_missing),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.contentWidth().padding(Space.edge),
                    )
                }
            }
        }
    }
}

@Composable
private fun Reader(doc: LessonDoc, done: Boolean, actions: LessonActions) {
    val pager = rememberPagerState { doc.cards.size }
    val scope = rememberCoroutineScope()
    val page = pager.currentPage
    val last = page == doc.cards.lastIndex

    AppScaffold(
        title = doc.title,
        onBack = actions.back,
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) {
                Column(Modifier.fillMaxWidth().navigationBarsPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        Modifier.contentWidth().padding(horizontal = Space.edge, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SecondaryButton(
                            stringResource(Res.string.lesson_previous),
                            { scope.launch { pager.animateScrollToPage(page - 1) } },
                            enabled = page > 0,
                        )
                        Spacer(Modifier.weight(1f))
                        val counter = stringResource(Res.string.lesson_card_of, page + 1, doc.cards.size)
                        Text(
                            counter,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                        )
                        Spacer(Modifier.weight(1f))
                        PrimaryButton(
                            stringResource(
                                when {
                                    !last -> Res.string.lesson_next
                                    done -> Res.string.lesson_close
                                    else -> Res.string.lesson_finish
                                },
                            ),
                            {
                                when {
                                    !last -> scope.launch { pager.animateScrollToPage(page + 1) }
                                    done -> actions.back()
                                    else -> actions.finish()
                                }
                            },
                        )
                    }
                }
            }
        },
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding), horizontalAlignment = Alignment.CenterHorizontally) {
            // Segmented progress: one segment per card, the read ones filled.
            Segments(doc.cards.size, page, Modifier.contentWidth().padding(horizontal = Space.edge, vertical = 6.dp))
            // The next card peeks in at the side: a pile of cards to swipe through, not one long page.
            HorizontalPager(
                pager,
                Modifier.weight(1f).contentWidth(),
                contentPadding = PaddingValues(horizontal = Space.edge + 4.dp),
                pageSpacing = 10.dp,
                beyondViewportPageCount = 0,
                key = { it },
            ) { index ->
                CardPage(doc.cards[index])
            }
        }
    }
}

@Composable
private fun CardPage(card: Card) {
    AppCard(Modifier.fillMaxSize().padding(top = 6.dp, bottom = 12.dp), padding = PaddingValues(0.dp)) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            card.blocks.forEach { LessonBlock(it) }
        }
    }
}

/** One segment per card; read cards are filled. The counter in the bottom bar says the same in words. */
@Composable
private fun Segments(count: Int, current: Int, modifier: Modifier) {
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(count) { index ->
            val color by animateColorAsState(
                if (index <= current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest,
            )
            Box(Modifier.weight(1f).height(4.dp).clip(CircleShape).background(color))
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
