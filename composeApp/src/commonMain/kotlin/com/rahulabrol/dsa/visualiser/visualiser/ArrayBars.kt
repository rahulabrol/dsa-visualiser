package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.player.Highlight
import com.rahulabrol.dsa.visualiser.theme.LocalVisualPalette
import com.rahulabrol.dsa.visualiser.theme.VisualPalette
import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/** How an element is drawn. Each role has a distinct shape cue besides its colour. */
enum class BarRole { IDLE, COMPARE, SWAP, CHANGED, SORTED }

internal fun roleAt(index: Int, array: ArrayState, highlight: Highlight): BarRole = when (index) {
    in highlight.swapping -> BarRole.SWAP
    in highlight.comparing -> BarRole.COMPARE
    in highlight.changed -> BarRole.CHANGED
    in array.sorted -> BarRole.SORTED
    else -> BarRole.IDLE
}

/**
 * Where every element (by id) is at one instant. Positions are fractional slots so that a frame
 * captured mid-animation can be the start of the next animation: motion never jumps.
 */
private class Frame(
    val slot: FloatArray,
    val value: FloatArray,
    val lift: FloatArray,
    val color: Array<Color>,
) {
    val size get() = slot.size
}

private fun frameOf(array: ArrayState, highlight: Highlight, palette: VisualPalette): Frame {
    val n = array.values.size
    val slot = FloatArray(n)
    val value = FloatArray(n)
    val color = Array(n) { palette.idle }
    array.ids.forEachIndexed { index, id ->
        slot[id] = index.toFloat()
        value[id] = array.values[index].toFloat()
        color[id] = palette.colorOf(roleAt(index, array, highlight))
    }
    return Frame(slot, value, FloatArray(n), color)
}

private fun VisualPalette.colorOf(role: BarRole) = when (role) {
    BarRole.IDLE -> idle
    BarRole.COMPARE -> compare
    BarRole.SWAP, BarRole.CHANGED -> swap
    BarRole.SORTED -> sorted
}

/** Height (in slots of [maxLift]) an element rises while travelling, so crossing bars stay distinct. */
private fun arcLift(from: Float, to: Float, t: Float): Float =
    if (to > from) sin(PI.toFloat() * t) else 0f

/** Colour changes land early so the learner sees *which* bars are involved before they move. */
private fun colorProgress(t: Float) = min(1f, t / 0.3f)

private fun interpolate(a: Frame, b: Frame, t: Float): Frame {
    val ct = colorProgress(t)
    return Frame(
        slot = FloatArray(b.size) { lerp(a.slot[it], b.slot[it], t) },
        value = FloatArray(b.size) { lerp(a.value[it], b.value[it], t) },
        lift = FloatArray(b.size) { a.lift[it] * (1 - t) + arcLift(a.slot[it], b.slot[it], t) },
        color = Array(b.size) { lerp(a.color[it], b.color[it], ct) },
    )
}

/**
 * Animated bar chart of an [ArrayState]. Bars are drawn on one Canvas (cheap on low-end phones)
 * and animated with a single progress value per step.
 *
 * @param animationMs duration of the move into [array]; set by the player for the current speed.
 * @param description accessibility text describing the current array.
 */
@Composable
fun ArrayBars(
    array: ArrayState,
    highlight: Highlight,
    animationMs: Int,
    description: String,
    modifier: Modifier = Modifier,
) {
    val palette = LocalVisualPalette.current
    val textMeasurer = rememberTextMeasurer(cacheSize = 2 * 64 + 8)
    val target = remember(array, highlight, palette) { frameOf(array, highlight, palette) }

    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(target) {
        if (target.size != to.size) {
            from = target
            to = target
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        // Start from wherever the bars are right now, even mid-animation.
        from = interpolate(from, to, progress.value)
        to = target
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = animationMs, easing = FastOutSlowInEasing))
    }

    Canvas(modifier.semantics { contentDescription = description }) {
        val t = progress.value
        val frame = if (to.size == from.size) interpolate(from, to, t) else to
        drawBars(frame, array, highlight, t, palette, textMeasurer)
    }
}

private fun DrawScope.drawBars(
    frame: Frame,
    array: ArrayState,
    highlight: Highlight,
    t: Float,
    palette: VisualPalette,
    textMeasurer: TextMeasurer,
) {
    val n = frame.size
    if (n == 0) return

    val arrowArea = 30.dp.toPx()
    val valueArea = 18.dp.toPx()
    val indexArea = 18.dp.toPx()
    val markerArea = 14.dp.toPx()
    val baseline = size.height - indexArea - markerArea
    val maxLift = min(22.dp.toPx(), arrowArea * 0.8f)
    val maxBarHeight = (baseline - arrowArea - valueArea).coerceAtLeast(1f)
    val minBarHeight = 6.dp.toPx()

    val slotWidth = size.width / n
    val barWidth = max(2f, slotWidth * 0.72f)
    val corner = CornerRadius(min(barWidth * 0.2f, 4.dp.toPx()))
    val showValues = slotWidth >= 20.dp.toPx()
    val showIndices = slotWidth >= 16.dp.toPx()
    val maxValue = max(1, array.values.maxOrNull() ?: 1).toFloat()
    val labelStyle = TextStyle(fontSize = 12.sp, color = palette.label)
    val indexStyle = TextStyle(fontSize = 11.sp, color = palette.label)

    fun slotCenter(slot: Float) = slotWidth * slot + slotWidth / 2

    // Index labels stay fixed: positions don't move, elements travel between them.
    if (showIndices) {
        for (i in 0 until n) {
            val layout = textMeasurer.measure(i.toString(), indexStyle)
            drawText(layout, topLeft = Offset(slotCenter(i.toFloat()) - layout.size.width / 2, baseline + 2.dp.toPx()))
        }
    }

    // Draw resting bars first and travelling bars last, so movers pass in front.
    val indexOfId = IntArray(n).also { inv -> array.ids.forEachIndexed { index, id -> inv[id] = index } }
    val order = (0 until n).sortedBy { id -> frame.lift[id] + if (frame.slot[id] % 1f != 0f) 0.001f else 0f }
    for (id in order) {
        val index = indexOfId[id]
        val role = roleAt(index, array, highlight)
        val height = minBarHeight + (frame.value[id] / maxValue) * (maxBarHeight - minBarHeight)
        val left = slotCenter(frame.slot[id]) - barWidth / 2
        val bottom = baseline - frame.lift[id] * maxLift
        val top = bottom - height
        val barSize = Size(barWidth, height)

        drawRoundRect(frame.color[id], Offset(left, top), barSize, corner)

        if (role == BarRole.SORTED) drawSortedPattern(left, top, barSize, palette)
        if (role == BarRole.COMPARE || role == BarRole.SWAP || role == BarRole.CHANGED) {
            drawRoundRect(palette.outline, Offset(left, top), barSize, corner, style = Stroke(2.dp.toPx()))
        }
        if (index in highlight.justSorted) {
            // A glow that fades out marks the moment an element locks into place.
            val glow = 4.dp.toPx() * (1 - t) + 2.dp.toPx()
            drawRoundRect(
                palette.sorted.copy(alpha = 1 - t * 0.6f),
                Offset(left - glow, top - glow),
                Size(barWidth + 2 * glow, height + 2 * glow),
                corner,
                style = Stroke(2.dp.toPx()),
            )
        }
        if (showValues) {
            val layout = textMeasurer.measure(array.values[index].toString(), labelStyle)
            drawText(layout, topLeft = Offset(left + barWidth / 2 - layout.size.width / 2, top - layout.size.height - 2.dp.toPx()))
        }
    }

    // Markers under the highlighted indices (shape, not just colour).
    val markerY = baseline + indexArea + markerArea / 2
    highlight.comparing.forEach { drawUpTriangle(slotCenter(it.toFloat()), markerY, palette.outline) }
    highlight.swapping.forEach { drawUpTriangle(slotCenter(it.toFloat()), markerY, palette.outline) }
    highlight.changed.forEach { drawUpTriangle(slotCenter(it.toFloat()), markerY, palette.outline) }

    if (highlight.swapping.size == 2) {
        val (a, b) = highlight.swapping.sorted()
        drawSwapArrow(slotCenter(a.toFloat()), slotCenter(b.toFloat()), arrowArea, palette.outline, alpha = colorProgress(t))
    }
}

/** Diagonal stripes plus a tick: "sorted" is readable without seeing green. */
private fun DrawScope.drawSortedPattern(left: Float, top: Float, barSize: Size, palette: VisualPalette) {
    val stripe = palette.onBar.copy(alpha = 0.3f)
    val gap = 7.dp.toPx()
    clipRect(left, top, left + barSize.width, top + barSize.height) {
        var x = left - barSize.height
        while (x < left + barSize.width) {
            drawLine(stripe, Offset(x, top + barSize.height), Offset(x + barSize.height, top), strokeWidth = 1.5.dp.toPx())
            x += gap
        }
    }
    val tickSize = min(barSize.width * 0.6f, 10.dp.toPx())
    if (tickSize >= 6.dp.toPx() && barSize.height >= tickSize * 1.6f) {
        val cx = left + barSize.width / 2
        val cy = top + barSize.height - tickSize
        val tick = Path().apply {
            moveTo(cx - tickSize / 2, cy)
            lineTo(cx - tickSize / 8, cy + tickSize / 3)
            lineTo(cx + tickSize / 2, cy - tickSize / 3)
        }
        drawPath(tick, palette.onBar, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

private fun DrawScope.drawUpTriangle(cx: Float, cy: Float, color: Color) {
    val s = 5.dp.toPx()
    drawPath(Path().apply { moveTo(cx, cy - s); lineTo(cx + s, cy + s * 0.7f); lineTo(cx - s, cy + s * 0.7f); close() }, color)
}

/** A curved double-headed arrow over the two elements being swapped. */
private fun DrawScope.drawSwapArrow(x1: Float, x2: Float, area: Float, color: Color, alpha: Float) {
    val c = color.copy(alpha = alpha)
    val y = area - 4.dp.toPx()
    val apex = 4.dp.toPx()
    val control = Offset((x1 + x2) / 2, 2 * apex - y) // puts the curve's highest point at apex
    val stroke = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
    drawPath(Path().apply { moveTo(x1, y); quadraticTo(control.x, control.y, x2, y) }, c, style = stroke)
    drawArrowHead(tip = Offset(x1, y), from = control, color = c, stroke = stroke)
    drawArrowHead(tip = Offset(x2, y), from = control, color = c, stroke = stroke)
}

private fun DrawScope.drawArrowHead(tip: Offset, from: Offset, color: Color, stroke: Stroke) {
    val dir = (tip - from).let { it / it.getDistance() }
    val length = 7.dp.toPx()
    val back = tip - dir * length
    val normal = Offset(-dir.y, dir.x) * (length * 0.55f)
    drawPath(Path().apply { moveTo(back.x + normal.x, back.y + normal.y); lineTo(tip.x, tip.y); lineTo(back.x - normal.x, back.y - normal.y) }, color, style = stroke)
}
