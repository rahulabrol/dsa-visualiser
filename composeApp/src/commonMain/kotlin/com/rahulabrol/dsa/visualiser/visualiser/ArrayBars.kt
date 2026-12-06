package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import com.rahulabrol.dsa.visualiser.algorithms.sorting.BubbleSort
import com.rahulabrol.dsa.visualiser.core.ArrayState
import com.rahulabrol.dsa.visualiser.player.Highlight
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.theme.LocalVisualPalette
import com.rahulabrol.dsa.visualiser.theme.VisualPalette
import com.rahulabrol.dsa.visualiser.theme.codeFontFamily
import kotlin.math.max
import kotlin.math.min

/** How high a swapping block lifts, and how high a compared block is raised. */
private const val LIFT_DP = 30f
private const val RAISE_DP = 8f

/** Height of the helper-array row (counting sort's `count`) under the pointers. */
val CountsRowHeight = 62.dp

/** How an element is drawn. Every role other than idle also has a non-colour cue. */
enum class BarRole { IDLE, COMPARE, SWAP, CHANGED, SORTED }

internal fun roleAt(index: Int, array: ArrayState, highlight: Highlight): BarRole = when (index) {
    in highlight.swapping -> BarRole.SWAP
    in highlight.comparing -> BarRole.COMPARE
    in highlight.changed -> BarRole.CHANGED
    in array.sorted -> BarRole.SORTED
    else -> BarRole.IDLE
}

internal fun VisualPalette.fillOf(role: BarRole) = when (role) {
    BarRole.IDLE -> idle
    BarRole.COMPARE -> compare
    BarRole.SWAP, BarRole.CHANGED -> swap
    BarRole.SORTED -> sorted
}

internal fun VisualPalette.textOn(role: BarRole) = when (role) {
    BarRole.IDLE -> onIdle
    BarRole.COMPARE -> onCompare
    BarRole.SWAP, BarRole.CHANGED -> onSwap
    BarRole.SORTED -> onSorted
}

/**
 * Where every element (by id) and every pointer (by name) is at one instant. Positions are
 * fractional slots, so a frame captured mid-animation can start the next animation: motion
 * never jumps, even when the learner taps quickly.
 *
 * @property raise vertical offset in units of the raise height (1 = picked up for comparison).
 */
private class Frame(
    val slot: FloatArray,
    val value: FloatArray,
    val raise: FloatArray,
    val fill: Array<Color>,
    val text: Array<Color>,
    val pointers: Map<String, Float>,
    val pointerAlpha: Map<String, Float>,
) {
    val size get() = slot.size
}

private fun frameOf(array: ArrayState, highlight: Highlight, palette: VisualPalette): Frame {
    val n = array.values.size
    val slot = FloatArray(n)
    val value = FloatArray(n)
    val raise = FloatArray(n)
    val fill = Array(n) { palette.idle }
    val text = Array(n) { palette.onIdle }
    array.ids.forEachIndexed { index, id ->
        val role = roleAt(index, array, highlight)
        slot[id] = index.toFloat()
        value[id] = array.values[index].toFloat()
        raise[id] = if (role == BarRole.COMPARE || role == BarRole.SWAP) 1f else 0f
        fill[id] = palette.fillOf(role)
        text[id] = palette.textOn(role)
    }
    val pointers = array.pointers.mapValues { it.value.toFloat() }
    return Frame(slot, value, raise, fill, text, pointers, pointers.mapValues { 1f })
}

/**
 * The frame at progress [t] of the move from [a] to [b]. When [swapping], moving elements follow
 * the lift–slide–settle path and one of them lifts: element [liftedId] if given, otherwise the one
 * moving right. [liftOf] reports how high each one is lifted (for draw order).
 */
private fun interpolate(
    a: Frame,
    b: Frame,
    t: Float,
    swapping: Boolean,
    liftOf: FloatArray? = null,
    liftedId: Int? = null,
): Frame {
    val e = Motion.ease(t)
    val c = Motion.color(t)
    val slot = FloatArray(b.size) { id ->
        val moving = a.slot[id] != b.slot[id]
        val p = if (swapping && moving) Motion.slide(t) else e
        val lifts = if (liftedId != null) id == liftedId else b.slot[id] > a.slot[id]
        if (liftOf != null) liftOf[id] = if (swapping && moving && lifts) Motion.lift(t) else 0f
        lerp(a.slot[id], b.slot[id], p)
    }
    val names = a.pointers.keys + b.pointers.keys
    val pointers = names.associateWith { name ->
        val from = a.pointers[name]
        val to = b.pointers[name]
        when {
            from != null && to != null -> lerp(from, to, e)
            else -> to ?: from!!
        }
    }
    val pointerAlpha = names.associateWith { name ->
        val from = a.pointerAlpha[name] ?: 0f
        val to = if (name in b.pointers) 1f else 0f
        lerp(from, to, e)
    }
    return Frame(
        slot = slot,
        value = FloatArray(b.size) { lerp(a.value[it], b.value[it], e) },
        raise = FloatArray(b.size) { lerp(a.raise[it], b.raise[it], e) },
        fill = Array(b.size) { lerp(a.fill[it], b.fill[it], c) },
        text = Array(b.size) { lerp(a.text[it], b.text[it], c) },
        pointers = pointers.filterKeys { (pointerAlpha[it] ?: 0f) > 0.01f },
        pointerAlpha = pointerAlpha.filterValues { it > 0.01f },
    )
}

/**
 * Animated view of an [ArrayState]: flat rounded blocks whose height shows the value, index labels
 * under each position, and the algorithm's pointers (`j`, `j+1`, …) gliding beneath.
 * Drawn on one Canvas with one progress value per step, so it stays smooth on low-end phones.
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
    reserveCounts: Boolean = array.counts != null,
) {
    val palette = LocalVisualPalette.current
    val code = codeFontFamily()
    val textMeasurer = rememberTextMeasurer(cacheSize = 2 * 64 + 16)
    val target = remember(array, highlight, palette) { frameOf(array, highlight, palette) }

    var from by remember { mutableStateOf(target) }
    var to by remember { mutableStateOf(target) }
    var swapping by remember { mutableStateOf(false) }
    var liftedId by remember { mutableStateOf<Int?>(null) }
    val progress = remember { Animatable(1f) }

    LaunchedEffect(target) {
        if (target.size != to.size) {
            from = target
            to = target
            progress.snapTo(1f)
            return@LaunchedEffect
        }
        // Start from wherever things are right now, even mid-animation: a block caught mid-lift
        // keeps its height and settles from there.
        val lift = FloatArray(to.size)
        val now = interpolate(from, to, progress.value, swapping, lift, liftedId)
        for (id in 0 until now.size) now.raise[id] += lift[id] * LIFT_DP / RAISE_DP
        from = now
        to = target
        swapping = highlight.swapping.isNotEmpty()
        liftedId = highlight.lifted?.let { array.ids.getOrNull(it) }
        progress.snapTo(0f)
        progress.animateTo(1f, tween(durationMillis = animationMs, easing = LinearEasing))
    }

    Canvas(modifier.semantics { contentDescription = description }) {
        val t = progress.value
        // A new array of another length (typed input) arrives one frame before the effect above
        // resets the animation; draw it as it is so per-element arrays always match its size.
        if (target.size != to.size) {
            drawStage(target, FloatArray(target.size), array, highlight, 1f, palette, textMeasurer, code, reserveCounts)
            return@Canvas
        }
        val lift = FloatArray(to.size)
        val frame = if (to.size == from.size) interpolate(from, to, t, swapping, lift, liftedId) else to
        drawStage(frame, lift, array, highlight, t, palette, textMeasurer, code, reserveCounts)
    }
}

private fun DrawScope.drawStage(
    frame: Frame,
    lift: FloatArray,
    array: ArrayState,
    highlight: Highlight,
    t: Float,
    palette: VisualPalette,
    textMeasurer: TextMeasurer,
    code: FontFamily,
    reserveCounts: Boolean,
) {
    val n = frame.size
    if (n == 0) return

    // Vertical bands, top to bottom: lift room, blocks, baseline, index row, pointer row, and the
    // helper array's row when the algorithm has one.
    val liftHeight = LIFT_DP.dp.toPx()
    val raiseHeight = RAISE_DP.dp.toPx()
    val indexRow = 20.dp.toPx()
    val pointerRow = 34.dp.toPx()
    val countsRow = if (reserveCounts) CountsRowHeight.toPx() else 0f
    val baseline = size.height - indexRow - pointerRow - countsRow
    val maxBlock = (baseline - liftHeight - raiseHeight - 20.dp.toPx()).coerceAtLeast(1f)

    // Horizontal: slots are capped so a wide screen shows a calm, centred row, not giant slabs.
    val slotWidth = min(size.width / n, 84.dp.toPx())
    val left0 = (size.width - slotWidth * n) / 2
    val blockWidth = max(2f, slotWidth * 0.76f)
    val corner = CornerRadius(min(blockWidth * 0.2f, 10.dp.toPx()))
    fun centerOf(slot: Float) = left0 + slotWidth * slot + slotWidth / 2

    val valuesInside = blockWidth >= 26.dp.toPx()
    val valuesAbove = !valuesInside && slotWidth >= 18.dp.toPx()
    val showIndices = slotWidth >= 16.dp.toPx()
    val showPointerNames = slotWidth >= 26.dp.toPx()
    // Tall enough for the value at the top and the sorted tick at the bottom without overlap.
    val minBlock = if (valuesInside) 46.dp.toPx() else 4.dp.toPx()
    val maxValue = max(1, array.values.maxOrNull() ?: 1).toFloat()
    val valueStyle = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
    val indexStyle = TextStyle(fontSize = 12.sp, color = palette.label, fontFamily = code)
    val pointerStyle = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Bold, fontFamily = code)

    // Baseline: a thin floor the blocks stand on.
    drawLine(
        palette.baseline,
        Offset(left0, baseline + 1.dp.toPx()),
        Offset(left0 + slotWidth * n, baseline + 1.dp.toPx()),
        strokeWidth = 1.dp.toPx(),
    )

    // Index labels stay fixed: positions don't move, elements travel between them.
    if (showIndices) {
        for (i in 0 until n) {
            val layout = textMeasurer.measure(i.toString(), indexStyle)
            drawText(layout, topLeft = Offset(centerOf(i.toFloat()) - layout.size.width / 2f, baseline + 5.dp.toPx()))
        }
    }

    val indexOfId = IntArray(n).also { inv -> array.ids.forEachIndexed { index, id -> inv[id] = index } }
    // Resting blocks first, lifted ones last, so a travelling block passes in front.
    val order = (0 until n).sortedBy { lift[it] }
    for (id in order) {
        val index = indexOfId[id]
        val role = roleAt(index, array, highlight)
        val pulse = if (index in highlight.justSorted) Motion.settlePulse(t) * 0.06f else 0f
        val height = (minBlock + (frame.value[id] / maxValue) * (maxBlock - minBlock)) * (1 + pulse)
        val width = blockWidth * (1 + pulse * 0.5f)
        val left = centerOf(frame.slot[id]) - width / 2
        val bottom = baseline - frame.raise[id] * raiseHeight - lift[id] * liftHeight
        val top = bottom - height
        drawRoundRect(frame.fill[id], Offset(left, top), Size(width, height), corner)

        if (valuesInside) {
            val layout = textMeasurer.measure(array.values[index].toString(), valueStyle.copy(color = frame.text[id]))
            drawText(layout, topLeft = Offset(left + width / 2 - layout.size.width / 2f, top + 6.dp.toPx()))
        } else if (valuesAbove) {
            val layout = textMeasurer.measure(array.values[index].toString(), indexStyle)
            drawText(layout, topLeft = Offset(left + width / 2 - layout.size.width / 2f, top - layout.size.height - 2.dp.toPx()))
        }
        if (role == BarRole.SORTED) drawTick(left + width / 2, bottom - 9.dp.toPx(), min(width * 0.5f, 10.dp.toPx()), frame.text[id])
    }

    // Pointers: a caret and the variable name from the pseudocode, gliding under the elements.
    // Pointers at the same place share one caret and label ("i,j"), so names never overprint.
    val caretTop = baseline + indexRow + 2.dp.toPx()
    groupPointers(frame.pointers).forEach { (names, slot) ->
        val name = names.joinToString(",")
        val alpha = names.maxOf { frame.pointerAlpha[it] ?: 1f }
        val color = palette.pointer.copy(alpha = alpha)
        val x = centerOf(slot)
        val s = 4.5.dp.toPx()
        drawPath(Path().apply { moveTo(x, caretTop); lineTo(x + s, caretTop + s * 1.3f); lineTo(x - s, caretTop + s * 1.3f); close() }, color)
        if (showPointerNames) {
            val layout = textMeasurer.measure(name, pointerStyle.copy(color = color))
            drawText(layout, topLeft = Offset(x - layout.size.width / 2f, caretTop + s * 1.3f + 2.dp.toPx()))
        }
    }

    array.counts?.let { counts -> drawCounts(counts, highlight, size.height - countsRow, palette, textMeasurer, code) }
}

/**
 * The helper array as a row of boxes: its name, each count inside a box, and the box's index
 * (the value it counts) underneath. The box the current step touches is filled, like the bar it
 * belongs to.
 */
private fun DrawScope.drawCounts(
    counts: List<Int>,
    highlight: Highlight,
    top: Float,
    palette: VisualPalette,
    textMeasurer: TextMeasurer,
    code: FontFamily,
) {
    val nameStyle = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Bold, color = palette.pointer, fontFamily = code)
    val indexStyle = TextStyle(fontSize = 11.sp, color = palette.label, fontFamily = code)
    val name = textMeasurer.measure("count", nameStyle)
    val gap = 3.dp.toPx()
    val cell = min((size.width - name.size.width - 8.dp.toPx()) / counts.size, 38.dp.toPx())
    val boxHeight = 26.dp.toPx()
    val boxTop = top + 10.dp.toPx()
    val rowWidth = name.size.width + 8.dp.toPx() + cell * counts.size
    val left0 = (size.width - rowWidth) / 2
    drawText(name, topLeft = Offset(left0, boxTop + (boxHeight - name.size.height) / 2))
    val boxesLeft = left0 + name.size.width + 8.dp.toPx()
    val corner = CornerRadius(6.dp.toPx())
    counts.forEachIndexed { v, count ->
        val left = boxesLeft + cell * v + gap / 2
        val width = cell - gap
        val active = v == highlight.bucket
        val fill = when {
            !active -> palette.idle.copy(alpha = if (count > 0) 1f else 0.45f)
            highlight.comparing.isNotEmpty() -> palette.compare
            else -> palette.swap
        }
        val text = when {
            !active -> palette.onIdle
            highlight.comparing.isNotEmpty() -> palette.onCompare
            else -> palette.onSwap
        }
        drawRoundRect(fill, Offset(left, boxTop), Size(width, boxHeight), corner)
        val value = textMeasurer.measure(count.toString(), TextStyle(fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = text))
        drawText(value, topLeft = Offset(left + (width - value.size.width) / 2, boxTop + (boxHeight - value.size.height) / 2))
        val index = textMeasurer.measure(v.toString(), indexStyle)
        drawText(index, topLeft = Offset(left + (width - index.size.width) / 2, boxTop + boxHeight + 2.dp.toPx()))
    }
}

/**
 * Pointers within a third of a slot of each other, merged into one label at their mean position.
 * Keeps the algorithm's order of names, so the label reads the same every time.
 */
internal fun groupPointers(pointers: Map<String, Float>): List<Pair<List<String>, Float>> {
    val groups = mutableListOf<MutableList<Pair<String, Float>>>()
    for ((name, slot) in pointers) {
        val group = groups.firstOrNull { g -> g.any { kotlin.math.abs(it.second - slot) < 0.34f } }
        if (group != null) group += name to slot else groups += mutableListOf(name to slot)
    }
    return groups.map { g -> g.map { it.first } to g.sumOf { it.second.toDouble() }.toFloat() / g.size }
}

private fun DrawScope.drawTick(cx: Float, cy: Float, size: Float, color: Color) {
    if (size < 5.dp.toPx()) return
    val tick = Path().apply {
        moveTo(cx - size / 2, cy)
        lineTo(cx - size / 8, cy + size / 3)
        lineTo(cx + size / 2, cy - size / 3)
    }
    drawPath(tick, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
}

@Preview
@Composable
private fun ArrayBarsPreview() = AppTheme {
    val trace = BubbleSort.trace(BubbleSort.sampleInput())
    ArrayBars(trace.stateAt(2), Highlight.of(trace.steps[1]), 0, "")
}
