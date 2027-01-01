package nl.q42.template.core.ui.compose.indicator

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.AwaitPointerEventScope
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.isOutOfBounds
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import nl.q42.template.core.ui.theme.AppTheme

// Measured on SwiftUI: the background and the label of .borderedProminent each fade to 75%, the text of .borderless
// to 20%
private const val PRESSED_ALPHA = 0.75f
private const val PRESSED_ALPHA_WITHOUT_CONTAINER = 0.2f

// Measured on UIButton and SwiftUI's Button: a press ends 71 to 74 pt outside the button, and is back at 65 to 66 pt
private val PRESS_MARGIN = 70.dp

@Composable
actual fun Modifier.buttonClickable(containerColor: Color, enabled: Boolean, onClick: () -> Unit): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val containerFade = remember { Animatable(0f) }
    LaunchedEffect(interactionSource) {
        containerFade.follow(interactionSource, this, pressed = 1f - PRESSED_ALPHA)
    }
    val indication = HighlightIndication(
        color = AppTheme.colors.highlightColor,
        pressedStrength = 0f,
        pressedContentAlpha = if (containerColor.alpha == 0f) PRESSED_ALPHA_WITHOUT_CONTAINER else PRESSED_ALPHA,
    )
    return keepPressOutside(interactionSource, enabled, onClick)
        // Apart from the content: one alpha over the whole button would let the background shine through the label
        .drawBehind { drawRect(containerColor, alpha = 1f - containerFade.value) }
        .clickable(interactionSource, indication, enabled = enabled, role = Role.Button, onClick = onClick)
}

/**
 * Goes before a `clickable` with the same [interactionSource]. That one handles a press until the finger leaves the
 * button and then gives up; from there on this keeps the press, up to [PRESS_MARGIN] outside. So each touch clicks at
 * most once, and the rest (scroll delay, focus, semantics) stays the clickable's.
 */
@Composable
internal fun Modifier.keepPressOutside(
    interactionSource: MutableInteractionSource,
    enabled: Boolean,
    onClick: () -> Unit,
): Modifier {
    val currentOnClick by rememberUpdatedState(onClick)
    return pointerInput(interactionSource, enabled) {
        if (!enabled) return@pointerInput
        coroutineScope {
            val scope = this
            awaitEachGesture { followPressOutside(interactionSource, scope) { currentOnClick() } }
        }
    }
}

private suspend fun AwaitPointerEventScope.followPressOutside(
    interactionSource: MutableInteractionSource,
    scope: CoroutineScope,
    onClick: () -> Unit,
) {
    val finger = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Final).id
    var event = awaitLeavingButton() ?: return
    // Launched, like the clickable's own interactions: its Cancel for leaving the button comes first
    fun emit(interaction: PressInteraction) = scope.launch { interactionSource.emit(interaction) }
    var press: PressInteraction.Press? = null
    try {
        while (!event.isTakenOver()) {
            // Only the finger that came first counts, as on a native button: another one that is still on the button
            // doesn't bring the press back
            val change = event.changes.firstOrNull { it.id == finger }
            val margin = Size(PRESS_MARGIN.toPx(), PRESS_MARGIN.toPx())
            val isHeld = change != null && !change.isOutOfBounds(size, margin)
            if (change != null && isHeld && press == null) {
                press = PressInteraction.Press(change.position).also(::emit)
            } else if (!isHeld) {
                press?.let { emit(PressInteraction.Cancel(it)) }
                press = null
            }
            if (change?.pressed != true) {
                press?.let {
                    emit(PressInteraction.Release(it))
                    press = null
                    event.changes.forEach(PointerInputChange::consume)
                    onClick()
                }
                return
            }
            event = awaitPointerEvent(PointerEventPass.Final)
        }
    } finally {
        // Not launched: the scope may be gone, when the button gets disabled or leaves the screen
        press?.let { interactionSource.tryEmit(PressInteraction.Cancel(it)) }
    }
}

/** The first event outside the clickable's own bounds; null when the touch ends before that, as a click or a scroll. */
private suspend fun AwaitPointerEventScope.awaitLeavingButton(): PointerEvent? {
    while (true) {
        val event = awaitPointerEvent(PointerEventPass.Final)
        if (event.isLifted() || event.isTakenOver()) return null
        if (event.changes.any { it.isOutOfBounds(size, extendedTouchPadding) }) return event
    }
}

private fun PointerEvent.isLifted() = changes.none { it.pressed }

/** Something else uses the touch: a scroll container, or the system cancelled it. */
private fun PointerEvent.isTakenOver() = changes.any { it.isConsumed }
