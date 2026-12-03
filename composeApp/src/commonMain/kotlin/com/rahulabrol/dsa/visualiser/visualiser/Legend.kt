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
        // Same flat style as the blocks, including the sorted tick.
        Canvas(Modifier.size(width = 12.dp, height = 16.dp)) {
            drawRoundRect(palette.fillOf(role), cornerRadius = CornerRadius(3.dp.toPx()))
            if (role == BarRole.SORTED) {
                val w = size.width
                val h = size.height
                drawPath(
                    Path().apply { moveTo(w * 0.22f, h * 0.55f); lineTo(w * 0.44f, h * 0.7f); lineTo(w * 0.8f, h * 0.38f) },
                    palette.onSorted,
                    style = Stroke(1.6.dp.toPx(), cap = StrokeCap.Round),
                )
            }
        }
        Text(stringResource(label), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Preview
@Composable
private fun LegendPreview() = AppTheme { Legend() }
