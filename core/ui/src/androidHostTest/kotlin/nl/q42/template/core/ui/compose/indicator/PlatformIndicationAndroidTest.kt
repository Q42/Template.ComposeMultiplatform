package nl.q42.template.core.ui.compose.indicator

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.ripple
import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalMaterial3Api::class)
class PlatformIndicationAndroidTest {

    @Test
    fun pressFeedbackIsTheRippleInItsOwnColor() {
        assertEquals(ripple(color = Color.Red), platformIndication(rippleColor = Color.Red, highlightColor = Color.Blue))
        assertEquals(RippleConfiguration(color = Color.Red), platformRippleConfiguration(Color.Red))
    }
}
