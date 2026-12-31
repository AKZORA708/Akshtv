package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.SportsCricket
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.Channel
import com.example.data.ChannelCatalogDefaults
import com.example.data.CuratedChannels
import com.example.ui.components.FeaturedChannelCard
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.ChannelAccentColors
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite

private data class CategoryTile(
    val name: String,
    val subtitle: String,
    val icon: ImageVector,
    val accentIndex: Int
)

private val exploreCategories = listOf(
    CategoryTile("News", "24/7 Headlines", Icons.Rounded.Newspaper, 0),
    CategoryTile("Entertainment", "Shows & Drama", Icons.Rounded.Tv, 1),
    CategoryTile("Movies", "Cinema Feeds", Icons.Rounded.Movie, 3),
    CategoryTile("Music", "Live Hits", Icons.Rounded.MusicNote, 2),
    CategoryTile("Sports", "Action & Events", Icons.Rounded.SportsCricket, 4),
    CategoryTile("Business", "Markets Live", Icons.Rounded.TrendingUp, 5),
    CategoryTile("Culture", "Docs & World", Icons.Rounded.Public, 0)
)

@Composable
fun ExploreScreen(
    activeChannelId: String?,
    selectedCountry: String,
    onWatchChannel: (Channel) -> Unit,
    onJumpCountry: (String) -> Unit,
    onJumpCategory: (String) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val isPreview = LocalInspectionMode.current
    val indiaFeatured = CuratedChannels.starterChannels.filter { it.countryCode == "IN" }
    val globalFeatured = CuratedChannels.starterChannels.filter { it.countryCode != "IN" }

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomPadding.calculateBottomPadding() + 98.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Hero Showcase Banner
        item(key = "hero_banner") {
            GlassCard(
                shape = RoundedCornerShape(28.dp),
                highlighted = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    val previewPainter = if (isPreview) painterResource(R.drawable.img_hero_backdrop_1798713284287) else null
                    AsyncImage(
                        model = R.drawable.img_hero_backdrop_1798713284287,
                        contentDescription = "AkshxTV Live Showcase",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.78f)
                                    )
                                )
                            )
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxSize().padding(20.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GlassBadge(
                                text = "INDIA LIVE",
                                color = LiveCrimson,
                                showPulseDot = true
                            )
                            GlassBadge(
                                text = "GLASS EDITION",
                                color = palette.primary
                            )
                        }

                        Column {
                            Text(
                                text = "AkshxTV Broadcast",
                                style = MaterialTheme.typography.headlineLarge,
                                color = PureFrostWhite
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Free-to-air live news, cinema, music & world feeds wrapped in animated liquid glass.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = PureFrostWhite.copy(alpha = 0.82f)
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { indiaFeatured.firstOrNull()?.let(onWatchChannel) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = palette.primary,
                                    contentColor = palette.background
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.testTag("explore_watch_hero_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(R.string.action_watch_now), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Featured in India Carousel
        item(key = "india_spotlight") {
            Column {
                Text(
                    text = stringResource(R.string.label_trending_in),
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.primary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(indiaFeatured, key = { it.id }) { ch ->
                        FeaturedChannelCard(
                            channel = ch,
                            isActive = ch.id == activeChannelId,
                            onClick = { onWatchChannel(ch) }
                        )
                    }
                }
            }
        }

        // Region Hub Grid
        item(key = "region_hub") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "BROWSE BY REGION",
                    style = MaterialTheme.typography.labelMedium,
                    color = MistSecondary
                )
                val rows = ChannelCatalogDefaults.countries.chunked(3)
                rows.forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEach { country ->
                            val isSelected = country.code.equals(selectedCountry, true)
                            GlassCard(
                                shape = RoundedCornerShape(18.dp),
                                highlighted = isSelected,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onJumpCountry(country.code) }
                                    .testTag("explore_country_${country.code}")
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp, horizontal = 8.dp)
                                ) {
                                    Text(
                                        text = country.flagEmoji,
                                        style = MaterialTheme.typography.headlineMedium
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = country.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) palette.primary else PureFrostWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Category Mood Tiles
        item(key = "category_moods") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "EXPLORE CHANNELS BY GENRE",
                    style = MaterialTheme.typography.labelMedium,
                    color = MistSecondary
                )
                exploreCategories.chunked(2).forEach { pair ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        pair.forEach { tile ->
                            val accent = ChannelAccentColors[tile.accentIndex.mod(ChannelAccentColors.size)]
                            GlassCard(
                                shape = RoundedCornerShape(20.dp),
                                accentColor = accent,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable { onJumpCategory(tile.name) }
                                    .testTag("explore_cat_${tile.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(14.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(accent.copy(alpha = 0.2f))
                                    ) {
                                        Icon(
                                            imageVector = tile.icon,
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = tile.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureFrostWhite
                                        )
                                        Text(
                                            text = tile.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MistSecondary
                                        )
                                    }
                                }
                            }
                        }
                        if (pair.size == 1) {
                            Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Global Spotlight
        item(key = "global_spotlight") {
            Column {
                Text(
                    text = "GLOBAL LIVE DESKS",
                    style = MaterialTheme.typography.labelMedium,
                    color = MistSecondary,
                    modifier = Modifier.padding(bottom = 10.dp)
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(globalFeatured, key = { it.id }) { ch ->
                        FeaturedChannelCard(
                            channel = ch,
                            isActive = ch.id == activeChannelId,
                            onClick = { onWatchChannel(ch) }
                        )
                    }
                }
            }
        }
    }
}
