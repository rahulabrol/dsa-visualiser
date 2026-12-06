package com.rahulabrol.dsa.visualiser.ui.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.Alignment
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.ui.AppIcon
import visualiser.composeapp.generated.resources.ic_info
import visualiser.composeapp.generated.resources.ic_lightbulb_fill1
import visualiser.composeapp.generated.resources.ic_warning
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rahulabrol.dsa.visualiser.content.Block
import com.rahulabrol.dsa.visualiser.content.CalloutKind
import com.rahulabrol.dsa.visualiser.content.Run
import com.rahulabrol.dsa.visualiser.theme.codeFontFamily
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.callout_note
import visualiser.composeapp.generated.resources.callout_tip
import visualiser.composeapp.generated.resources.callout_warning

/**
 * Draws one parsed content block (from a lesson card or a problem section). Pure rendering: no
 * state beyond what inline visualisers keep.
 */
@Composable
fun LessonBlock(block: Block) {
    when (block) {
        is Block.Heading -> Text(
            styled(block.runs),
            style = if (block.level == 2) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(top = 4.dp).semantics { heading() },
        )
        is Block.Paragraph -> Text(styled(block.runs), style = readingStyle())
        is Block.BulletList -> ListItems(block.items) { "•" }
        is Block.NumberedList -> ListItems(block.items) { "${it + 1}." }
        is Block.Code -> CodeBlock(block.text)
        is Block.Callout -> Callout(block)
        is Block.Visual -> InlineVisualiser(block)
        is Block.Diagram -> Diagram(block.diagram)
    }
}

/** Body text for reading: a step larger and airier than UI text, so a lesson reads like a page. */
@Composable
private fun readingStyle() = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp, lineHeight = 27.sp)

@Composable
private fun ListItems(items: List<List<Run>>, marker: (Int) -> String) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        items.forEachIndexed { index, runs ->
            Row {
                Text(marker(index), style = readingStyle(), modifier = Modifier.widthIn(min = 24.dp))
                Text(styled(runs), style = readingStyle(), modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun CodeBlock(code: String, modifier: Modifier = Modifier) {
    Surface(
        modifier,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        // Long lines scroll sideways instead of wrapping, so indentation stays readable.
        SelectionContainer {
            Text(
                code,
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = codeFontFamily(), lineHeight = 20.sp),
                softWrap = false,
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(14.dp),
            )
        }
    }
}

/** An aside: the kind is an icon plus a word ("Tip"), with an accent bar; never colour alone. */
@Composable
private fun Callout(block: Block.Callout) {
    val scheme = MaterialTheme.colorScheme
    val (accent, icon) = when (block.kind) {
        CalloutKind.NOTE -> scheme.onSurfaceVariant to Res.drawable.ic_info
        CalloutKind.TIP -> scheme.primary to Res.drawable.ic_lightbulb_fill1
        CalloutKind.WARNING -> AppTheme.colors.hard to Res.drawable.ic_warning
    }
    val label = stringResource(
        when (block.kind) {
            CalloutKind.NOTE -> Res.string.callout_note
            CalloutKind.TIP -> Res.string.callout_tip
            CalloutKind.WARNING -> Res.string.callout_warning
        },
    )
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    ) {
        Row(Modifier.height(IntrinsicSize.Min)) {
            Box(Modifier.width(4.dp).fillMaxHeight().background(accent))
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AppIcon(icon, null, size = 18.dp, tint = accent)
                    Spacer(Modifier.width(6.dp))
                    Text(label, style = MaterialTheme.typography.labelLarge, color = accent)
                }
                block.blocks.forEach { LessonBlock(it) }
            }
        }
    }
}

@Composable
private fun styled(runs: List<Run>): AnnotatedString {
    val code = codeFontFamily()
    val codeBackground = MaterialTheme.colorScheme.surfaceContainerHigh
    return remember(runs, code, codeBackground) { buildStyled(runs, code, codeBackground) }
}

internal fun buildStyled(runs: List<Run>, code: FontFamily, codeBackground: Color): AnnotatedString = buildAnnotatedString {
    runs.forEach { run ->
        val style = SpanStyle(
            fontWeight = if (run.bold) FontWeight.Bold else null,
            fontStyle = if (run.italic) FontStyle.Italic else null,
            fontFamily = if (run.code) code else null,
            background = if (run.code) codeBackground else Color.Unspecified,
        )
        withStyle(style) { append(run.text) }
    }
}
