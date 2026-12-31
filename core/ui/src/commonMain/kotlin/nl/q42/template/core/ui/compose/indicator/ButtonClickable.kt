package nl.q42.template.core.ui.compose.indicator

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * A `clickable` for a button, which also draws its background in [containerColor]. Clip to the button's shape first.
 *
 * On Android it shows the theme's ripple. On iOS it behaves like a native button:
 * - The background and the content each fade while pressed. A button without a background fades its content further.
 * - The press survives a finger that slides a little off the button.
 */
@Composable
expect fun Modifier.buttonClickable(
    containerColor: Color = Color.Transparent,
    enabled: Boolean = true,
    onClick: () -> Unit,
): Modifier
