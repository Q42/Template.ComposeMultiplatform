package nl.q42.template.core.ui.compose.indicator

import androidx.compose.foundation.Indication
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.ripple
import androidx.compose.ui.graphics.Color

actual fun platformIndication(rippleColor: Color, highlightColor: Color): Indication = ripple(color = rippleColor)

@OptIn(ExperimentalMaterial3Api::class)
internal actual fun platformRippleConfiguration(color: Color): RippleConfiguration? = RippleConfiguration(color = color)
