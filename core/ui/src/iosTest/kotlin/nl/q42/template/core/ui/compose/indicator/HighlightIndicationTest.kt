package nl.q42.template.core.ui.compose.indicator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.HoverInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.dp
import nl.q42.template.core.ui.compose.composables.widgets.AppButton
import nl.q42.template.core.ui.compose.composables.widgets.AppIconButton
import nl.q42.template.core.ui.compose.composables.widgets.AppTextButton
import nl.q42.template.core.ui.theme.AppColorSchemeDark
import nl.q42.template.core.ui.theme.AppColorSchemeLight
import nl.q42.template.core.ui.theme.AppTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

private const val TAG = "target"

@OptIn(ExperimentalTestApi::class)
class HighlightIndicationTest {

    // The theme's feedback on real touches

    @Test
    fun clickableShowsTheOverlayWhilePressed() = assertPressFeedback(atRest = Color.White) { ClickableBox() }

    @Test
    fun clickableShowsTheDarkThemesOverlayInDarkTheme() =
        assertPressFeedback(atRest = Color.Black, darkTheme = true) { ClickableBox(Color.Black) }

    @Test
    fun appButtonShowsTheOverlayWhilePressed() = assertPressFeedback(atRest = AppColorSchemeLight.accent) {
        AppButton("Button", modifier = Modifier.testTag(TAG), onClick = {})
    }

    @Test
    fun appTextButtonShowsTheOverlayWhilePressed() = assertPressFeedback(atRest = Color.White) {
        Box(Modifier.background(Color.White)) { AppTextButton("Button", Modifier.testTag(TAG), onClick = {}) }
    }

    @Test
    fun appIconButtonShowsTheOverlayWhilePressed() = assertPressFeedback(atRest = Color.White) {
        Box(Modifier.background(Color.White)) { AppIconButton(onClick = {}, Modifier.testTag(TAG)) {} }
    }

    @Test
    fun materialButtonDoesNotRipple() = runComposeUiTest {
        show { Button(onClick = {}, Modifier.testTag(TAG)) {} }
        val atRest = color()
        onNodeWithTag(TAG).performTouchInput { down(center) }
        mainClock.advanceTimeBy(300)
        assertColor(atRest)
    }

    @Test
    fun slidingOffRemovesTheOverlayAtOnce() = runComposeUiTest {
        show { ClickableBox() }
        onNodeWithTag(TAG).performTouchInput { down(center) }
        advanceTwoFrames()
        assertColor(AppColorSchemeLight.highlightColor.compositeOver(Color.White))

        onNodeWithTag(TAG).performTouchInput { moveTo(Offset(width * 3f, centerY)) }
        advanceTwoFrames()
        assertColor(Color.White)
    }

    /** Compose holds a press in a scroll container back, and sends it together with the release of a quick tap. */
    @Test
    fun quickTapInAScrollContainerIsVisible() = runComposeUiTest {
        show { Column(Modifier.verticalScroll(rememberScrollState())) { ClickableBox() } }
        onNodeWithTag(TAG).performTouchInput {
            down(center)
            up()
        }
        advanceTwoFrames()
        assertTrue(color().red < 0.95f, "was ${color()}")
    }

    // The overlay itself: black at full strength on white, so 1 - red is its strength

    @Test
    fun releaseFadesOut() = strengthTest { interactions ->
        val press = PressInteraction.Press(Offset.Zero)
        interactions.tryEmit(press)
        advanceTwoFrames()
        assertStrength(1f)

        interactions.tryEmit(PressInteraction.Release(press))
        mainClock.advanceTimeBy(100)
        val duringFade = strength()
        assertTrue(duringFade in 0.1f..0.99f, "was $duringFade")

        mainClock.advanceTimeBy(1_000)
        assertStrength(0f)
    }

    @Test
    fun secondPressDuringTheFadeShowsAtOnce() = strengthTest { interactions ->
        val press = PressInteraction.Press(Offset.Zero)
        interactions.tryEmit(press)
        interactions.tryEmit(PressInteraction.Release(press))
        mainClock.advanceTimeBy(300)
        interactions.tryEmit(PressInteraction.Press(Offset.Zero))
        advanceTwoFrames()
        assertStrength(1f)
        mainClock.advanceTimeBy(1_000)
        assertStrength(1f)
    }

    @Test
    fun cancelRemovesTheOverlayAtOnce() = strengthTest { interactions ->
        val press = PressInteraction.Press(Offset.Zero)
        interactions.tryEmit(press)
        advanceTwoFrames()
        interactions.tryEmit(PressInteraction.Cancel(press))
        advanceTwoFrames()
        assertStrength(0f)
    }

    @Test
    fun focusAndHoverShowALighterOverlay() = strengthTest { interactions ->
        val focus = FocusInteraction.Focus()
        interactions.tryEmit(focus)
        advanceTwoFrames()
        assertStrength(0.5f)

        interactions.tryEmit(FocusInteraction.Unfocus(focus))
        advanceTwoFrames()
        assertStrength(0f)

        interactions.tryEmit(HoverInteraction.Enter())
        advanceTwoFrames()
        assertStrength(0.5f)
    }

    @Test
    fun unfocusWhileHoveredLeavesTheFadeRunning() = strengthTest { interactions ->
        val focus = FocusInteraction.Focus()
        val press = PressInteraction.Press(Offset.Zero)
        listOf(HoverInteraction.Enter(), focus, press).forEach(interactions::tryEmit)
        advanceTwoFrames()
        interactions.tryEmit(PressInteraction.Release(press))
        mainClock.advanceTimeBy(100)

        interactions.tryEmit(FocusInteraction.Unfocus(focus))
        advanceTwoFrames()
        assertTrue(strength() > 0.55f, "was ${strength()}")
        mainClock.advanceTimeBy(1_000)
        assertStrength(0.5f)
    }

    private fun strengthTest(test: ComposeUiTest.(MutableInteractionSource) -> Unit) = runComposeUiTest {
        val interactions = MutableInteractionSource()
        show {
            Box(
                Modifier
                    .testTag(TAG)
                    .size(100.dp)
                    .indication(interactions, HighlightIndication(Color.Black))
                    .background(Color.White)
            )
        }
        test(interactions)
    }

    /** Measures far from the touch, right after it: a ripple would not have reached that point yet. */
    private fun assertPressFeedback(
        atRest: Color,
        darkTheme: Boolean = false,
        content: @Composable () -> Unit,
    ) = runComposeUiTest {
        show(darkTheme, content)
        assertColor(atRest)

        onNodeWithTag(TAG).performTouchInput { down(Offset(width - 5f, centerY)) }
        advanceTwoFrames()
        val highlightColor = (if (darkTheme) AppColorSchemeDark else AppColorSchemeLight).highlightColor
        val pressed = highlightColor.compositeOver(atRest)
        assertColor(pressed)
        mainClock.advanceTimeBy(2_000)
        assertColor(pressed)

        onNodeWithTag(TAG).performTouchInput { up() }
        mainClock.advanceTimeBy(1_000)
        assertColor(atRest)
    }

    /** Has no interaction source, so Compose creates the overlay during the first press. */
    @Composable
    private fun ClickableBox(background: Color = Color.White) {
        Box(Modifier.testTag(TAG).size(100.dp).background(background).clickable(onClick = {}))
    }

    private fun ComposeUiTest.show(darkTheme: Boolean = false, content: @Composable () -> Unit) {
        setContent { AppTheme(darkTheme = darkTheme, content = content) }
        waitForIdle()
        mainClock.autoAdvance = false
    }

    private fun ComposeUiTest.advanceTwoFrames() = repeat(2) { mainClock.advanceTimeByFrame() }

    private fun ComposeUiTest.color(): Color {
        val pixels = onNodeWithTag(TAG).captureToImage().toPixelMap()
        return pixels[pixels.width / 8, pixels.height / 2]
    }

    private fun ComposeUiTest.strength() = 1f - color().red

    private fun ComposeUiTest.assertStrength(expected: Float) = assertEquals(expected, strength(), absoluteTolerance = 0.01f)

    private fun ComposeUiTest.assertColor(expected: Color) {
        val actual = color()
        val channels = listOf(expected.red to actual.red, expected.green to actual.green, expected.blue to actual.blue)
        channels.forEach { (want, got) ->
            assertEquals(want, got, absoluteTolerance = 0.01f, "expected $expected, was $actual")
        }
    }
}
