package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rahulabrol.dsa.visualiser.core.ArrayInput
import com.rahulabrol.dsa.visualiser.core.ArrayLimits
import com.rahulabrol.dsa.visualiser.core.InputError
import com.rahulabrol.dsa.visualiser.theme.AppTheme
import com.rahulabrol.dsa.visualiser.theme.codeFontFamily
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.action_cancel
import visualiser.composeapp.generated.resources.action_run
import visualiser.composeapp.generated.resources.input_error_empty
import visualiser.composeapp.generated.resources.input_error_not_a_number
import visualiser.composeapp.generated.resources.input_error_range
import visualiser.composeapp.generated.resources.input_error_too_large
import visualiser.composeapp.generated.resources.input_help
import visualiser.composeapp.generated.resources.input_label
import visualiser.composeapp.generated.resources.input_title

/**
 * A box for typing your own array. Checks the text as you type and only lets you run input the
 * algorithm accepts.
 *
 * @param initial the current array, so you can tweak it instead of starting over.
 * @param values the values the algorithm accepts, for the help text.
 * @param parse reads the text with the algorithm's rules.
 */
@Composable
fun InputDialog(
    initial: List<Int>,
    values: IntRange,
    parse: (String) -> ArrayInput.Result,
    onRun: (List<Int>) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember {
        val start = ArrayInput.format(initial)
        mutableStateOf(TextFieldValue(start, TextRange(start.length)))
    }
    // Errors show only once you have typed, so the box doesn't open scolding you.
    var edited by remember { mutableStateOf(false) }
    val result = remember(text.text) { parse(text.text) }
    val valid = result as? ArrayInput.Result.Valid
    val error = (result as? ArrayInput.Result.Invalid)?.error?.takeIf { edited }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(Res.string.input_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    stringResource(Res.string.input_help, ArrayLimits.MAX_SIZE, values.first, values.last),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        if (it.text != text.text) edited = true
                        text = it
                    },
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    label = { Text(stringResource(Res.string.input_label)) },
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = codeFontFamily()),
                    isError = error != null,
                    supportingText = error?.let { { Text(errorText(it)) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text, imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { valid?.let { onRun(it.values) } }),
                    maxLines = 4,
                )
            }
        },
        confirmButton = {
            TextButton({ valid?.let { onRun(it.values) } }, enabled = valid != null) {
                Text(stringResource(Res.string.action_run))
            }
        },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(Res.string.action_cancel)) } },
    )
}

@Composable
private fun errorText(error: InputError): String = when (error) {
    InputError.Empty -> stringResource(Res.string.input_error_empty)
    is InputError.NotANumber -> stringResource(Res.string.input_error_not_a_number, error.token)
    is InputError.TooLarge -> stringResource(Res.string.input_error_too_large, error.max)
    is InputError.ValueOutOfRange -> stringResource(Res.string.input_error_range, error.min, error.max)
}

@Preview
@Composable
private fun InputDialogPreview() = AppTheme {
    InputDialog(listOf(5, 1, 4, 2), ArrayLimits.VALUES, { ArrayInput.parse(it) }, onRun = {}, onDismiss = {})
}
