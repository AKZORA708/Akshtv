package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Theaters
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.R
import com.example.data.repository.OttDirectoryDefaults
import com.example.domain.model.AccessType
import com.example.domain.model.OttContent
import com.example.domain.model.ProviderOffer
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.OttPosterCarousel
import com.example.ui.theme.GoldRating
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.VoidObsidian
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MovieDetailsScreen(
    content: OttContent,
    isSavedInWatchlist: Boolean,
    providers: List<ProviderOffer>,
    similar: List<OttContent>,
    onBack: () -> Unit,
    onWatchNow: (OttContent) -> Unit,
    onToggleWatchlist: (OttContent) -> Unit,
    onSimilarClick: (OttContent) -> Unit,
    onSubmitReport: (reason: String) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val palette = LocalGlassPalette.current
    var showReportDialog by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 48.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            item(key = "hero_backdrop") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                ) {
                    AsyncImage(
                        model = content.backdropUrl ?: content.posterUrl ?: R.drawable.img_akshtv_hero_1798775685122,
                        contentDescription = content.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0f to VoidObsidian.copy(alpha = 0.65f),
                                    0.45f to Color.Transparent,
                                    1f to VoidObsidian
                                )
                            )
                    )
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .windowInsetsPadding(WindowInsets.statusBars)
                            .padding(12.dp)
                            .clip(CircleShape)
                            .background(VoidObsidian.copy(alpha = 0.6f))
                            .align(Alignment.TopStart)
                            .testTag("details_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = PureFrostWhite
                        )
                    }
                }
            }

            item(key = "meta_header") {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (content.rightsVerifiedFree && content.accessType == AccessType.FREE) {
                            GlassBadge(text = "FREE", color = SignalEmerald)
                        } else {
                            GlassBadge(text = content.mediaType.value, color = palette.secondary)
                        }
                        if (content.releaseYear > 0) {
                            Text(
                                text = "${content.releaseYear}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MistSecondary
                            )
                        }
                        if (content.runtimeMinutes > 0) {
                            Text(
                                text = "• ${content.runtimeMinutes}m",
                                style = MaterialTheme.typography.labelMedium,
                                color = MistSecondary
                            )
                        }
                        if (content.rating > 0.0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = GoldRating,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "${String.format(Locale.US, "%.1f", content.rating)} ${content.ratingSource}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureFrostWhite
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = content.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = PureFrostWhite,
                        fontWeight = FontWeight.ExtraBold
                    )

                    if (content.genres.isNotEmpty()) {
                        Spacer(Modifier.height(8.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            content.genres.forEach { g ->
                                GlassBadge(text = g.uppercase(), color = palette.primary)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    // Primary actions
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                if (!content.streamUrl.isNullOrBlank()) {
                                    onWatchNow(content)
                                } else if (!content.officialWatchUrl.isNullOrBlank()) {
                                    OttDirectoryDefaults.openSafeHttpsUrl(context, content.officialWatchUrl)
                                } else {
                                    onWatchNow(content)
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.primary,
                                contentColor = PureFrostWhite
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("details_watch_button")
                        ) {
                            Icon(
                                imageVector = if (!content.streamUrl.isNullOrBlank()) Icons.Rounded.PlayArrow
                                else Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (!content.streamUrl.isNullOrBlank()) stringResource(R.string.action_watch_now)
                                else "Official Source",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { onToggleWatchlist(content) },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp).testTag("details_watchlist_button")
                        ) {
                            Icon(
                                imageVector = if (isSavedInWatchlist) Icons.Rounded.BookmarkAdded
                                else Icons.Rounded.BookmarkAdd,
                                contentDescription = null,
                                tint = if (isSavedInWatchlist) SignalEmerald else PureFrostWhite
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = stringResource(
                                    if (isSavedInWatchlist) R.string.action_watchlist_added
                                    else R.string.action_watchlist_add
                                ),
                                color = PureFrostWhite,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (!content.trailerUrl.isNullOrBlank()) {
                            GlassActionChip(
                                icon = Icons.Rounded.Theaters,
                                label = stringResource(R.string.action_trailer),
                                onClick = { OttDirectoryDefaults.openSafeHttpsUrl(context, content.trailerUrl) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        GlassActionChip(
                            icon = Icons.Rounded.Share,
                            label = stringResource(R.string.action_share),
                            onClick = {
                                OttDirectoryDefaults.shareContent(
                                    context,
                                    content.title,
                                    content.officialWatchUrl ?: content.trailerUrl
                                )
                            },
                            modifier = Modifier.weight(1f)
                        )
                        GlassActionChip(
                            icon = Icons.Rounded.Flag,
                            label = "Report",
                            onClick = { showReportDialog = true },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = content.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MistSecondary
                    )

                    if (content.director.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Director: ${content.director}",
                            style = MaterialTheme.typography.labelLarge,
                            color = PureFrostWhite
                        )
                    }
                    if (content.cast.isNotEmpty()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Cast: ${content.cast.joinToString(", ")}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                    }
                }
            }

            if (providers.isNotEmpty()) {
                item(key = "providers") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    ) {
                        Text(
                            text = "Where to Watch (Official)",
                            style = MaterialTheme.typography.titleMedium,
                            color = PureFrostWhite,
                            fontWeight = FontWeight.Bold
                        )
                        providers.forEach { offer ->
                            GlassCard(
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { OttDirectoryDefaults.openSafeHttpsUrl(context, offer.officialLink) }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                                ) {
                                    Text(
                                        text = offer.providerName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureFrostWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    GlassBadge(
                                        text = offer.accessType.value,
                                        color = if (offer.accessType == AccessType.FREE) SignalEmerald else palette.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (similar.isNotEmpty()) {
                item(key = "similar") {
                    OttPosterCarousel(
                        title = "Similar Titles",
                        items = similar,
                        onItemClick = onSimilarClick
                    )
                }
            }
        }

        if (showReportDialog) {
            ReportIssueDialog(
                title = content.title,
                onDismiss = { showReportDialog = false },
                onSubmit = { reason ->
                    showReportDialog = false
                    onSubmitReport(reason)
                }
            )
        }
    }
}

@Composable
private fun GlassActionChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .height(48.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(PureFrostWhite.copy(alpha = 0.08f))
            .border(0.8.dp, PureFrostWhite.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp)
    ) {
        Icon(icon, contentDescription = null, tint = PureFrostWhite, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PureFrostWhite,
            maxLines = 1
        )
    }
}

@Composable
private fun ReportIssueDialog(
    title: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val palette = LocalGlassPalette.current
    var reason by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(
            shape = RoundedCornerShape(24.dp),
            highlighted = true,
            elevationAlpha = 1.4f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = stringResource(R.string.action_report),
                    style = MaterialTheme.typography.titleLarge,
                    color = PureFrostWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Describe the playback, metadata, or broken link issue for \"$title\".",
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSecondary
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it; error = null },
                    label = { Text("Issue details") },
                    minLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = palette.secondary,
                        unfocusedBorderColor = PureFrostWhite.copy(alpha = 0.2f),
                        focusedTextColor = PureFrostWhite,
                        unfocusedTextColor = PureFrostWhite
                    ),
                    modifier = Modifier.fillMaxWidth().testTag("report_reason_input")
                )
                if (error != null) {
                    Spacer(Modifier.height(6.dp))
                    Text(error.orEmpty(), color = LiveCrimson, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(Modifier.height(14.dp))
                Row(
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.action_cancel), color = MistSecondary)
                    }
                    Button(
                        onClick = {
                            if (reason.trim().length < 3) {
                                error = "Please enter at least 3 characters."
                            } else {
                                onSubmit(reason.trim())
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = palette.primary),
                        modifier = Modifier.testTag("report_submit_button")
                    ) {
                        Text("Submit", color = PureFrostWhite)
                    }
                }
            }
        }
    }
}
