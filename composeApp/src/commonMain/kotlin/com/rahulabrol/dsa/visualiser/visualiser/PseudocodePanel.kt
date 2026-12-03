package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.core.CodeLine
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.theme.codeFontFamily
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.pseudocode_current_line
import visualiser.composeapp.generated.resources.pseudocode_title

/**
 * Pseudocode with one highlight band that glides to the executing line. The current line is also
 * bold and marked by an accent bar, so it does not depend on colour.
 *
 * @param currentLine index into [lines], or `null` before the first step.
 */
@Composable
fun PseudocodePanel(lines: List<CodeLine>, currentLine: Int?, modifier: Modifier = Modifier) {
    val rowTops = remember(lines) { mutableStateListOf<Float>().apply { repeat(lines.size) { add(0f) } } }
    val rowHeights = remember(lines) { mutableStateListOf<Float>().apply { repeat(lines.size) { add(0f) } } }
    val line = currentLine?.takeIf { it in lines.indices }
    val bandTop by animateFloatAsState(line?.let { rowTops[it] } ?: rowTops.firstOrNull() ?: 0f, tween(220))
    val bandHeight by animateFloatAsState(line?.let { rowHeights[it] } ?: rowHeights.firstOrNull() ?: 0f, tween(220))
    val bandAlpha by animateFloatAsState(if (line != null) 1f else 0f, tween(200))
    val band = MaterialTheme.colorScheme.primaryContainer
    val accent = MaterialTheme.colorScheme.primary
    val code = codeFontFamily()

    Surface(
        modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Column(Modifier.padding(vertical = 10.dp)) {
            Text(
                stringResource(Res.string.pseudocode_title),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp).padding(bottom = 6.dp).semantics { heading() },
            )
            Column(
                Modifier.fillMaxWidth().drawBehind {
                    if (bandAlpha > 0f && bandHeight > 0f) {
                        drawRoundRect(band.copy(alpha = bandAlpha), Offset(0f, bandTop), Size(size.width, bandHeight), CornerRadius(0f))
                        drawRect(accent.copy(alpha = bandAlpha), Offset(0f, bandTop), Size(3.dp.toPx(), bandHeight))
                    }
                },
            ) {
                lines.forEachIndexed { index, codeLine ->
                    val text = textOf(codeLine.key)
                    val isCurrent = index == line
                    val description = stringResource(Res.string.pseudocode_current_line, text)
                    Text(
                        text,
                        fontFamily = code,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .onGloballyPositioned {
                                rowTops[index] = it.positionInParent().y
                                rowHeights[index] = it.size.height.toFloat()
                            }
                            .padding(start = 14.dp + 16.dp * codeLine.indent, end = 14.dp, top = 2.dp, bottom = 2.dp)
                            .semantics { if (isCurrent) contentDescription = description },
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun PseudocodePanelPreview() = AppTheme {
    PseudocodePanel(BubbleSort.info.pseudocode, currentLine = 3)
}
