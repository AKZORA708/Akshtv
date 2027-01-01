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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.core.network.TmdbHomeSections
import com.example.domain.model.HeroBanner
import com.example.domain.model.OttContent
import com.example.domain.model.TmdbStatus
import com.example.domain.model.WatchHistoryEntry
import com.example.ui.components.BrandWordmark
import com.example.ui.components.ContinueWatchingCard
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.OttPosterCarousel
import com.example.ui.components.OttSectionHeader
import com.example.ui.components.ShimmerPosterRow
import com.example.ui.theme.GoldRating
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.VoidObsidian
import java.util.Locale

@Composable
fun HomeScreen(
    heroBanner: HeroBanner?,
    featuredContent: OttContent?,
    catalogContent: List<OttContent>,
    freeContent: List<OttContent>,
    continueWatching: List<WatchHistoryEntry>,
    tmdbSections: TmdbHomeSections,
    userAvatarUrl: String?,
    onRefresh: () -> Unit,
    onSearchClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onProfileClick: () -> Unit,
    onContentClick: (OttContent) -> Unit,
    onWatchNow: (OttContent) -> Unit,
    onResumeHistory: (WatchHistoryEntry) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current

    LazyColumn(
        contentPadding = PaddingValues(bottom = bottomPadding.calculateBottomPadding() + 104.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // Top Header + Cinematic Hero Banner
        item(key = "hero_section") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(430.dp)
            ) {
                val heroImage: Any = heroBanner?.imageUrl?.takeIf { it.isNotBlank() }
                    ?: featuredContent?.backdropUrl?.takeIf { it.isNotBlank() }
                    ?: R.drawable.img_akshtv_hero_1798775685122

                AsyncImage(
                    model = heroImage,
                    contentDescription = heroBanner?.title ?: featuredContent?.title ?: "AKSHTV Featured",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Dark cinema vignette top + bottom
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                0f to VoidObsidian.copy(alpha = 0.78f),
                                0.30f to VoidObsidian.copy(alpha = 0.14f),
                                0.65f to VoidObsidian.copy(alpha = 0.62f),
                                1f to VoidObsidian
                            )
                        )
                )

                // Top floating bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .align(Alignment.TopCenter)
                ) {
                    BrandWordmark()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onSearchClick,
                            modifier = Modifier.testTag("home_search_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = stringResource(R.string.nav_explore),
                                tint = PureFrostWhite
                            )
                        }
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Notifications,
                                contentDescription = "Notifications",
                                tint = PureFrostWhite
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clickable(onClick = onProfileClick)
                                .testTag("home_profile_button")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.primary.copy(alpha = 0.25f))
                                    .border(1.dp, palette.secondary.copy(alpha = 0.7f), CircleShape)
                            ) {
                                if (!userAvatarUrl.isNullOrBlank()) {
                                    AsyncImage(
                                        model = userAvatarUrl,
                                        contentDescription = "Profile",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = "Profile",
                                        tint = PureFrostWhite,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Bottom hero details
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    val badgeLabel = when {
                        featuredContent?.rightsVerifiedFree == true -> "FEATURED • FREE"
                        heroBanner != null -> "FEATURED"
                        else -> "AKSHTV UNIVERSE"
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GlassBadge(
                            text = badgeLabel,
                            color = if (featuredContent?.rightsVerifiedFree == true) SignalEmerald else palette.secondary
                        )
                        if (featuredContent != null && featuredContent.releaseYear > 0) {
                            Text(
                                text = "${featuredContent.releaseYear}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MistSecondary
                            )
                        }
                        if (featuredContent != null && featuredContent.rating > 0.0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = GoldRating,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = String.format(Locale.US, "%.1f", featuredContent.rating),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureFrostWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = heroBanner?.title ?: featuredContent?.title ?: stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureFrostWhite,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = heroBanner?.subtitle?.takeIf { it.isNotBlank() }
                            ?: featuredContent?.description
                            ?: stringResource(R.string.brand_tagline),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { featuredContent?.let(onWatchNow) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = PureFrostWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("hero_watch_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_watch_now), fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = { featuredContent?.let(onContentClick) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp).testTag("hero_info_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = null,
                                tint = PureFrostWhite,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(stringResource(R.string.action_more_info), color = PureFrostWhite)
                        }
                    }
                }
            }
        }

        // Continue Watching (Firestore Synced)
        if (continueWatching.isNotEmpty()) {
            item(key = "continue_watching") {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OttSectionHeader(
                        title = stringResource(R.string.section_continue_watching),
                        trailingBadge = "SYNCED"
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(continueWatching, key = { it.contentId }) { entry ->
                            ContinueWatchingCard(entry = entry, onClick = { onResumeHistory(entry) })
                        }
                    }
                }
            }
        }

        // Free To Watch (Verified Rights Only)
        if (freeContent.isNotEmpty()) {
            item(key = "free_to_watch") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_free_to_watch),
                    badge = "FREE",
                    items = freeContent,
                    onItemClick = onContentClick
                )
            }
        }

        // Admin-managed Firestore Catalog
        if (catalogContent.isNotEmpty()) {
            item(key = "admin_catalog") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_catalog),
                    badge = "CURATED",
                    items = catalogContent,
                    onItemClick = onContentClick
                )
            }
        }

        // TMDB Live Sections OR Clean Configuration Card
        when (val status = tmdbSections.status) {
            is TmdbStatus.KeyMissing -> {
                item(key = "tmdb_missing") {
                    GlassCard(
                        shape = RoundedCornerShape(22.dp),
                        highlighted = true,
                        accentColor = palette.secondary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("tmdb_missing_card")
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(palette.secondary.copy(alpha = 0.2f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Key,
                                        contentDescription = null,
                                        tint = palette.secondary
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Text(
                                    text = stringResource(R.string.tmdb_missing_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureFrostWhite,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.tmdb_missing_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSecondary
                            )
                        }
                    }
                }
            }

            is TmdbStatus.Loading -> {
                item(key = "tmdb_loading") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OttSectionHeader(title = stringResource(R.string.section_trending))
                        ShimmerPosterRow()
                    }
                }
            }

            is TmdbStatus.Error -> {
                item(key = "tmdb_error") {
                    GlassCard(
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth().padding(14.dp)
                        ) {
                            Text(
                                text = status.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSecondary,
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(onClick = onRefresh) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = stringResource(R.string.action_retry),
                                    tint = palette.secondary
                                )
                            }
                        }
                    }
                }
            }

            is TmdbStatus.Connected -> Unit
        }

        // Render live TMDB carousels whenever present (live or cached)
        if (tmdbSections.trending.isNotEmpty()) {
            item(key = "trending") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_trending),
                    items = tmdbSections.trending,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.popularMovies.isNotEmpty()) {
            item(key = "popular_movies") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_popular_movies),
                    items = tmdbSections.popularMovies,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.popularTv.isNotEmpty()) {
            item(key = "popular_tv") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_popular_tv),
                    items = tmdbSections.popularTv,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.popularInIndia.isNotEmpty()) {
            item(key = "popular_india") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_popular_india),
                    badge = "IN",
                    items = tmdbSections.popularInIndia,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.topRated.isNotEmpty()) {
            item(key = "top_rated") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_top_rated),
                    items = tmdbSections.topRated,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.actionMovies.isNotEmpty()) {
            item(key = "action") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_action),
                    items = tmdbSections.actionMovies,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.sciFiMovies.isNotEmpty()) {
            item(key = "scifi") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_scifi),
                    items = tmdbSections.sciFiMovies,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.comedyMovies.isNotEmpty()) {
            item(key = "comedy") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_comedy),
                    items = tmdbSections.comedyMovies,
                    onItemClick = onContentClick
                )
            }
        }
        if (tmdbSections.documentaries.isNotEmpty()) {
            item(key = "docs") {
                OttPosterCarousel(
                    title = stringResource(R.string.section_docs),
                    items = tmdbSections.documentaries,
                    onItemClick = onContentClick
                )
            }
        }
    }
}
