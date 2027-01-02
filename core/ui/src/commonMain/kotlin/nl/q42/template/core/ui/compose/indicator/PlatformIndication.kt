package nl.q42.template.core.ui.compose.indicator

import androidx.compose.foundation.Indication
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RippleConfiguration
import androidx.compose.ui.graphics.Color

/**
 * What a clickable shows while pressed: Material's ripple in [rippleColor] on Android, an overlay in [highlightColor]
 * on iOS. The alpha of [highlightColor] is the alpha of the overlay.
 *
 * `AppTheme` provides it as `LocalIndication`, so `Modifier.clickable` uses it by default. The app's buttons use
 * [buttonClickable] instead, because a native iOS button fades while pressed.
 *
 * Material 3 components with an `onClick` (`Button`, `TextButton`, `IconButton`, `Card`, ...) ignore `LocalIndication`
 * and always use a ripple, which is turned off on iOS (see [platformRippleConfiguration]). They show nothing there
 * while pressed, so use `AppButton`, `AppTextButton` or `AppIconButton`, or build your own button from
 * [buttonClickable].
 */
expect fun platformIndication(rippleColor: Color, highlightColor: Color): Indication

/** Configures the ripple inside Material components. Null on iOS: no ripples. */
@OptIn(ExperimentalMaterial3Api::class)
internal expect fun platformRippleConfiguration(color: Color): RippleConfiguration?
