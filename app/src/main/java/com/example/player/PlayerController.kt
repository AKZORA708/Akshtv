package com.example.player

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.VideoSize
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class PlayerUiState(
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val isMuted: Boolean = false,
    val hasRenderedFirstFrame: Boolean = false,
    val errorMessage: String? = null,
    val videoWidth: Int = 0,
    val videoHeight: Int = 0,
    val activeUrl: String? = null
)

@OptIn(UnstableApi::class)
class PlayerController(context: Context) {
    private val appContext = context.applicationContext

    private val httpDataSourceFactory = DefaultHttpDataSource.Factory()
        .setUserAgent("AkshxTV/1.0 (Linux; Android)")
        .setAllowCrossProtocolRedirects(true)
        .setConnectTimeoutMs(10_000)
        .setReadTimeoutMs(15_000)

    private val loadControl = DefaultLoadControl.Builder()
        .setBufferDurationsMs(
            /* minBufferMs = */ 6_000,
            /* maxBufferMs = */ 30_000,
            /* bufferForPlaybackMs = */ 1_500,
            /* bufferForPlaybackAfterRebufferMs = */ 3_000
        )
        .build()

    val exoPlayer: ExoPlayer = ExoPlayer.Builder(appContext)
        .setMediaSourceFactory(DefaultMediaSourceFactory(httpDataSourceFactory))
        .setLoadControl(loadControl)
        .build()

    private val _state = MutableStateFlow(PlayerUiState())
    val state: StateFlow<PlayerUiState> = _state.asStateFlow()

    private val listener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _state.update { it.copy(isPlaying = isPlaying) }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            _state.update {
                it.copy(
                    isBuffering = playbackState == Player.STATE_BUFFERING,
                    errorMessage = if (playbackState == Player.STATE_READY) null else it.errorMessage
                )
            }
        }

        override fun onRenderedFirstFrame() {
            _state.update { it.copy(hasRenderedFirstFrame = true, errorMessage = null) }
        }

        override fun onVideoSizeChanged(videoSize: VideoSize) {
            _state.update {
                it.copy(videoWidth = videoSize.width, videoHeight = videoSize.height)
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            _state.update {
                it.copy(
                    isPlaying = false,
                    isBuffering = false,
                    errorMessage = error.errorCodeName.replace('_', ' ')
                )
            }
        }
    }

    init {
        exoPlayer.addListener(listener)
    }

    fun playStream(url: String, autoPlay: Boolean = true, compactDataMode: Boolean = false) {
        val current = _state.value.activeUrl
        if (current == url && _state.value.errorMessage == null) {
            if (autoPlay && !exoPlayer.isPlaying) {
                exoPlayer.play()
            }
            return
        }

        applyTrackConstraints(compactDataMode)
        _state.update {
            it.copy(
                activeUrl = url,
                isBuffering = true,
                hasRenderedFirstFrame = false,
                errorMessage = null,
                videoWidth = 0,
                videoHeight = 0
            )
        }

        val uri = Uri.parse(url)
        val isHls = url.contains(".m3u8", ignoreCase = true) ||
            url.contains("hls", ignoreCase = true) ||
            url.contains("playlist", ignoreCase = true)

        if (isHls) {
            val mediaItem = MediaItem.Builder()
                .setUri(uri)
                .setMimeType(MimeTypes.APPLICATION_M3U8)
                .build()
            val hlsSource = HlsMediaSource.Factory(httpDataSourceFactory)
                .setAllowChunklessPreparation(true)
                .createMediaSource(mediaItem)
            exoPlayer.setMediaSource(hlsSource)
        } else {
            exoPlayer.setMediaItem(MediaItem.fromUri(uri))
        }
        exoPlayer.playWhenReady = autoPlay
        exoPlayer.prepare()
    }

    fun retry(compactDataMode: Boolean = false) {
        val url = _state.value.activeUrl ?: return
        _state.update {
            it.copy(activeUrl = null, errorMessage = null, isBuffering = true)
        }
        playStream(url, autoPlay = true, compactDataMode = compactDataMode)
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
        } else {
            if (_state.value.errorMessage != null) {
                retry()
            } else {
                exoPlayer.play()
            }
        }
    }

    fun toggleMute() {
        val nextMuted = !_state.value.isMuted
        exoPlayer.volume = if (nextMuted) 0f else 1f
        _state.update { it.copy(isMuted = nextMuted) }
    }

    fun pause() {
        exoPlayer.pause()
    }

    fun applyTrackConstraints(compactDataMode: Boolean) {
        val paramsBuilder = exoPlayer.trackSelectionParameters.buildUpon()
        if (compactDataMode) {
            paramsBuilder.setMaxVideoSize(854, 480)
        } else {
            paramsBuilder.clearVideoSizeConstraints()
        }
        exoPlayer.trackSelectionParameters = paramsBuilder.build()
    }

    fun release() {
        exoPlayer.removeListener(listener)
        exoPlayer.release()
    }
}
