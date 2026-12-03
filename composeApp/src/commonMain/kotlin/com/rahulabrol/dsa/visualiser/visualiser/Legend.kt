package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.theme.LocalVisualPalette
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.legend_compare
import visualiser.composeapp.generated.resources.legend_idle
import visualiser.composeapp.generated.resources.legend_sorted
import visualiser.composeapp.generated.resources.legend_swap

/** Explains each bar style with the same shape cues the bars use. */
@Composable
fun Legend(modifier: Modifier = Modifier) {
    FlowRow(
        modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        LegendItem(BarRole.IDLE, Res.string.legend_idle)
        LegendItem(BarRole.COMPARE, Res.string.legend_compare)
        LegendItem(BarRole.SWAP, Res.string.legend_swap)
        LegendItem(BarRole.SORTED, Res.string.legend_sorted)
    }
}

@Composable
private fun LegendItem(role: BarRole, label: StringResource) {
    val palette = LocalVisualPalette.current
    Row(
        Modifier.semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Canvas(Modifier.size(width = 14.dp, height = 20.dp)) {
            val corner = CornerRadius(3.dp.toPx())
            val color = when (role) {
                BarRole.IDLE -> palette.idle
                BarRole.COMPARE -> palette.compare
                BarRole.SWAP, BarRole.CHANGED -> palette.swap
                BarRole.SORTED -> palette.sorted
            }
            drawRoundRect(color, cornerRadius = corner)
            when (role) {
                BarRole.COMPARE, BarRole.SWAP, BarRole.CHANGED ->
                    drawRoundRect(palette.outline, cornerRadius = corner, style = Stroke(2.dp.toPx()))
                BarRole.SORTED -> {
                    val w = size.width
                    val h = size.height
                    drawPath(
                        Path().apply { moveTo(w * 0.2f, h * 0.55f); lineTo(w * 0.42f, h * 0.72f); lineTo(w * 0.8f, h * 0.35f) },
                        palette.onBar,
                        style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
                    )
                }
                BarRole.IDLE -> Unit
            }
            if (role == BarRole.SWAP) {
                drawLine(palette.onBar, Offset(size.width * 0.25f, size.height / 2), Offset(size.width * 0.75f, size.height / 2), 2.dp.toPx())
            }
        }
        Text(stringResource(label), style = MaterialTheme.typography.bodySmall)
    }
}

@Preview
@Composable
private fun LegendPreview() = AppTheme { Legend() }
