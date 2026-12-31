package nl.q42.template.core.ui.compose.composables.widgets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import nl.q42.template.core.ui.resources.Res
import nl.q42.template.core.ui.resources.ic_share
import nl.q42.template.core.ui.theme.Dimens
import nl.q42.template.core.ui.theme.PreviewAppTheme
import org.jetbrains.compose.resources.painterResource

/** Looks like Material's `IconButton`, with the press feedback of the platform. */
@Composable
fun AppIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(Dimens.iconButtonSize)
            .clip(CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        icon()
    }
}

@Composable
@Preview
private fun AppIconButtonPreview() {
    PreviewAppTheme {
        AppIconButton(onClick = {}) {
            Icon(painter = painterResource(Res.drawable.ic_share), contentDescription = null)
        }
    }
}
