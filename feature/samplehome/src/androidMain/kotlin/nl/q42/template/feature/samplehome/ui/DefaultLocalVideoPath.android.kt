package nl.q42.template.feature.samplehome.ui

import android.os.Environment
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import co.touchlab.kermit.Logger

@Composable
internal actual fun defaultLocalVideoPath(): String {
    val context = LocalContext.current
    return remember(context) {
        val documents = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
        if (documents == null) {
            Logger.w("App Documents folder is unavailable")
            ""
        } else {
            documents.resolve("pip_loop.mp4").absolutePath
        }
    }
}
