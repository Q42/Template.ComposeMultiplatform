package nl.q42.template.core.ui.compose.indicator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.Interaction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.TouchInjectionScope
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import nl.q42.template.core.ui.compose.composables.widgets.AppButton
import nl.q42.template.core.ui.compose.composables.widgets.AppIconButton
import nl.q42.template.core.ui.compose.composables.widgets.AppTextButton
import nl.q42.template.core.ui.theme.AppColorSchemeLight
import nl.q42.template.core.ui.theme.AppTheme
import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals

private val Backdrop = Color.White
private val Accent = AppColorSchemeLight.accent
private val PressedAccent = Accent.copy(alpha = 0.75f).compositeOver(Backdrop)

@OptIn(ExperimentalTestApi::class)
class ButtonClickableTest {
    private var clicks = 0

    // What a pressed button looks like

    @Test
    fun appButtonFadesItsBackgroundAndItsLabelApart() {
        val label = AppColorSchemeLight.buttonText.copy(alpha = 0.75f).compositeOver(PressedAccent)
        assertPressedLook(background = PressedAccent, content = label) { AppButton("Button", onClick = {}) }
    }

    @Test
    fun appTextButtonFadesItsText() = assertPressedLook(background = Backdrop, content = fadedBlack()) {
        AppTextButton("Button", contentColor = Color.Black, onClick = {})
    }

    @Test
    fun appIconButtonFadesItsIcon() = assertPressedLook(background = Backdrop, content = fadedBlack()) {
        AppIconButton(onClick = {}) { Box(Modifier.size(20.dp).background(Color.Black)) }
    }

    @Test
    fun disabledButtonDoesNotChange() = runComposeUiTest {
        showButton { AppButton("Button", enabled = false, onClick = {}) }
        val atRest = backgroundColor()
        onButton().performTouchInput { down(center) }
        advanceTwoFrames()
        assertColor(atRest, backgroundColor())
    }

    @Test
    fun hoverShowsTheOverlayUntilTheButtonIsPressed() = runComposeUiTest {
        showButton { AppButton("Button", onClick = {}) }
        onButton().performMouseInput { moveTo(center) }
        advanceTwoFrames()
        val highlight = AppColorSchemeLight.highlightColor
        assertColor(highlight.copy(alpha = highlight.alpha / 2).compositeOver(Accent), backgroundColor())

        onButton().performMouseInput { press() }
        advanceTwoFrames()
        assertColor(PressedAccent, backgroundColor())
    }

    @Test
    fun slidingFarOffEndsThePressedLook() = runComposeUiTest {
        showButton { AppButton("Button", onClick = {}) }
        onButton().performTouchInput { down(center) }
        advanceTwoFrames()
        onButton().performTouchInput { moveTo(below(60)) }
        mainClock.advanceTimeBy(400)
        assertColor(PressedAccent, backgroundColor())

        onButton().performTouchInput { moveTo(below(80)) }
        mainClock.advanceTimeBy(400)
        assertColor(Accent, backgroundColor())
    }

    // Which touches click

    @Test
    fun tapClicksOnce() = assertClicks(1) {
        down(center)
        up()
    }

    @Test
    fun liftingJustOutsideClicks() = assertClicks(1) {
        down(center)
        moveTo(below(60))
        up()
    }

    @Test
    fun liftingFarOutsideDoesNotClick() = assertClicks(0) {
        down(center)
        moveTo(below(60))
        moveTo(below(80))
        up()
    }

    @Test
    fun comingBackFromFarOutsideClicks() = assertClicks(1) {
        down(center)
        moveTo(below(80))
        moveTo(center)
        up()
    }

    @Test
    fun liftingInsideAfterSlidingOffClicksOnce() = assertClicks(1) {
        down(center)
        moveTo(below(20))
        moveTo(center)
        up()
    }

    @Test
    fun touchCancelledByTheSystemDoesNotClick() = assertClicks(0) {
        down(center)
        moveTo(below(20))
        cancel()
    }

    @Test
    fun secondFingerDoesNotClickTwice() = assertClicks(1) {
        down(0, center)
        down(1, center)
        moveTo(0, below(20))
        up(0)
        up(1)
    }

    /** Measured on UIButton and SwiftUI's Button: once the first finger has left the button, no other finger clicks. */
    @Test
    fun secondFingerDoesNotClickForAFirstThatLeft() = assertClicks(0) {
        down(0, center)
        down(1, center)
        moveTo(0, below(80))
        up(0)
        up(1)
    }

    @Test
    fun secondFingerThatComesLaterDoesNotClickEither() = assertClicks(0) {
        down(0, center)
        moveTo(0, below(80))
        down(1, center)
        up(0)
        moveBy(1, Offset(2f, 0f))
        up(1)
    }

    @Test
    fun disabledButtonDoesNotClick() = assertClicks(0, enabled = false) {
        down(center)
        moveTo(below(20))
        up()
    }

    @Test
    fun scrollTakesThePressOver() = assertClicks(0, inScrollContainer = true) {
        down(center)
        repeat(6) { moveBy(Offset(0f, -10.dp.toPx())) }
        up()
    }

    /** Sideways the container doesn't scroll, so the press goes on outside the button until the finger scrolls. */
    @Test
    fun scrollTakesThePressOverOutsideTheButtonToo() = assertClicks(0, inScrollContainer = true) {
        down(Offset(width - 2f, centerY))
        moveBy(Offset(10.dp.toPx(), 0f))
        repeat(6) { moveBy(Offset(0f, -10.dp.toPx())) }
        up()
    }

    // The interactions of the press outside the button

    @Test
    fun pressFollowsTheFinger() = pressTest { isPressed ->
        touch { down(center) }
        assertEquals(true, isPressed())
        touch { moveTo(below(60)) }
        assertEquals(true, isPressed())
        touch { moveTo(below(80)) }
        assertEquals(false, isPressed())
        touch { moveTo(below(60)) }
        assertEquals(true, isPressed())
        touch { up() }
        assertEquals(false, isPressed())
    }

    @Test
    fun disablingTheButtonEndsAPressOutsideIt() {
        var enabled by mutableStateOf(true)
        pressTest({ enabled }) { isPressed ->
            touch {
                down(center)
                moveTo(below(20))
            }
            assertEquals(true, isPressed())
            enabled = false
            waitForIdle()
            assertEquals(false, isPressed())
            touch { up() }
            assertEquals(0, clicks)
        }
    }

    /** The last interaction counts, as for the pressed look. */
    private fun pressTest(
        enabled: () -> Boolean = { true },
        test: ComposeUiTest.(isPressed: () -> Boolean) -> Unit,
    ) = runComposeUiTest {
        val interactions = MutableInteractionSource()
        var last: Interaction? = null
        setContent {
            LaunchedEffect(Unit) { interactions.interactions.collect { last = it } }
            Box(
                Modifier
                    .size(100.dp)
                    .keepPressOutside(interactions, enabled()) { clicks++ }
                    .clickable(interactions, indication = null, enabled = enabled()) { clicks++ }
            )
        }
        waitForIdle()
        test { last is PressInteraction.Press }
    }

    private fun assertClicks(
        expected: Int,
        enabled: Boolean = true,
        inScrollContainer: Boolean = false,
        gesture: TouchInjectionScope.() -> Unit,
    ) = runComposeUiTest {
        setContent {
            AppTheme(darkTheme = false) {
                val scroll = if (inScrollContainer) Modifier.verticalScroll(rememberScrollState()) else Modifier
                Column(Modifier.height(200.dp).then(scroll)) {
                    AppButton("Button", enabled = enabled, onClick = { clicks++ })
                    if (inScrollContainer) Spacer(Modifier.height(1_000.dp))
                }
            }
        }
        touch(gesture)
        assertEquals(expected, clicks)
    }

    private fun ComposeUiTest.touch(gesture: TouchInjectionScope.() -> Unit) {
        onButton().performTouchInput(gesture)
        waitForIdle()
    }

    private fun TouchInjectionScope.below(distance: Int) = Offset(centerX, height + distance.dp.toPx())

    private fun fadedBlack() = Color.Black.copy(alpha = 0.2f).compositeOver(Backdrop)

    /** Measures far from the touch, right after it: a ripple would not have reached that point yet. */
    private fun assertPressedLook(background: Color, content: Color, button: @Composable () -> Unit) =
        runComposeUiTest {
            showButton(button)
            val backgroundAtRest = backgroundColor()
            val contentAtRest = contentColor()

            onButton().performTouchInput { down(Offset(width - 5f, centerY)) }
            repeat(2) {
                advanceTwoFrames()
                assertColor(background, backgroundColor())
                assertColor(content, contentColor())
                mainClock.advanceTimeBy(2_000)
            }

            onButton().performTouchInput { up() }
            mainClock.advanceTimeBy(1_000)
            assertColor(backgroundAtRest, backgroundColor())
            assertColor(contentAtRest, contentColor())
        }

    /** At an iPhone's density: at density 1 a letter's strokes are too thin for a pixel in the label's own colour. */
    private fun ComposeUiTest.showButton(button: @Composable () -> Unit) {
        setContent {
            AppTheme(darkTheme = false) {
                CompositionLocalProvider(LocalDensity provides Density(3f)) {
                    Box(Modifier.background(Backdrop)) { button() }
                }
            }
        }
        waitForIdle()
        mainClock.autoAdvance = false
    }

    private fun ComposeUiTest.onButton() = onNode(hasClickAction())

    private fun ComposeUiTest.advanceTwoFrames() = repeat(2) { mainClock.advanceTimeByFrame() }

    private fun ComposeUiTest.pixels() = onButton().captureToImage().toPixelMap()

    private fun ComposeUiTest.backgroundColor() = pixels().let { it[12, it.height / 2] }

    /** The pixel that differs most from the background. */
    private fun ComposeUiTest.contentColor(): Color {
        val pixels = pixels()
        val background = pixels[12, pixels.height / 2]
        val candidates = (pixels.width / 4..pixels.width * 3 / 4).flatMap { x ->
            (pixels.height / 4..pixels.height * 3 / 4).map { y -> pixels[x, y] }
        }
        return candidates.maxBy { color ->
            channels(color).zip(channels(background)) { a, b -> abs(a - b) }.sum()
        }
    }

    private fun channels(color: Color) = listOf(color.red, color.green, color.blue)

    private fun assertColor(expected: Color, actual: Color) = channels(expected).zip(channels(actual)) { want, got ->
        assertEquals(want, got, absoluteTolerance = 0.01f, "expected $expected, was $actual")
    }.let { }
}
