package com.rahulabrol.dsa.visualiser.ui.blocks

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import com.rahulabrol.dsa.visualiser.ui.RowDivider
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rahulabrol.dsa.visualiser.algorithms.AlgorithmCatalog
import com.rahulabrol.dsa.visualiser.content.Block
import com.rahulabrol.dsa.visualiser.player.PlayerActions
import com.rahulabrol.dsa.visualiser.player.PlayerControls
import com.rahulabrol.dsa.visualiser.player.PlayerViewModel
import com.rahulabrol.dsa.visualiser.visualiser.ArrayBars
import com.rahulabrol.dsa.visualiser.visualiser.CountsRowHeight
import com.rahulabrol.dsa.visualiser.visualiser.ExplanationCard
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.bars_description
import visualiser.composeapp.generated.resources.lesson_visual_unavailable

/**
 * A live visualiser inside a lesson card: the same bars, explanation and controls as the full
 * player, started on the lesson's example. It lives only while its card is composed (no
 * ViewModel store entry), so reading many lessons doesn't pile up players.
 */
@Composable
fun InlineVisualiser(block: Block.Visual, modifier: Modifier = Modifier) {
    val algorithm = AlgorithmCatalog[block.algorithm]
    if (algorithm == null) {
        // Content tests prevent this; still never crash on a bad file.
        Text(stringResource(Res.string.lesson_visual_unavailable), modifier)
        return
    }
    val player = remember(block) { PlayerViewModel(algorithm, input = block.input) }
    DisposableEffect(player) { onDispose { player.pause() } }
    val state by player.state.collectAsStateWithLifecycle()
    val actions = remember(player) {
        PlayerActions(
            togglePlay = player::togglePlay,
            stepForward = player::stepForward,
            stepBack = player::stepBack,
            reset = player::reset,
            jumpToEnd = player::jumpToEnd,
            seek = player::seek,
            setSpeed = player::setSpeed,
        )
    }
    // One panel: the bars, what is happening, and the player.
    // A filled panel without an outline: it sits inside the lesson card, so no card within a card.
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
    Column(Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp, bottom = 4.dp)) {
        ArrayBars(
            array = state.array,
            highlight = state.highlight,
            animationMs = state.animationMs,
            description = stringResource(Res.string.bars_description, state.array.values.joinToString()),
            modifier = Modifier.fillMaxWidth().height(170.dp + if (state.hasCounts) CountsRowHeight else 0.dp),
            reserveCounts = state.hasCounts,
        )
        RowDivider(Modifier.padding(vertical = 8.dp))
        ExplanationCard(state, Modifier.padding(horizontal = 4.dp), framed = false)
        PlayerControls(state.position, state.trace.size, state.isPlaying, state.speed, actions)
    }
    }
}
