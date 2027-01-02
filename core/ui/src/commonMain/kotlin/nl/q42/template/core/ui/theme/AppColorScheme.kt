package nl.q42.template.core.ui.theme

import androidx.compose.ui.graphics.Color

interface AppColorScheme {
    val buttonText: Color
    val accent: Color
    val textPrimary: Color
    val textSecondary: Color
    val surface: Color
    val surfaceSelected: Color
    val surfaceSecondary: Color
    val error: Color
    val errorContent: Color
    /**
     * iOS: drawn over a pressed clickable with this alpha, and at half strength on focus or hover. The app's buttons
     * fade while pressed instead.
     */
    val highlightColor: Color
    /** Dims the screen underneath during an iOS push/pop transition. */
    val navigationTransitionDim: Color
}
