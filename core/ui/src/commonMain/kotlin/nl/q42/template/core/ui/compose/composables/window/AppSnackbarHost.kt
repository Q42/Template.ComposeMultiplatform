package nl.q42.template.core.ui.compose.composables.window

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarVisuals
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import nl.q42.template.core.ui.compose.composables.widgets.AppTextButton
import nl.q42.template.core.ui.compose.get
import nl.q42.template.core.ui.presentation.SnackBarSpec
import nl.q42.template.core.ui.theme.AppTheme
import nl.q42.template.core.ui.theme.Dimens
import nl.q42.template.core.ui.theme.PreviewAppTheme
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Composable
fun AppSnackbarHost(snackbarHostState: SnackbarHostState) {
    SnackbarHost(snackbarHostState) { data ->
        SnackBar(data)
    }
}

@Composable
private fun SnackBar(
    data: SnackbarData
) {
    val isError = (data.visuals as? AppSnackBarVisuals)?.isError ?: false
    val appColors = AppTheme.colors
    val contentColor = if (isError) appColors.errorContent else appColors.textSecondary

    Snackbar(
        modifier = Modifier.padding(Dimens.screenPaddingHorizontal),
        contentColor = contentColor,
        containerColor = if (isError) appColors.error else appColors.surfaceSecondary,
        action = {
            AppTextButton(
                text = data.visuals.actionLabel ?: "",
                contentColor = contentColor,
                textStyle = AppTheme.typography.body,
                onClick = { if (isError) data.dismiss() else data.performAction() }
            )
        }
    ) {
        Text(
            text = data.visuals.message,
            style = AppTheme.typography.label,
        )
    }
}

@Composable
fun SnackBarSpec.toSnackBarVisuals() = AppSnackBarVisuals(
    message = message.get(),
    actionLabel = actionLabel ?: "",
    withDismissAction = withDismissAction,
    isError = isError,
    id = id
)

@Preview
@Composable
private fun SnackBarPreview() {
    val data = object : SnackbarData {
        override val visuals: SnackbarVisuals
            get() = AppSnackBarVisuals("This is a snackbar", "Action", isError = false)

        override fun dismiss() {}

        override fun performAction() {}
    }

    PreviewAppTheme {
        SnackBar(data = data)
    }
}

@Preview
@Composable
fun SnackBarPreviewError() {
    val data = object : SnackbarData {
        override val visuals: SnackbarVisuals
            get() = AppSnackBarVisuals(
                "This is an error snackbar with very long text",
                isError = true
            )

        override fun dismiss() {}

        override fun performAction() {}
    }

    PreviewAppTheme {
        SnackBar(data = data)
    }
}

@OptIn(ExperimentalUuidApi::class)
class AppSnackBarVisuals(
    override val message: String,
    override val actionLabel: String? = "",
    override val duration: SnackbarDuration = SnackbarDuration.Indefinite,
    override val withDismissAction: Boolean = false,
    val isError: Boolean,
    @Suppress("unused") val id: String = Uuid.random()
        .toString() // used to make every Snackbar unique so we can send the same message twice
) : SnackbarVisuals
