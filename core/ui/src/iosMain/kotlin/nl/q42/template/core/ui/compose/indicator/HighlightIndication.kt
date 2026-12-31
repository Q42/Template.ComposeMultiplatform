package nl.q42.template.core.ui.compose.indicator

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.node.DelegatableNode
import androidx.compose.ui.node.DrawModifierNode
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/**
 * Draws [color] over the content: at once on touch down, fading out on release.
 *
 * @param color the overlay while pressed, including its alpha
 * @param focusStrength how strong the overlay is on focus or hover (keyboard or pointer), relative to a press
 * @param releaseFadeMillis duration of the fade after a release
 */
internal data class HighlightIndication(
    private val color: Color,
    private val focusStrength: Float = 0.5f,
    private val releaseFadeMillis: Int = 500,
) : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): DelegatableNode =
        HighlightIndicationNode(interactionSource, color, focusStrength, releaseFadeMillis)
}

private class HighlightIndicationNode(
    private val interactionSource: InteractionSource,
    private val color: Color,
    private val focusStrength: Float,
    private val releaseFadeMillis: Int,
) : Modifier.Node(), DrawModifierNode {
    /** 0 is no overlay, 1 is the overlay of a press */
    private val strength = Animatable(0f)
    private var targetStrength = 0f

    private var isPressed = false
    private var isFocused = false
    private var isHovered = false

    /**
     * A clickable without its own interaction source creates this node on its first touch down and emits the press right
     * after, without replay. So don't add an operator with a channel (`mapLatest`, `buffer`) here: it subscribes later
     * and misses that press.
     */
    override fun onAttach() {
        interactionSource.interactions.onEach(::onInteraction).launchIn(coroutineScope)
    }

    private fun onInteraction(interaction: Interaction) {
        when (interaction) {
            is PressInteraction -> isPressed = interaction is PressInteraction.Press
            is FocusInteraction -> isFocused = interaction is FocusInteraction.Focus
            is HoverInteraction -> isHovered = interaction is HoverInteraction.Enter
        }
        val newTarget = when {
            isPressed -> 1f
            isFocused || isHovered -> focusStrength
            else -> 0f
        }
        // An interaction that changes nothing, such as unfocus while still hovered, leaves a running fade alone
        if (newTarget == targetStrength) return
        targetStrength = newTarget

        // Launched, so a fade does not hold up the next press. A new animation stops the running one
        coroutineScope.launch {
            if (interaction is PressInteraction.Release) {
                strength.animateTo(newTarget, tween(releaseFadeMillis))
            } else {
                strength.snapTo(newTarget)
            }
        }
    }

    override fun ContentDrawScope.draw() {
        drawContent()
        if (strength.value > 0f) drawRect(color = color, alpha = strength.value)
    }
}
