package com.rahulabrol.dsa.visualiser.ui.blocks

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.content.DiagramKind
import com.rahulabrol.dsa.visualiser.study.LessonKind
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.theme.codeFontFamily
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import com.rahulabrol.dsa.visualiser.ui.kindIcon
import kotlin.math.log2
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.diagram_growth_description
import visualiser.composeapp.generated.resources.diagram_growth_x
import visualiser.composeapp.generated.resources.diagram_growth_y
import visualiser.composeapp.generated.resources.diagram_topic_steps_description
import visualiser.composeapp.generated.resources.ic_chevron_right
import visualiser.composeapp.generated.resources.step_learn
import visualiser.composeapp.generated.resources.step_practise
import visualiser.composeapp.generated.resources.step_solve
import visualiser.composeapp.generated.resources.step_watch

/** A drawn figure in a lesson card, on a quiet panel like the inline visualiser. */
@Composable
fun Diagram(kind: DiagramKind, modifier: Modifier = Modifier) {
    Surface(modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = MaterialTheme.colorScheme.surfaceContainer) {
        Box(Modifier.padding(horizontal = 12.dp, vertical = 16.dp)) {
            when (kind) {
                DiagramKind.TOPIC_STEPS -> TopicSteps()
                DiagramKind.GROWTH -> Growth()
            }
        }
    }
}

/** Learn → Watch → Practise → Solve: each step's icon and name, joined by arrows. */
@Composable
private fun TopicSteps() {
    val steps = listOf(
        LessonKind.THEORY to stringResource(Res.string.step_learn),
        LessonKind.VISUAL to stringResource(Res.string.step_watch),
        LessonKind.PRACTICE to stringResource(Res.string.step_practise),
        LessonKind.PROBLEM to stringResource(Res.string.step_solve),
    )
    val description = stringResource(Res.string.diagram_topic_steps_description, steps[0].second, steps[1].second, steps[2].second, steps[3].second)
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.Top,
    ) {
        steps.forEachIndexed { index, (kind, label) ->
            if (index > 0) {
                AppIcon(Res.drawable.ic_chevron_right, null, Modifier.padding(top = 10.dp), size = 18.dp, tint = scheme.outline)
            }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                Surface(Modifier.size(40.dp), shape = MaterialTheme.shapes.medium, color = scheme.primary, contentColor = scheme.onPrimary) {
                    Box(contentAlignment = Alignment.Center) { AppIcon(kindIcon(kind), null, size = 22.dp) }
                }
                Spacer(Modifier.height(6.dp))
                // Wraps rather than cuts off on narrow phones and large font sizes.
                Text(label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

/** One line on the growth chart. Each has its own dash pattern as well as colour. */
private data class Curve(val label: String, val color: Color, val dash: FloatArray?, val labelAtStart: Boolean, val steps: (Double) -> Double)

private const val MaxN = 10.0
private const val MaxSteps = 40.0

/**
 * O(1) to O(n²) as n goes from 1 to 10. Lines differ in colour and dash pattern and each is
 * named next to its line, so the chart reads without colour.
 */
@Composable
private fun Growth() {
    val scheme = MaterialTheme.colorScheme
    val palette = AppTheme.colors
    val curves = listOf(
        Curve("O(n²)", palette.hard, null, false) { it * it },
        Curve("O(n log n)", palette.medium, floatArrayOf(14f, 8f), false) { it * log2(it) },
        Curve("O(n)", scheme.primary, null, false) { it },
        Curve("O(log n)", palette.easy, floatArrayOf(4f, 6f), false) { log2(it) },
        Curve("O(1)", scheme.onSurfaceVariant, floatArrayOf(10f, 6f), true) { 1.0 },
    )
    val measurer = rememberTextMeasurer()
    val labelStyle = TextStyle(fontFamily = codeFontFamily(), fontWeight = FontWeight.Bold, fontSize = MaterialTheme.typography.labelMedium.fontSize)
    val axisStyle = MaterialTheme.typography.labelSmall.copy(color = scheme.onSurfaceVariant)
    val xLabel = stringResource(Res.string.diagram_growth_x)
    val yLabel = stringResource(Res.string.diagram_growth_y)
    val description = stringResource(Res.string.diagram_growth_description)
    Canvas(
        Modifier.fillMaxWidth().height(200.dp).semantics { contentDescription = description },
    ) {
        val left = 8.dp.toPx()
        val top = 18.dp.toPx()
        val right = size.width - 4.dp.toPx()
        val bottom = size.height - 18.dp.toPx()
        fun x(n: Double) = (left + (n - 1) / (MaxN - 1) * (right - left)).toFloat()
        fun y(steps: Double) = (bottom - steps / MaxSteps * (bottom - top)).toFloat()

        // Axes, with their names at the ends.
        val axis = scheme.outline
        drawLine(axis, Offset(left, top), Offset(left, bottom), 1.5.dp.toPx())
        drawLine(axis, Offset(left, bottom), Offset(right, bottom), 1.5.dp.toPx())
        drawText(measurer, yLabel, Offset(left + 4.dp.toPx(), 0f), axisStyle)
        val xMeasured = measurer.measure(xLabel, axisStyle)
        drawText(xMeasured, topLeft = Offset(right - xMeasured.size.width, bottom + 3.dp.toPx()))

        curves.forEach { curve ->
            val path = Path()
            var lastVisible = Offset(x(1.0), y(curve.steps(1.0)))
            var n = 1.0
            while (n <= MaxN) {
                val point = Offset(x(n), y(curve.steps(n)))
                if (n == 1.0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                if (curve.steps(n) <= MaxSteps) lastVisible = point
                n += 0.1
            }
            clipRect(left, top, right, bottom) {
                drawPath(path, curve.color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, pathEffect = curve.dash?.let { PathEffect.dashPathEffect(it.map { d -> d * density / 2 }.toFloatArray()) }))
            }
            val text = measurer.measure(curve.label, labelStyle.copy(color = curve.color))
            val gap = 4.dp.toPx()
            val anchor = if (curve.labelAtStart) Offset(x(1.0), y(curve.steps(1.0))) else lastVisible
            val labelX = if (curve.labelAtStart) anchor.x + gap else (anchor.x - text.size.width - gap).coerceAtLeast(left + gap)
            val labelY = (anchor.y - text.size.height - gap / 2).coerceIn(top - text.size.height / 2, bottom - text.size.height)
            drawLabelBackground(labelX, labelY, text.size.width.toFloat(), text.size.height.toFloat(), scheme.surfaceContainer)
            drawText(text, topLeft = Offset(labelX, labelY))
        }
    }
}

/** A small backing behind a line's name so crossing lines never make it unreadable. */
private fun DrawScope.drawLabelBackground(x: Float, y: Float, width: Float, height: Float, color: Color) {
    val pad = 2.dp.toPx()
    drawRoundRect(
        color.copy(alpha = 0.85f),
        topLeft = Offset(x - pad, y),
        size = androidx.compose.ui.geometry.Size(width + pad * 2, height),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(pad * 2),
    )
}

@Preview
@Composable
private fun DiagramsPreview() = AppTheme {
    Surface {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Diagram(DiagramKind.TOPIC_STEPS)
            Diagram(DiagramKind.GROWTH)
        }
    }
}
