package nl.q42.template.feature.samplehome.ui

import androidx.compose.runtime.Composable

@Composable
internal expect fun defaultLocalVideoPath(): String

internal object VideoPocDemoSources {
    val streamUrls = listOf(
        "https://rijksaccapps.blob.core.windows.net/apps/familygame/v1/media/pip/en_1_intro.mp4",
        "https://rijksaccapps.blob.core.windows.net/apps/familygame/v1/media/pip/en_2_tussenmoment.mp4",
    )
}

internal enum class VideoPocSourceMode {
    Streaming,
    LocalFile,
}

internal fun String.toPlayableVideoUri(): String {
    val trimmed = trim()
    if (trimmed.isEmpty()) return ""

    return when {
        trimmed.startsWith("http://") -> trimmed
        trimmed.startsWith("https://") -> trimmed
        trimmed.startsWith("file://") -> trimmed
        trimmed.startsWith("content://") -> trimmed
        else -> "file://$trimmed"
    }
}
