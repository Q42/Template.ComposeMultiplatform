package nl.q42.template.core.ui.compose.composables.widgets

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import nl.q42.template.core.ui.theme.AppTheme
import nl.q42.template.core.ui.theme.PreviewAppTheme

/** Looks like Material's `TextButton`, with the press feedback of the platform. */
@Composable
fun AppTextButton(
    text: String,
    modifier: Modifier = Modifier,
    contentColor: Color = AppTheme.colors.textPrimary,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    onClick: () -> Unit,
) {
    AppButton(
        text = text,
        modifier = modifier.minimumInteractiveComponentSize(),
        colors = ButtonDefaults.textButtonColors(contentColor = contentColor),
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        textStyle = textStyle,
        onClick = onClick,
    )
}

@Composable
@Preview
private fun AppTextButtonPreview() {
    PreviewAppTheme {
        AppTextButton(text = "Button", onClick = {})
    }
}
