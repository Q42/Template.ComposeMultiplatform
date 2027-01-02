package nl.q42.template.core.ui.theme

import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color

@OptIn(ExperimentalMaterial3Api::class)
val NoRippleConfiguration: RippleConfiguration
    @Composable
    @ReadOnlyComposable
    get() = RippleConfiguration(
        color = Color.Transparent,
        rippleAlpha = RippleAlpha(0.0f, 0.0f, 0.0f, 0.0f)
    )
