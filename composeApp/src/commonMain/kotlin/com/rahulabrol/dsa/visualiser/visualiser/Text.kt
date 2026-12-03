package com.rahulabrol.dsa.visualiser.visualiser

import androidx.compose.runtime.Composable
import com.rahulabrol.dsa.visualiser.core.Explanation
import org.jetbrains.compose.resources.stringResource
import visualiser.composeapp.generated.resources.Res
import visualiser.composeapp.generated.resources.allStringResources

/**
 * Resolves a string resource by the name `shared` uses (shared cannot see Compose resources).
 * A missing key shows the key itself so the gap is visible; a test checks none are missing.
 */
@Composable
fun textOf(key: String, args: List<Any> = emptyList()): String {
    val resource = Res.allStringResources[key] ?: return key
    return stringResource(resource, *args.toTypedArray())
}

@Composable
fun textOf(explanation: Explanation): String = textOf(explanation.key, explanation.args)
