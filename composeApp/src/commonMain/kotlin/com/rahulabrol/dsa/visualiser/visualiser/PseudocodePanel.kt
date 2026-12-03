package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.core.CodeLine
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.pseudocode_current_line
import visualiser.composeapp.generated.resources.pseudocode_title

/**
 * Pseudocode with the executing line highlighted. The current line gets a background, a bold
 * weight and a triangle marker, so it does not depend on colour.
 *
 * @param currentLine index into [lines], or `null` before the first step.
 */
@Composable
fun PseudocodePanel(lines: List<CodeLine>, currentLine: Int?, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(12.dp), tonalElevation = 1.dp) {
        Column(Modifier.padding(vertical = 6.dp)) {
            Text(
                stringResource(Res.string.pseudocode_title),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp).semantics { heading() },
            )
            lines.forEachIndexed { index, line ->
                CodeRow(line, isCurrent = index == currentLine)
            }
        }
    }
}

@Composable
private fun CodeRow(line: CodeLine, isCurrent: Boolean) {
    val highlight = MaterialTheme.colorScheme.primaryContainer
    val background by animateColorAsState(if (isCurrent) highlight else Color.Transparent, tween(180))
    val markerColor = MaterialTheme.colorScheme.primary
    val text = textOf(line.key)
    val currentDescription = stringResource(Res.string.pseudocode_current_line, text)
    Row(
        Modifier
            .fillMaxWidth()
            .background(background)
            .padding(horizontal = 8.dp, vertical = 1.dp)
            .semantics(mergeDescendants = true) { if (isCurrent) contentDescription = currentDescription },
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Canvas(Modifier.size(16.dp)) {
            if (isCurrent) {
                val s = size.minDimension
                drawPath(
                    Path().apply { moveTo(s * 0.25f, s * 0.2f); lineTo(s * 0.8f, s * 0.5f); lineTo(s * 0.25f, s * 0.8f); close() },
                    markerColor,
                )
            }
        }
        Text(
            text,
            fontFamily = FontFamily.Monospace,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
            style = MaterialTheme.typography.bodyMedium,
            // Indent as padding so wrapped lines stay aligned with their block.
            modifier = Modifier.padding(start = 14.dp * line.indent),
        )
    }
}

@Preview
@Composable
private fun PseudocodePanelPreview() = AppTheme {
    PseudocodePanel(BubbleSort.info.pseudocode, currentLine = 3)
}
