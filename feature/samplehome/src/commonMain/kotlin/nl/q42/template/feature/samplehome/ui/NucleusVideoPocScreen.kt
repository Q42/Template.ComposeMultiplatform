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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import dev.nucleusframework.mediaplayer.InitialPlayerState
import dev.nucleusframework.mediaplayer.VideoPlayerSurface
import dev.nucleusframework.mediaplayer.rememberVideoPlayerState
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
import nl.q42.template.core.ui.resources.sample_video_poc_nucleus_title
import nl.q42.template.core.ui.resources.sample_video_poc_source_local
import nl.q42.template.core.ui.resources.sample_video_poc_source_mode
import nl.q42.template.core.ui.resources.sample_video_poc_source_streaming
import nl.q42.template.core.ui.resources.sample_video_poc_stream_option_1
import nl.q42.template.core.ui.resources.sample_video_poc_stream_option_2
import nl.q42.template.core.ui.resources.sample_video_poc_time_progress
import nl.q42.template.core.ui.resources.sample_video_poc_toggle_playlist
import nl.q42.template.core.ui.resources.sample_video_poc_toggle_seekbar
import nl.q42.template.core.ui.theme.Dimens
import org.jetbrains.compose.resources.stringResource

@Composable
fun NucleusVideoPocScreen(
    onBackClicked: () -> Unit,
) {
    val player = rememberVideoPlayerState()
    val defaultLocalPath = defaultLocalVideoPath()
    var sourceMode by rememberSaveable { mutableStateOf(VideoPocSourceMode.Streaming) }
    var selectedStreamIndex by rememberSaveable { mutableIntStateOf(0) }
    var localPathInput by rememberSaveable { mutableStateOf(defaultLocalPath) }
    var showSeekBar by rememberSaveable { mutableStateOf(true) }
    var autoPlaylist by rememberSaveable { mutableStateOf(false) }
    var playlistIndex by rememberSaveable { mutableIntStateOf(0) }
    var currentSource by rememberSaveable { mutableStateOf(VideoPocDemoSources.streamUrls.first()) }

    OnLifecycleStop {
        player.pause()
    }

    LaunchedEffect(autoPlaylist) {
        player.onPlaybackEnded = if (autoPlaylist) {
            {
                playlistIndex = (playlistIndex + 1) % VideoPocDemoSources.streamUrls.size
                currentSource = VideoPocDemoSources.streamUrls[playlistIndex]
                player.openUri(currentSource)
            }
        } else {
            null
        }
    }

    fun selectedSourceUri(): String = when (sourceMode) {
        VideoPocSourceMode.Streaming -> VideoPocDemoSources.streamUrls[selectedStreamIndex]
        VideoPocSourceMode.LocalFile -> localPathInput.toPlayableVideoUri()
    }

    ScaffoldWithAppBar(
        title = stringResource(Res.string.sample_video_poc_nucleus_title),
        onNavIconClicked = onBackClicked,
    ) { insetsPadding ->
        ColumnScreenContent(
            insetsPadding = insetsPadding,
            contentPadding = Dimens.screenContentPadding,
            content = {
                BodyText(stringResource(Res.string.sample_video_poc_source_mode))

                SourceModeSelector(
                    sourceMode = sourceMode,
                    onSourceModeChanged = { sourceMode = it },
                    selectedStreamIndex = selectedStreamIndex,
                    onSelectedStreamIndexChanged = { selectedStreamIndex = it },
                    localPathInput = localPathInput,
                    onLocalPathInputChanged = { localPathInput = it },
                )

                AppButton(
                    text = stringResource(Res.string.sample_video_poc_action_load),
                    onClick = {
                        val sourceUri = selectedSourceUri()
                        if (sourceUri.isNotEmpty()) {
                            currentSource = sourceUri
                            if (autoPlaylist && sourceMode == VideoPocSourceMode.Streaming && selectedStreamIndex in VideoPocDemoSources.streamUrls.indices) {
                                playlistIndex = selectedStreamIndex
                                player.openUri(
                                    VideoPocDemoSources.streamUrls[selectedStreamIndex],
                                    initializeplayerState = InitialPlayerState.PLAY,
                                )
                            } else {
                                player.openUri(sourceUri)
                            }
                        }
                    },
                )

                AppButton(
                    text = stringResource(
                        if (player.isPlaying) {
                            Res.string.sample_video_poc_action_pause
                        } else {
                            Res.string.sample_video_poc_action_play
                        },
                    ),
                    onClick = {
                        if (player.isPlaying) {
                            player.pause()
                        } else {
                            player.play()
                        }
                    },
                )

                AppButton(
                    text = stringResource(Res.string.sample_video_poc_action_restart),
                    onClick = player::restart,
                )

                ToggleRow(
                    text = stringResource(Res.string.sample_video_poc_toggle_seekbar),
                    checked = showSeekBar,
                    onCheckedChanged = { showSeekBar = it },
                )

                ToggleRow(
                    text = stringResource(Res.string.sample_video_poc_toggle_playlist),
                    checked = autoPlaylist,
                    onCheckedChanged = { autoPlaylist = it },
                )

                BodyText(
                    stringResource(
                        Res.string.sample_video_poc_current_source,
                        currentSource,
                    ),
                )

                VideoPlayerSurface(
                    playerState = player,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(Dimens.spacingExtraLarge * 8),
                    contentScale = ContentScale.Fit,
                )

                if (showSeekBar) {
                    Slider(
                        value = player.sliderPos,
                        onValueChange = { player.seekStart(it) },
                        onValueChangeFinished = player::seekFinished,
                        valueRange = 0f..1000f,
                    )
                }

                BodyText(
                    stringResource(
                        Res.string.sample_video_poc_time_progress,
                        player.positionText,
                        player.durationText,
                    ),
                )
            },
        )
    }
}

@Composable
private fun SourceModeSelector(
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
            BodyText(stringResource(Res.string.sample_video_poc_stream_option_1))
        }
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
private fun ToggleRow(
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
