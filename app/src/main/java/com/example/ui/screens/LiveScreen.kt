package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.media3.exoplayer.ExoPlayer
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Channel
import com.example.data.ChannelCatalogDefaults
import com.example.data.FeedSyncState
import com.example.player.PlayerUiState
import com.example.ui.components.BrandWordmark
import com.example.ui.components.ChannelListCard
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.LivePlayerSurface
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.SignalEmerald

@Composable
fun LiveScreen(
    channels: List<Channel>,
    allCountryCount: Int,
    activeChannel: Channel?,
    selectedCountry: String,
    selectedCategory: String,
    searchQuery: String,
    favoriteIds: Set<String>,
    syncState: FeedSyncState,
    exoPlayer: ExoPlayer,
    playerState: PlayerUiState,
    onSelectChannel: (Channel) -> Unit,
    onSelectCountry: (String) -> Unit,
    onSelectCategory: (String) -> Unit,
    onSearchChange: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onNextChannel: () -> Unit,
    onPrevChannel: () -> Unit,
    onRetryPlayer: () -> Unit,
    onRefreshFeed: () -> Unit,
    onOpenAddCustom: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 8.dp,
            bottom = bottomPadding.calculateBottomPadding() + 98.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Glass Header
        item(key = "header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                BrandWordmark()

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onOpenAddCustom,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PureFrostWhite.copy(alpha = 0.08f))
                            .testTag("header_add_stream_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.action_add_playlist),
                            tint = PureFrostWhite,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = onRefreshFeed,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PureFrostWhite.copy(alpha = 0.08f))
                            .testTag("header_refresh_button")
                    ) {
                        if (syncState is FeedSyncState.Syncing) {
                            CircularProgressIndicator(
                                color = palette.primary,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(18.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.action_refresh),
                                tint = palette.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }

        // Country selector chips (default IN like framextv.app/live?country=IN)
        item(key = "countries") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ChannelCatalogDefaults.countries, key = { it.code }) { country ->
                    val selected = country.code.equals(selectedCountry, ignoreCase = true)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) {
                                    Brush.linearGradient(
                                        listOf(
                                            palette.primary.copy(alpha = 0.30f),
                                            palette.secondary.copy(alpha = 0.24f)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(
                                        listOf(
                                            PureFrostWhite.copy(alpha = 0.08f),
                                            PureFrostWhite.copy(alpha = 0.04f)
                                        )
                                    )
                                }
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) palette.primary.copy(alpha = 0.8f) else PureFrostWhite.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(50)
                            )
                            .clickable { onSelectCountry(country.code) }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("country_chip_${country.code}")
                    ) {
                        Text(text = country.flagEmoji, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = country.name,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureFrostWhite else MistSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Live Glass Player Theater
        item(key = "player") {
            LivePlayerSurface(
                channel = activeChannel,
                exoPlayer = exoPlayer,
                playerState = playerState,
                isFavorite = activeChannel?.let { it.id in favoriteIds } == true,
                isFullscreen = false,
                onTogglePlayPause = onTogglePlayPause,
                onToggleMute = onToggleMute,
                onToggleFavorite = { activeChannel?.let { onToggleFavorite(it.id) } },
                onToggleFullscreen = onToggleFullscreen,
                onNextChannel = onNextChannel,
                onPrevChannel = onPrevChannel,
                onRetry = onRetryPlayer
            )
        }

        // Active Channel Glass EPG Strip
        if (activeChannel != null) {
            item(key = "epg_strip") {
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                GlassBadge(
                                    text = stringResource(R.string.label_now_playing),
                                    color = LiveCrimson,
                                    showPulseDot = true
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = activeChannel.countryCode,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.primary
                                )
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = activeChannel.name,
                                style = MaterialTheme.typography.titleLarge,
                                color = PureFrostWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${activeChannel.programTitle} • ${activeChannel.category}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        val syncBadgeColor = when (syncState) {
                            is FeedSyncState.Synced -> SignalEmerald
                            is FeedSyncState.Syncing -> palette.primary
                            else -> MistSecondary
                        }
                        GlassBadge(
                            text = stringResource(R.string.label_channel_count, allCountryCount),
                            color = syncBadgeColor
                        )
                    }
                }
            }
        }

        // Glass Search Input
        item(key = "search_bar") {
            GlassCard(
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = palette.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier.weight(1f).height(44.dp)
                    ) {
                        if (searchQuery.isEmpty()) {
                            Text(
                                text = stringResource(R.string.search_hint),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MistSecondary
                            )
                        }
                        BasicTextField(
                            value = searchQuery,
                            onValueChange = onSearchChange,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyMedium.copy(color = PureFrostWhite),
                            cursorBrush = SolidColor(palette.primary),
                            modifier = Modifier.fillMaxWidth().testTag("live_search_input")
                        )
                    }
                    if (searchQuery.isNotEmpty()) {
                        IconButton(
                            onClick = { onSearchChange("") },
                            modifier = Modifier.testTag("clear_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_clear_search),
                                tint = MistSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Category pills
        item(key = "categories") {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(ChannelCatalogDefaults.categories, key = { it }) { cat ->
                    val selected = cat.equals(selectedCategory, ignoreCase = true)
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) palette.primary else PureFrostWhite.copy(alpha = 0.08f)
                            )
                            .border(
                                1.dp,
                                if (selected) palette.primary else PureFrostWhite.copy(alpha = 0.14f),
                                RoundedCornerShape(50)
                            )
                            .clickable { onSelectCategory(cat) }
                            .padding(horizontal = 16.dp, vertical = 9.dp)
                            .testTag("category_chip_${cat.lowercase()}")
                    ) {
                        Text(
                            text = cat,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) palette.background else PureFrostWhite,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Section Label
        item(key = "deck_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
            ) {
                Text(
                    text = stringResource(R.string.label_up_next),
                    style = MaterialTheme.typography.labelMedium,
                    color = MistSecondary
                )
                Text(
                    text = "${channels.size} showing",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.primary
                )
            }
        }

        // Empty state or channel list
        if (channels.isEmpty()) {
            item(key = "empty_search") {
                GlassCard(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(28.dp)
                    ) {
                        AsyncImage(
                            model = R.drawable.img_signal_orbit_1798713296993,
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(96.dp).clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.empty_search_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureFrostWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.empty_search_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                    }
                }
            }
        } else {
            items(channels, key = { it.id }) { channel ->
                ChannelListCard(
                    channel = channel,
                    isActive = channel.id == activeChannel?.id,
                    isFavorite = channel.id in favoriteIds,
                    onClick = { onSelectChannel(channel) },
                    onToggleFavorite = { onToggleFavorite(channel.id) },
                    onDeleteCustom = if (channel.isCustom) { { onDeleteCustom(channel.id) } } else null
                )
            }
        }
    }
}
