package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.PlayArrow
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.R
import com.example.data.Channel
import com.example.ui.theme.ChannelAccentColors
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.OutfitFontFamily
import com.example.ui.theme.PureFrostWhite

@Composable
fun ChannelLogoTile(
    channel: Channel,
    size: Dp = 50.dp,
    modifier: Modifier = Modifier
) {
    val accent = ChannelAccentColors[channel.accentIndex.mod(ChannelAccentColors.size)]
    val initials = channel.name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifBlank { "TV" }

    val fallbackBox: @Composable () -> Unit = {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size)
                .background(
                    Brush.linearGradient(
                        listOf(
                            accent.copy(alpha = 0.34f),
                            accent.copy(alpha = 0.12f)
                        )
                    )
                )
        ) {
            Text(
                text = initials,
                fontFamily = OutfitFontFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = PureFrostWhite
            )
        }
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.08f))
            .border(1.dp, accent.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
    ) {
        if (!channel.logoUrl.isNullOrBlank()) {
            SubcomposeAsyncImage(
                model = channel.logoUrl,
                contentDescription = "${channel.name} logo",
                contentScale = ContentScale.Fit,
                loading = { fallbackBox() },
                error = { fallbackBox() },
                modifier = Modifier
                    .size(size)
                    .padding(6.dp)
            )
        } else {
            fallbackBox()
        }
    }
}

@Composable
fun ChannelListCard(
    channel: Channel,
    isActive: Boolean,
    isFavorite: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDeleteCustom: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val accent = ChannelAccentColors[channel.accentIndex.mod(ChannelAccentColors.size)]

    GlassCard(
        shape = RoundedCornerShape(20.dp),
        highlighted = isActive,
        accentColor = if (isActive) palette.primary else accent,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("channel_card_${channel.id}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 10.dp, bottom = 10.dp, end = 4.dp)
        ) {
            ChannelLogoTile(channel = channel, size = 50.dp)
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = channel.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = PureFrostWhite,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(6.dp))
                    GlassBadge(
                        text = channel.quality,
                        color = if (isActive) palette.primary else accent
                    )
                }
                Spacer(Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isActive) {
                        PulsingLiveDot(color = LiveCrimson, size = 6.dp)
                        Spacer(Modifier.width(5.dp))
                    }
                    val meta = buildString {
                        append(channel.category)
                        if (channel.language.isNotBlank()) {
                            append(" • ")
                            append(channel.language)
                        }
                        if (channel.isCustom) {
                            append(" • Custom")
                        }
                    }
                    Text(
                        text = meta,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isActive) palette.primary else MistSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (isActive) {
                Icon(
                    imageVector = Icons.Rounded.GraphicEq,
                    contentDescription = "Now playing",
                    tint = palette.primary,
                    modifier = Modifier.size(20.dp).padding(end = 2.dp)
                )
            }

            if (onDeleteCustom != null && channel.isCustom) {
                IconButton(
                    onClick = onDeleteCustom,
                    modifier = Modifier.testTag("delete_custom_${channel.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = "Delete custom channel",
                        tint = MistSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            IconButton(
                onClick = onToggleFavorite,
                modifier = Modifier.testTag("fav_button_${channel.id}")
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(
                        if (isFavorite) R.string.action_unfavorite else R.string.action_favorite
                    ),
                    tint = if (isFavorite) LiveCrimson else MistSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun FeaturedChannelCard(
    channel: Channel,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val accent = ChannelAccentColors[channel.accentIndex.mod(ChannelAccentColors.size)]

    GlassCard(
        shape = RoundedCornerShape(22.dp),
        highlighted = isActive,
        accentColor = if (isActive) palette.primary else accent,
        modifier = modifier
            .width(186.dp)
            .clickable(onClick = onClick)
            .testTag("featured_card_${channel.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                ChannelLogoTile(channel = channel, size = 44.dp)
                GlassBadge(
                    text = if (isActive) "ON AIR" else channel.countryCode,
                    color = if (isActive) LiveCrimson else accent,
                    showPulseDot = isActive
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = channel.name,
                style = MaterialTheme.typography.titleMedium,
                color = PureFrostWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = channel.programTitle,
                style = MaterialTheme.typography.bodySmall,
                color = MistSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = channel.category.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(50))
                        .background(palette.primary.copy(alpha = if (isActive) 0.9f else 0.18f))
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = if (isActive) palette.background else palette.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}
