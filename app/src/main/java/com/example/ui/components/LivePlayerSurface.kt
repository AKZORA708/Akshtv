package com.example.ui.components

import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.FullscreenExit
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Channel
import com.example.player.PlayerUiState
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun LivePlayerSurface(
    channel: Channel?,
    exoPlayer: ExoPlayer,
    playerState: PlayerUiState,
    isFavorite: Boolean,
    isFullscreen: Boolean,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleFavorite: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onNextChannel: () -> Unit,
    onPrevChannel: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val isPreview = LocalInspectionMode.current
    var controlsVisible by remember { mutableStateOf(true) }

    LaunchedEffect(controlsVisible, playerState.isPlaying, channel?.id) {
        if (controlsVisible && playerState.isPlaying && playerState.errorMessage == null) {
            delay(3600)
            controlsVisible = false
        }
    }

    val containerModifier = if (isFullscreen) {
        modifier.fillMaxSize().background(Color.Black)
    } else {
        modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
    }

    val shape = if (isFullscreen) RoundedCornerShape(0.dp) else RoundedCornerShape(24.dp)

    GlassCard(
        shape = shape,
        highlighted = !isFullscreen,
        accentColor = palette.primary,
        modifier = containerModifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF04070E))
                .clickable { controlsVisible = !controlsVisible }
                .testTag("live_player_surface")
        ) {
            if (!isPreview && channel != null) {
                AndroidView(
                    factory = { ctx ->
                        PlayerView(ctx).apply {
                            useController = false
                            resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            layoutParams = FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                            player = exoPlayer
                        }
                    },
                    update = { view ->
                        if (view.player !== exoPlayer) {
                            view.player = exoPlayer
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Placeholder atmospheric art when no frame rendered yet or offline
            if (isPreview || !playerState.hasRenderedFirstFrame || playerState.errorMessage != null) {
                val previewPainter = if (isPreview) painterResource(R.drawable.img_hero_backdrop_1798713284287) else null
                AsyncImage(
                    model = R.drawable.img_hero_backdrop_1798713284287,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    alpha = if (playerState.errorMessage != null) 0.35f else 0.72f,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top & bottom cinema scrim for legible glass controls
            AnimatedVisibility(
                visible = controlsVisible || playerState.errorMessage != null || channel == null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.65f),
                                    Color.Black.copy(alpha = 0.18f),
                                    Color.Black.copy(alpha = 0.76f)
                                )
                            )
                        )
                )
            }

            // Buffering glass ring
            if (playerState.isBuffering && playerState.errorMessage == null && channel != null && !isPreview) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.align(Alignment.Center)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.45f))
                    ) {
                        CircularProgressIndicator(
                            color = palette.primary,
                            trackColor = PureFrostWhite.copy(alpha = 0.15f),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Tuning ${channel.name}…",
                        style = MaterialTheme.typography.labelMedium,
                        color = PureFrostWhite.copy(alpha = 0.9f)
                    )
                }
            }

            // Error / Offline glass fallback overlay
            if (playerState.errorMessage != null && channel != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                ) {
                    AsyncImage(
                        model = R.drawable.img_signal_orbit_1798713296993,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(72.dp).clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = stringResource(R.string.player_error_title),
                        style = MaterialTheme.typography.titleSmall,
                        color = PureFrostWhite
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.player_error_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = onRetry,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = palette.background
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("player_retry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_retry))
                        }
                        Button(
                            onClick = onNextChannel,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PureFrostWhite.copy(alpha = 0.16f),
                                contentColor = PureFrostWhite
                            ),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.testTag("player_skip_button")
                        ) {
                            Text("Next")
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Overlay controls
            AnimatedVisibility(
                visible = controlsVisible && playerState.errorMessage == null && channel != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    // Top bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            GlassBadge(
                                text = stringResource(R.string.badge_live),
                                color = LiveCrimson,
                                showPulseDot = true
                            )
                            Spacer(Modifier.width(8.dp))
                            val resLabel = if (playerState.videoHeight > 0) {
                                "${playerState.videoHeight}p"
                            } else {
                                channel?.quality ?: "HD"
                            }
                            GlassBadge(
                                text = resLabel,
                                color = palette.primary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = channel?.name.orEmpty(),
                                style = MaterialTheme.typography.titleSmall,
                                color = PureFrostWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier.testTag("player_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = stringResource(
                                    if (isFavorite) R.string.action_unfavorite else R.string.action_favorite
                                ),
                                tint = if (isFavorite) LiveCrimson else PureFrostWhite,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // Center transport controls (when not actively showing spinner)
                    if (!playerState.isBuffering || isPreview) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            modifier = Modifier.align(Alignment.Center)
                        ) {
                            IconButton(
                                onClick = onPrevChannel,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(PureFrostWhite.copy(alpha = 0.14f))
                                    .testTag("player_prev_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipPrevious,
                                    contentDescription = stringResource(R.string.action_prev_channel),
                                    tint = PureFrostWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }

                            IconButton(
                                onClick = onTogglePlayPause,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(
                                            listOf(
                                                palette.primary.copy(alpha = 0.92f),
                                                palette.secondary.copy(alpha = 0.92f)
                                            )
                                        )
                                    )
                                    .testTag("player_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (playerState.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.action_play_pause),
                                    tint = palette.background,
                                    modifier = Modifier.size(30.dp)
                                )
                            }

                            IconButton(
                                onClick = onNextChannel,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(PureFrostWhite.copy(alpha = 0.14f))
                                    .testTag("player_next_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.SkipNext,
                                    contentDescription = stringResource(R.string.action_next_channel),
                                    tint = PureFrostWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    // Bottom bar
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .align(Alignment.BottomCenter)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = channel?.programTitle ?: "Live Broadcast",
                                style = MaterialTheme.typography.bodySmall,
                                color = PureFrostWhite.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${channel?.category.orEmpty()} • ${stringResource(R.string.label_stream_latency)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MistSecondary
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onToggleMute,
                                modifier = Modifier.testTag("player_mute_button")
                            ) {
                                Icon(
                                    imageVector = if (playerState.isMuted) Icons.Rounded.VolumeOff else Icons.Rounded.VolumeUp,
                                    contentDescription = stringResource(
                                        if (playerState.isMuted) R.string.action_unmute else R.string.action_mute
                                    ),
                                    tint = PureFrostWhite,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            IconButton(
                                onClick = onToggleFullscreen,
                                modifier = Modifier.testTag("player_fullscreen_button")
                            ) {
                                Icon(
                                    imageVector = if (isFullscreen) Icons.Rounded.FullscreenExit else Icons.Rounded.Fullscreen,
                                    contentDescription = stringResource(
                                        if (isFullscreen) R.string.action_exit_fullscreen else R.string.action_fullscreen
                                    ),
                                    tint = PureFrostWhite,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
