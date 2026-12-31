package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Channel
import com.example.ui.components.ChannelListCard
import com.example.ui.components.FeaturedChannelCard
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite

@Composable
fun FavoritesScreen(
    favoriteChannels: List<Channel>,
    recentChannels: List<Channel>,
    customChannels: List<Channel>,
    activeChannelId: String?,
    favoriteIds: Set<String>,
    onSelectChannel: (Channel) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onOpenAddCustom: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 98.dp
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "saved_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text(
                        text = "Saved Deck",
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureFrostWhite
                    )
                    Text(
                        text = "${favoriteChannels.size} pinned • ${customChannels.size} custom URLs",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSecondary
                    )
                }
                Button(
                    onClick = onOpenAddCustom,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = palette.background
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.testTag("saved_add_stream_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("Add URL", fontWeight = FontWeight.Bold)
                }
            }
        }

        if (recentChannels.isNotEmpty()) {
            item(key = "recent_strip") {
                Column(modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        text = stringResource(R.string.label_recently_watched),
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.primary,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(recentChannels, key = { "recent_${it.id}" }) { ch ->
                            FeaturedChannelCard(
                                channel = ch,
                                isActive = ch.id == activeChannelId,
                                onClick = { onSelectChannel(ch) }
                            )
                        }
                    }
                }
            }
        }

        item(key = "pinned_label") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) {
                Text(
                    text = "FAVORITE CHANNELS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MistSecondary
                )
                GlassBadge(text = "${favoriteChannels.size}", color = palette.primary)
            }
        }

        if (favoriteChannels.isEmpty()) {
            item(key = "empty_favorites") {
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
                            modifier = Modifier.size(100.dp).clip(RoundedCornerShape(16.dp))
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = stringResource(R.string.empty_favorites_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = PureFrostWhite
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = stringResource(R.string.empty_favorites_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                    }
                }
            }
        } else {
            items(favoriteChannels, key = { "fav_${it.id}" }) { ch ->
                ChannelListCard(
                    channel = ch,
                    isActive = ch.id == activeChannelId,
                    isFavorite = ch.id in favoriteIds,
                    onClick = { onSelectChannel(ch) },
                    onToggleFavorite = { onToggleFavorite(ch.id) },
                    onDeleteCustom = if (ch.isCustom) { { onDeleteCustom(ch.id) } } else null
                )
            }
        }

        if (customChannels.isNotEmpty()) {
            item(key = "custom_label") {
                Text(
                    text = "CUSTOM M3U8 STREAMS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MistSecondary,
                    modifier = Modifier.padding(top = 10.dp)
                )
            }
            items(customChannels, key = { "custom_${it.id}" }) { ch ->
                ChannelListCard(
                    channel = ch,
                    isActive = ch.id == activeChannelId,
                    isFavorite = ch.id in favoriteIds,
                    onClick = { onSelectChannel(ch) },
                    onToggleFavorite = { onToggleFavorite(ch.id) },
                    onDeleteCustom = { onDeleteCustom(ch.id) }
                )
            }
        }
    }
}
