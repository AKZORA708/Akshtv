package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.domain.model.MediaKind
import com.example.domain.model.OttContent
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.OttPosterCarousel
import com.example.ui.components.OttSectionHeader
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.SignalEmerald

private val ExploreFilters = listOf("All", "Free Only", "Movies", "Series", "Live")
private val ExploreGenres = listOf("Action", "Sci-Fi", "Comedy", "Drama", "Documentary", "Animation", "News", "Fantasy")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExploreSearchScreen(
    query: String,
    isSearching: Boolean,
    searchResults: List<OttContent>,
    searchHistory: List<String>,
    freeOpenMovies: List<OttContent>,
    freeLiveNews: List<OttContent>,
    onQueryChange: (String) -> Unit,
    onSubmitSearch: (String) -> Unit,
    onDeleteHistoryItem: (String) -> Unit,
    onClearHistory: () -> Unit,
    onItemClick: (OttContent) -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    var selectedFilter by rememberSaveable { mutableStateOf("All") }

    val filteredResults = searchResults.filter { item ->
        when (selectedFilter) {
            "Free Only" -> item.rightsVerifiedFree
            "Movies" -> item.mediaType == MediaKind.MOVIE
            "Series" -> item.mediaType == MediaKind.SERIES
            "Live" -> item.mediaType == MediaKind.LIVE
            else -> true
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "header") {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = stringResource(R.string.nav_explore),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureFrostWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Search movies, series, free open cinema & live news",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSecondary
                )
                Spacer(Modifier.height(14.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text(stringResource(R.string.search_hint), color = MistSecondary) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.secondary
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = MistSecondary
                                )
                            }
                        } else if (isSearching) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                color = palette.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.secondary,
                        unfocusedBorderColor = PureFrostWhite.copy(alpha = 0.16f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.52f),
                        focusedTextColor = PureFrostWhite,
                        unfocusedTextColor = PureFrostWhite,
                        cursorColor = palette.secondary
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("explore_search_input")
                )
            }
        }

        // Filter Chips
        item(key = "filter_chips") {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ExploreFilters) { filter ->
                    val selected = filter == selectedFilter
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (selected) palette.primary.copy(alpha = 0.30f)
                                else PureFrostWhite.copy(alpha = 0.06f)
                            )
                            .border(
                                1.dp,
                                if (selected) palette.secondary else PureFrostWhite.copy(alpha = 0.14f),
                                RoundedCornerShape(50)
                            )
                            .clickable { selectedFilter = filter }
                            .padding(horizontal = 16.dp)
                            .testTag("explore_filter_${filter.lowercase().replace(" ", "_")}")
                    ) {
                        Text(
                            text = filter,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) PureFrostWhite else MistSecondary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }

        if (query.isNotBlank()) {
            item(key = "results_header") {
                OttSectionHeader(
                    title = "Results for \"$query\"",
                    trailingBadge = "${filteredResults.size}"
                )
            }
            if (isSearching && filteredResults.isEmpty()) {
                item(key = "searching_spinner") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxWidth().padding(32.dp)
                    ) {
                        CircularProgressIndicator(color = palette.secondary)
                    }
                }
            } else if (filteredResults.isEmpty()) {
                item(key = "no_results") {
                    GlassCard(
                        shape = RoundedCornerShape(22.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth().padding(24.dp)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_signal_orbit_1798713296993,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "No matching titles found",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureFrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Try another keyword or clear your active filter.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSecondary
                            )
                        }
                    }
                }
            } else {
                items(filteredResults, key = { it.id }) { item ->
                    SearchResultRow(
                        item = item,
                        onClick = {
                            onSubmitSearch(query)
                            onItemClick(item)
                        },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }
        } else {
            // Room Search History Chips
            if (searchHistory.isNotEmpty()) {
                item(key = "search_history") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Recent Searches",
                                style = MaterialTheme.typography.titleMedium,
                                color = PureFrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = onClearHistory) {
                                Text("Clear", color = palette.secondary)
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            searchHistory.forEach { past ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(PureFrostWhite.copy(alpha = 0.08f))
                                        .border(0.8.dp, PureFrostWhite.copy(alpha = 0.14f), RoundedCornerShape(50))
                                        .clickable { onQueryChange(past) }
                                        .padding(start = 12.dp, end = 4.dp)
                                        .height(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.History,
                                        contentDescription = null,
                                        tint = MistSecondary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = past,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = PureFrostWhite
                                    )
                                    IconButton(onClick = { onDeleteHistoryItem(past) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Remove $past",
                                            tint = MistSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Genres Quick Grid
            item(key = "genres") {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "Browse by Genre",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureFrostWhite,
                        fontWeight = FontWeight.Bold
                    )
                    ExploreGenres.chunked(2).forEach { pair ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            pair.forEach { genre ->
                                GlassCard(
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .clickable { onQueryChange(genre) }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.CenterStart,
                                        modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp)
                                    ) {
                                        Text(
                                            text = genre,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureFrostWhite,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Free Entertainment Zone
            item(key = "free_open_movies") {
                OttPosterCarousel(
                    title = "Free Open Movies (CC Licensed)",
                    badge = "FREE",
                    items = freeOpenMovies,
                    onItemClick = onItemClick
                )
            }
            item(key = "free_live_news") {
                OttPosterCarousel(
                    title = "Free Live Public News",
                    badge = "LIVE",
                    items = freeLiveNews,
                    onItemClick = onItemClick
                )
            }
        }
    }
}

@Composable
private fun SearchResultRow(
    item: OttContent,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    GlassCard(
        shape = RoundedCornerShape(18.dp),
        modifier = modifier.fillMaxWidth().clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(10.dp)
        ) {
            AsyncImage(
                model = item.posterUrl ?: item.backdropUrl ?: R.drawable.img_hero_backdrop_1798713284287,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 62.dp, height = 84.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = PureFrostWhite,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (item.rightsVerifiedFree) {
                        GlassBadge(text = "FREE", color = SignalEmerald)
                    }
                    if (item.releaseYear > 0) {
                        Text(
                            text = "${item.releaseYear}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MistSecondary
                        )
                    }
                }
            }
        }
    }
}
