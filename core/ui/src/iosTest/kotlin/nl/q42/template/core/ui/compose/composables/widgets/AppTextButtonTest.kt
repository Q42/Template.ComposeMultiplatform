package nl.q42.template.core.ui.compose.composables.widgets

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.text.TextLayoutResult
import nl.q42.template.core.ui.theme.AppTheme
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class AppTextButtonTest {

    @Test
    fun textLooksLikeMaterialsTextButton() = runComposeUiTest {
        setContent {
            AppTheme {
                Column {
                    TextButton(onClick = {}) { Text("Material") }
                    AppTextButton("App", onClick = {})
                }
            }
        }
        val material = textStyle("Material")
        val app = textStyle("App")
        assertEquals(material.fontSize, app.fontSize)
        assertEquals(material.fontWeight, app.fontWeight)
        assertEquals(material.letterSpacing, app.letterSpacing)
        assertEquals(material.lineHeight, app.lineHeight)
    }

    private fun ComposeUiTest.textStyle(text: String) = buildList<TextLayoutResult> {
        onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { getLayout -> assertTrue(getLayout(this)) }
    }.single().layoutInput.style
}
