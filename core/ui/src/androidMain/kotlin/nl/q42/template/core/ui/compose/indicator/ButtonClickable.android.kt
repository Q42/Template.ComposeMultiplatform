package nl.q42.template.core.ui.compose.indicator

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role

@Composable
actual fun Modifier.buttonClickable(containerColor: Color, enabled: Boolean, onClick: () -> Unit): Modifier =
    background(containerColor).clickable(enabled = enabled, role = Role.Button, onClick = onClick)
