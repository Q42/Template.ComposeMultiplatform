package nl.q42.template.feature.samplehome.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch
import nl.q42.template.core.ui.compose.OnLifecycleStop
import nl.q42.template.core.ui.compose.composables.text.BodyText
import nl.q42.template.core.ui.compose.composables.widgets.AppButton
import nl.q42.template.core.ui.compose.composables.window.ColumnScreenContent
import nl.q42.template.core.ui.compose.composables.window.ScaffoldWithAppBar
import nl.q42.template.core.ui.resources.Res
import nl.q42.template.core.ui.resources.sample_video_poc_action_load
import nl.q42.template.core.ui.resources.sample_video_poc_action_pause
import nl.q42.template.core.ui.resources.sample_video_poc_action_play
import nl.q42.template.core.ui.resources.sample_video_poc_action_restart
import nl.q42.template.core.ui.resources.sample_video_poc_current_source
import nl.q42.template.core.ui.resources.sample_video_poc_local_path_label
import nl.q42.template.core.ui.resources.sample_video_poc_media_type
import nl.q42.template.core.ui.resources.sample_video_poc_media_type_audio
import nl.q42.template.core.ui.resources.sample_video_poc_media_type_video
import nl.q42.template.core.ui.resources.sample_video_poc_mediamp_title
import nl.q42.template.core.ui.resources.sample_video_poc_source_local
import nl.q42.template.core.ui.resources.sample_video_poc_source_mode
import nl.q42.template.core.ui.resources.sample_video_poc_source_streaming
import nl.q42.template.core.ui.resources.sample_video_poc_stream_option_audio_1
import nl.q42.template.core.ui.resources.sample_video_poc_stream_option_1
import nl.q42.template.core.ui.resources.sample_video_poc_stream_option_2
import nl.q42.template.core.ui.resources.sample_video_poc_time_progress
import nl.q42.template.core.ui.resources.sample_video_poc_toggle_playlist
import nl.q42.template.core.ui.resources.sample_video_poc_toggle_seekbar
import nl.q42.template.core.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource
import org.openani.mediamp.PlaybackEvent
import org.openani.mediamp.compose.MediampPlayerSurface
import org.openani.mediamp.compose.rememberMediampPlayer
import org.openani.mediamp.playUri
import org.openani.mediamp.togglePlayWhenReady

@Composable
fun MediaMpVideoPocScreen(
    onBackClicked: () -> Unit,
) {
    val player = rememberMediampPlayer()
    val scope = rememberCoroutineScope()
    val defaultLocalPath = defaultLocalVideoPath()

    val playerState by player.state.collectAsStateWithLifecycle()
    val currentPositionMillis by player.currentPositionMillis.collectAsStateWithLifecycle()
    val mediaProperties by player.mediaProperties.collectAsStateWithLifecycle()

    var mediaType by rememberSaveable { mutableStateOf(VideoPocMediaType.Video) }
    var sourceMode by rememberSaveable { mutableStateOf(VideoPocSourceMode.Streaming) }
    var selectedStreamIndex by rememberSaveable { mutableIntStateOf(0) }
    var localPathInput by rememberSaveable { mutableStateOf(defaultLocalPath) }
    var showSeekBar by rememberSaveable { mutableStateOf(true) }
    var autoPlaylist by rememberSaveable { mutableStateOf(false) }
    var playlistIndex by rememberSaveable { mutableIntStateOf(0) }
    var currentSource by rememberSaveable { mutableStateOf(VideoPocDemoSources.streamVideoUrls.first()) }
    var seekSliderPosition by remember { mutableFloatStateOf(0f) }
    var isUserSeeking by remember { mutableStateOf(false) }

    val durationMillis = mediaProperties?.durationMillis ?: 0L

    OnLifecycleStop {
        player.pause()
    }

    LaunchedEffect(currentPositionMillis, durationMillis, isUserSeeking) {
        if (!isUserSeeking && durationMillis > 0) {
            seekSliderPosition = (currentPositionMillis.toFloat() / durationMillis.toFloat()).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(autoPlaylist, mediaType, player) {
        if (!autoPlaylist) return@LaunchedEffect
        player.events.filterIsInstance<PlaybackEvent.MediaEnded>().collect {
            val streamUrls = mediaType.streamingUrls()
            playlistIndex = (playlistIndex + 1) % streamUrls.size
            currentSource = streamUrls[playlistIndex]
            player.playUri(currentSource)
        }
    }

    LaunchedEffect(mediaType) {
        selectedStreamIndex = 0
        playlistIndex = 0
        currentSource = if (mediaType == VideoPocMediaType.Video) {
            VideoPocDemoSources.streamVideoUrls.first()
        } else {
            VideoPocDemoSources.streamAudioUrls.first()
        }
    }

    fun selectedSourceUri(): String = when (sourceMode) {
        VideoPocSourceMode.Streaming -> mediaType.streamingUrls()[selectedStreamIndex]
        VideoPocSourceMode.LocalFile -> localPathInput.toPlayableVideoUri()
    }

    ScaffoldWithAppBar(
        title = stringResource(Res.string.sample_video_poc_mediamp_title),
        onNavIconClicked = onBackClicked,
    ) { insetsPadding ->
        ColumnScreenContent(
            insetsPadding = insetsPadding,
            contentPadding = Dimens.screenContentPadding,
            content = {
                BodyText(stringResource(Res.string.sample_video_poc_media_type))

                MediaMpMediaTypeSelector(
                    mediaType = mediaType,
                    onMediaTypeChanged = { mediaType = it },
                )

                BodyText(stringResource(Res.string.sample_video_poc_source_mode))

                MediaMpSourceModeSelector(
                    mediaType = mediaType,
                    sourceMode = sourceMode,
                    onSourceModeChanged = { sourceMode = it },
                    selectedStreamIndex = selectedStreamIndex,
                    onSelectedStreamIndexChanged = {
                        selectedStreamIndex = it
                        playlistIndex = it
                    },
                    localPathInput = localPathInput,
                    onLocalPathInputChanged = { localPathInput = it },
                )

                AppButton(
                    text = stringResource(Res.string.sample_video_poc_action_load),
                    onClick = {
                        val sourceUri = selectedSourceUri()
                        if (sourceUri.isNotEmpty()) {
                            currentSource = sourceUri
                            autoPlaylist = false
                            scope.launch {
                                player.playUri(sourceUri)
                            }
                        }
                    },
                )

                AppButton(
                    text = stringResource(
                        if (playerState.playWhenReady) {
                            Res.string.sample_video_poc_action_pause
                        } else {
                            Res.string.sample_video_poc_action_play
                        },
                    ),
                    onClick = player::togglePlayWhenReady,
                )

                AppButton(
                    text = stringResource(Res.string.sample_video_poc_action_restart),
                    onClick = {
                        scope.launch {
                            if (currentSource.isNotBlank()) {
                                player.playUri(currentSource, playWhenReady = true, startPositionMillis = 0L)
                            }
                        }
                    },
                )

                MediaMpToggleRow(
                    text = stringResource(Res.string.sample_video_poc_toggle_seekbar),
                    checked = showSeekBar,
                    onCheckedChanged = { showSeekBar = it },
                )

                MediaMpToggleRow(
                    text = stringResource(Res.string.sample_video_poc_toggle_playlist),
                    checked = autoPlaylist,
                    onCheckedChanged = { enabled ->
                        autoPlaylist = enabled
                        if (enabled) {
                            val streamUrls = mediaType.streamingUrls()
                            scope.launch {
                                playlistIndex = 0
                                currentSource = streamUrls.first()
                                player.playUri(currentSource)
                            }
                        }
                    },
                )

                BodyText(
                    stringResource(
                        Res.string.sample_video_poc_current_source,
                        currentSource,
                    ),
                )

                MediampPlayerSurface(
                    mediampPlayer = player,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.spacingExtraLarge * 8),
                )

                if (showSeekBar) {
                    Slider(
                        value = seekSliderPosition,
                        onValueChange = {
                            isUserSeeking = true
                            seekSliderPosition = it
                        },
                        onValueChangeFinished = {
                            isUserSeeking = false
                            if (durationMillis > 0L) {
                                player.seekTo((durationMillis * seekSliderPosition).toLong())
                            }
                        },
                        valueRange = 0f..1f,
                    )
                }

                BodyText(
                    stringResource(
                        Res.string.sample_video_poc_time_progress,
                        currentPositionMillis.toMinutesSeconds(),
                        durationMillis.toMinutesSeconds(),
                    ),
                )
            },
        )
    }
}

@Composable
private fun MediaMpSourceModeSelector(
    mediaType: VideoPocMediaType,
    sourceMode: VideoPocSourceMode,
    onSourceModeChanged: (VideoPocSourceMode) -> Unit,
    selectedStreamIndex: Int,
    onSelectedStreamIndexChanged: (Int) -> Unit,
    localPathInput: String,
    onLocalPathInputChanged: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = sourceMode == VideoPocSourceMode.Streaming,
            onClick = { onSourceModeChanged(VideoPocSourceMode.Streaming) },
        )
        BodyText(stringResource(Res.string.sample_video_poc_source_streaming))
    }

    if (sourceMode == VideoPocSourceMode.Streaming) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(
                selected = selectedStreamIndex == 0,
                onClick = { onSelectedStreamIndexChanged(0) },
            )
            BodyText(
                stringResource(
                    if (mediaType == VideoPocMediaType.Video) {
                        Res.string.sample_video_poc_stream_option_1
                    } else {
                        Res.string.sample_video_poc_stream_option_audio_1
                    },
                ),
            )
        }
        if (mediaType == VideoPocMediaType.Video) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                RadioButton(
                    selected = selectedStreamIndex == 1,
                    onClick = { onSelectedStreamIndexChanged(1) },
                )
                BodyText(stringResource(Res.string.sample_video_poc_stream_option_2))
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = sourceMode == VideoPocSourceMode.LocalFile,
            onClick = { onSourceModeChanged(VideoPocSourceMode.LocalFile) },
        )
        BodyText(stringResource(Res.string.sample_video_poc_source_local))
    }

    if (sourceMode == VideoPocSourceMode.LocalFile) {
        OutlinedTextField(
            value = localPathInput,
            onValueChange = onLocalPathInputChanged,
            modifier = Modifier.fillMaxWidth(),
            label = { BodyText(stringResource(Res.string.sample_video_poc_local_path_label)) },
            singleLine = true,
        )
    }
}

@Composable
private fun MediaMpMediaTypeSelector(
    mediaType: VideoPocMediaType,
    onMediaTypeChanged: (VideoPocMediaType) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = mediaType == VideoPocMediaType.Video,
            onClick = { onMediaTypeChanged(VideoPocMediaType.Video) },
        )
        BodyText(stringResource(Res.string.sample_video_poc_media_type_video))
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = mediaType == VideoPocMediaType.Audio,
            onClick = { onMediaTypeChanged(VideoPocMediaType.Audio) },
        )
        BodyText(stringResource(Res.string.sample_video_poc_media_type_audio))
    }
}

private fun VideoPocMediaType.streamingUrls(): List<String> = when (this) {
    VideoPocMediaType.Video -> VideoPocDemoSources.streamVideoUrls
    VideoPocMediaType.Audio -> VideoPocDemoSources.streamAudioUrls
}

@Composable
private fun MediaMpToggleRow(
    text: String,
    checked: Boolean,
    onCheckedChanged: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BodyText(text)
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChanged,
        )
    }
}

private fun Long.toMinutesSeconds(): String {
    val totalSeconds = (this / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return "${minutes}:${seconds.toString().padStart(2, '0')}"
}
