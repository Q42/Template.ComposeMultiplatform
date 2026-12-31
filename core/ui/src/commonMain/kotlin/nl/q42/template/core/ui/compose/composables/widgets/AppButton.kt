package nl.q42.template.core.ui.compose.composables.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import nl.q42.template.core.ui.compose.indicator.buttonClickable
import nl.q42.template.core.ui.theme.AppTheme
import nl.q42.template.core.ui.theme.Dimens
import nl.q42.template.core.ui.theme.PreviewAppTheme

/**
 * Built from [Surface] and [buttonClickable] instead of Material's `Button`, which ignores the platform's press
 * feedback: see [platformIndication][nl.q42.template.core.ui.compose.indicator.platformIndication].
 */
@Composable
fun AppButton(
    text: String,
    enabled: Boolean = true,
    modifier: Modifier = Modifier,
    shape: Shape = ButtonDefaults.shape,
    colors: ButtonColors = ButtonDefaults.buttonColors(
        containerColor = AppTheme.colors.accent,
        contentColor = AppTheme.colors.buttonText,
        disabledContentColor = AppTheme.colors.buttonText.copy(alpha = 0.5f),
        disabledContainerColor = AppTheme.colors.accent.copy(alpha = 0.5f)
    ),
    contentPadding: PaddingValues = Dimens.buttonPadding,
    textStyle: TextStyle = AppTheme.typography.body,
    onClick: () -> Unit,
) {
    val contentColor = if (enabled) colors.contentColor else colors.disabledContentColor
    Surface(
        modifier = modifier,
        shape = shape,
        // buttonClickable draws the background, which fades while pressed on iOS
        color = Color.Transparent,
        contentColor = contentColor,
    ) {
        ProvideTextStyle(textStyle) {
            Row(
                modifier = Modifier
                    .buttonClickable(
                        containerColor = if (enabled) colors.containerColor else colors.disabledContainerColor,
                        enabled = enabled,
                        onClick = onClick,
                    )
                    .defaultMinSize(
                        minWidth = ButtonDefaults.MinWidth,
                        minHeight = Dimens.buttonHeight
                    )
                    .padding(contentPadding),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = text,
                    style = textStyle,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
@Preview
private fun AppButtonPreview() {
    PreviewAppTheme {
        AppButton(
            text = "Button",
            onClick = {}
        )
    }
}
