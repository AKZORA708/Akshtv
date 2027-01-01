package com.example.ui.screens

import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.BookmarkRemove
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Channel
import com.example.domain.model.OttContent
import com.example.domain.model.WatchHistoryEntry
import com.example.domain.model.WatchlistEntry
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.OttSectionHeader
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.SignalEmerald

@Composable
fun MyListScreen(
    watchlist: List<WatchlistEntry>,
    history: List<WatchHistoryEntry>,
    customChannels: List<Channel>,
    onOpenContent: (OttContent) -> Unit,
    onRemoveWatchlist: (WatchlistEntry) -> Unit,
    onResumeHistory: (WatchHistoryEntry) -> Unit,
    onPlayCustom: (Channel) -> Unit,
    onDeleteCustom: (String) -> Unit,
    onOpenAddCustom: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    LazyColumn(
        contentPadding = PaddingValues(
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "mylist_header") {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.mylist_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureFrostWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = stringResource(R.string.mylist_subtitle),
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSecondary
                    )
                }
                Button(
                    onClick = onOpenAddCustom,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.primary,
                        contentColor = PureFrostWhite
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp).testTag("mylist_add_custom_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("URL")
                }
            }
        }

        if (history.isNotEmpty()) {
            item(key = "history_section") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OttSectionHeader(
                        title = stringResource(R.string.section_continue_watching),
                        trailingBadge = "${history.size}"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(history, key = { it.contentId }) { entry ->
                            ContinueWatchingCard(entry = entry, onClick = { onResumeHistory(entry) })
                        }
                    }
                }
            }
        }

        item(key = "watchlist_header") {
            OttSectionHeader(
                title = "Cloud Watchlist",
                trailingBadge = "${watchlist.size}"
            )
        }

        if (watchlist.isEmpty()) {
            item(key = "watchlist_empty") {
                GlassCard(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth().padding(24.dp)
                    ) {
                        Text(
                            text = "Your Watchlist is empty",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureFrostWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Open any movie, series, or live channel and tap Add to Watchlist to sync it here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                    }
                }
            }
        } else {
            items(watchlist, key = { it.contentId }) { entry ->
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onOpenContent(entry.toOttContent()) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(10.dp)
                    ) {
                        AsyncImage(
                            model = entry.posterUrl ?: entry.backdropUrl ?: R.drawable.img_hero_backdrop_1798713284287,
                            contentDescription = entry.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = 56.dp, height = 78.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = entry.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureFrostWhite,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(4.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                if (entry.accessType.equals("FREE", true)) {
                                    GlassBadge(text = "FREE", color = SignalEmerald)
                                }
                                if (entry.releaseYear > 0L) {
                                    Text(
                                        text = "${entry.releaseYear}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MistSecondary
                                    )
                                }
                            }
                        }
                        IconButton(onClick = { onRemoveWatchlist(entry) }) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkRemove,
                                contentDescription = "Remove ${entry.title}",
                                tint = LiveCrimson
                            )
                        }
                    }
                }
            }
        }

        if (customChannels.isNotEmpty()) {
            item(key = "custom_header") {
                OttSectionHeader(
                    title = "My Authorized Streams",
                    trailingBadge = "${customChannels.size}"
                )
            }
            items(customChannels, key = { it.id }) { ch ->
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clickable { onPlayCustom(ch) }
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(14.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = ch.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = PureFrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${ch.category} • ${ch.streamUrl}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(onClick = { onDeleteCustom(ch.id) }) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "Delete ${ch.name}",
                                tint = LiveCrimson
                            )
                        }
                    }
                }
            }
        }
    }
}
