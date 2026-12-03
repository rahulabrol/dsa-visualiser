package com.rahulabrol.dsa.visualiser.navigation

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.SeekableTransitionState
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.backhandler.PredictiveBackHandler
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

private const val PushMillis = 320
private const val SwitchMillis = 180

/**
 * Shows [Navigator.current] and animates between screens:
 * - push: the new screen slides in from the right over the old one, which drifts left;
 * - back: the reverse. A back *gesture* (iOS edge swipe, Android predictive back) drives the same
 *   animation with the finger, and can be cancelled by letting go early;
 * - tab switch: a quick cross-fade.
 */
@OptIn(ExperimentalComposeUiApi::class)
@Suppress("DEPRECATION") // PredictiveBackHandler: the replacement (NavigationEventHandler) isn't in CMP 1.10 yet.
@Composable
fun NavHost(navigator: Navigator, content: @Composable (Screen) -> Unit) {
    val transitionState = remember { SeekableTransitionState(navigator.current) }
    val transition = rememberTransition(transitionState, label = "screens")
    var gestureBack by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(navigator.current) {
        if (transitionState.targetState != navigator.current || transitionState.currentState != navigator.current) {
            transitionState.animateTo(navigator.current)
        }
    }

    PredictiveBackHandler(enabled = navigator.canGoBack) { events ->
        val target = navigator.previous ?: return@PredictiveBackHandler
        gestureBack = true
        try {
            events.collect { event -> transitionState.seekTo(event.progress, targetState = target) }
            navigator.pop() // the LaunchedEffect above finishes the animation from where the finger left it
        } catch (cancelled: CancellationException) {
            scope.launch { transitionState.animateTo(navigator.current) }
            throw cancelled
        } finally {
            gestureBack = false
        }
    }

    transition.AnimatedContent(
        transitionSpec = {
            val move = if (gestureBack) Move.POP else navigator.lastMove
            screenTransition(move)
        },
        contentKey = { it },
    ) { screen -> content(screen) }
}

private fun screenTransition(move: Move): ContentTransform {
    val slide = tween<androidx.compose.ui.unit.IntOffset>(PushMillis, easing = FastOutSlowInEasing)
    return when (move) {
        Move.PUSH -> (slideInHorizontally(slide) { it } togetherWith slideOutHorizontally(slide) { -it / 4 } + fadeOut(tween(PushMillis), 0.6f))
            .apply { targetContentZIndex = 1f }
        Move.POP -> (slideInHorizontally(slide) { -it / 4 } + fadeIn(tween(PushMillis), 0.6f) togetherWith slideOutHorizontally(slide) { it })
            .apply { targetContentZIndex = -1f }
        Move.SWITCH -> fadeIn(tween(SwitchMillis)) togetherWith fadeOut(tween(SwitchMillis))
    }
}
