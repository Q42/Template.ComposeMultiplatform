package nl.q42.template.core.ui.compose.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import nl.q42.template.core.ui.compose.composables.text.BodyText
import nl.q42.template.core.ui.compose.composables.text.H1Text
import nl.q42.template.core.ui.compose.composables.widgets.AppButton
import nl.q42.template.core.ui.resources.Res
import nl.q42.template.core.ui.resources.action_retry
import nl.q42.template.core.ui.theme.Dimens
import nl.q42.template.core.ui.theme.PreviewAppTheme
import org.jetbrains.compose.resources.stringResource

@Composable
fun ErrorContent(
    title: String,
    subtitle: String? = null,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Column(
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = CenterHorizontally,
        modifier = modifier.padding(Dimens.screenContentPadding),
    ) {
        H1Text(text = title)

        subtitle?.let {
            Spacer(Modifier.size(Dimens.spacingSmall))
            BodyText(
                text = it,
                textAlign = TextAlign.Center,
            )
        }

        onRetry?.let { retryAction ->
            Spacer(Modifier.size(Dimens.spacingLarge))
            AppButton(
                text = stringResource(Res.string.action_retry),
                onClick = retryAction,
            )
        }
    }
}

@Preview
@Composable
private fun ErrorContentPreview() {
    PreviewAppTheme {
        ErrorContent(
            title = "Something went wrong",
            subtitle = "Please check your connection and try again.",
            onRetry = {},
        )
    }
}

@Preview
@Composable
private fun ErrorContentPreviewWithoutRetry() {
    PreviewAppTheme {
        ErrorContent(
            title = "Something went wrong",
            subtitle = "Please try again later.",
        )
    }
}

@Preview
@Composable
private fun ErrorContentWithoutSubTitle() {
    PreviewAppTheme {
        ErrorContent(
            title = "Something went wrong",
            onRetry = {},
        )
    }
}
