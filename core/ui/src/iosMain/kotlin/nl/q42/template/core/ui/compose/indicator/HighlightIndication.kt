package nl.q42.template.core.ui.compose.indicator

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

private const val RELEASE_FADE_MILLIS = 500

// The finger slid off or a scroll took over. A UIButton's highlight is then gone in 150 to 183 ms; with this easing
// 300 ms looks as long, because its ends hardly show
private const val CANCEL_FADE_MILLIS = 300

/**
 * Draws [color] over the content and fades the content: at once on touch down, back with a fade when the press ends.
 *
 * @param color the overlay at full strength, including its alpha
 * @param pressedStrength how strong the overlay is while pressed
 * @param focusStrength how strong the overlay is on focus or hover (keyboard or pointer)
 * @param pressedContentAlpha the alpha of the content while pressed
 */
internal data class HighlightIndication(
    private val color: Color,
    private val pressedStrength: Float = 1f,
    private val focusStrength: Float = 0.5f,
    private val pressedContentAlpha: Float = 1f,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        HighlightIndicationNode(interactionSource, color, pressedStrength, focusStrength, pressedContentAlpha)
}

private class HighlightIndicationNode(
    private val interactionSource: InteractionSource,
    private val color: Color,
    private val pressedStrength: Float,
    private val focusStrength: Float,
    private val pressedContentAlpha: Float,
) : Modifier.Node(), DrawModifierNode {
    private val overlayStrength = Animatable(0f)
    private val contentFade = Animatable(0f)
    private val contentPaint = Paint()

    override fun onAttach() {
        overlayStrength.follow(interactionSource, coroutineScope, pressed = pressedStrength, focused = focusStrength)
        contentFade.follow(interactionSource, coroutineScope, pressed = 1f - pressedContentAlpha)
    }

    override fun ContentDrawScope.draw() {
        if (contentFade.value > 0f) {
            contentPaint.alpha = 1f - contentFade.value
            drawContext.canvas.withSaveLayer(size.toRect(), contentPaint) { drawContent() }
        } else {
            drawContent()
        }
        if (overlayStrength.value > 0f) drawRect(color = color, alpha = overlayStrength.value)
    }
}

/**
 * Lets the value follow the interactions, to [pressed] or [focused] (also for hover), until [scope] ends. The end of a
 * press fades, so a very short tap is still visible; everything else shows at once.
 *
 * A clickable without its own interaction source creates its indication on the first touch down and emits the press
 * right after, without replay. So don't add an operator with a channel (`mapLatest`, `buffer`) here: it subscribes
 * later and misses that press.
 */
internal fun Animatable<Float, AnimationVector1D>.follow(
    interactionSource: InteractionSource,
    scope: CoroutineScope,
    pressed: Float,
    focused: Float = 0f,
) {
    var isPressed = false
    var isFocused = false
    var isHovered = false
    var target = 0f
    interactionSource.interactions.onEach { interaction ->
        when (interaction) {
            is PressInteraction -> isPressed = interaction is PressInteraction.Press
            is FocusInteraction -> isFocused = interaction is FocusInteraction.Focus
            is HoverInteraction -> isHovered = interaction is HoverInteraction.Enter
        }
        val newTarget = when {
            isPressed -> pressed
            isFocused || isHovered -> focused
            else -> 0f
        }
        // An interaction that changes nothing, such as unfocus while still hovered, leaves a running fade alone
        if (newTarget == target) return@onEach
        target = newTarget

        // Launched, so a fade does not hold up the next press. A new animation stops the running one
        scope.launch {
            when (interaction) {
                is PressInteraction.Release -> animateTo(newTarget, tween(RELEASE_FADE_MILLIS))
                is PressInteraction.Cancel -> animateTo(newTarget, tween(CANCEL_FADE_MILLIS))
                else -> snapTo(newTarget)
            }
        }
    }.launchIn(scope)
}
