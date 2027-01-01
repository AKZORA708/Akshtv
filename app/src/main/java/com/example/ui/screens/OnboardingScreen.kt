package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdded
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.PlayCircleFilled
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.BrandWordmark
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.VoidObsidian
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val icon: ImageVector,
    val badge: String,
    val title: String,
    val description: String
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    val scope = rememberCoroutineScope()
    val pages = listOf(
        OnboardingPage(
            icon = Icons.Rounded.Explore,
            badge = "UNIFIED DISCOVERY",
            title = "Discover entertainment from multiple platforms",
            description = "Browse trending movies, series, and genres across JioHotstar, Netflix, Prime Video, SonyLIV, ZEE5, Apple TV, YouTube, and MX Player in one place."
        ),
        OnboardingPage(
            icon = Icons.Rounded.PlayCircleFilled,
            badge = "LEGAL & FREE",
            title = "Explore free and licensed content",
            description = "Stream verified open-license movies and official free-to-air live news with zero DRM bypasses, piracy, or hidden paywalls."
        ),
        OnboardingPage(
            icon = Icons.Rounded.BookmarkAdded,
            badge = "CLOUD WATCHLIST",
            title = "Save your favourite movies and shows",
            description = "Build a personal Watchlist synced securely to your Google account so your next watch is always ready."
        ),
        OnboardingPage(
            icon = Icons.Rounded.Devices,
            badge = "SEAMLESS SYNC",
            title = "Continue watching across supported devices",
            description = "Resume playback exactly where you left off with synced watch history, speed controls, subtitles, and Picture-in-Picture."
        )
    )
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val isLast = pagerState.currentPage == pages.lastIndex

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidObsidian)
    ) {
        AsyncImage(
            model = R.drawable.img_akshtv_hero_1798775685122,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alpha = 0.42f,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to VoidObsidian.copy(alpha = 0.72f),
                        0.5f to VoidObsidian.copy(alpha = 0.65f),
                        1f to VoidObsidian
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 24.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                BrandWordmark()
                TextButton(
                    onClick = onFinished,
                    modifier = Modifier.testTag("onboarding_skip_button")
                ) {
                    Text(stringResource(R.string.splash_skip), color = MistSecondary)
                }
            }

            Spacer(Modifier.weight(1f))

            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxWidth()
            ) { idx ->
                val page = pages[idx]
                GlassCard(
                    shape = RoundedCornerShape(28.dp),
                    highlighted = true,
                    accentColor = if (idx % 2 == 0) palette.primary else palette.secondary,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 34.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(74.dp)
                                .clip(RoundedCornerShape(22.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            palette.primary.copy(alpha = 0.35f),
                                            palette.secondary.copy(alpha = 0.25f)
                                        )
                                    )
                                )
                                .border(
                                    1.dp,
                                    PureFrostWhite.copy(alpha = 0.28f),
                                    RoundedCornerShape(22.dp)
                                )
                        ) {
                            Icon(
                                imageVector = page.icon,
                                contentDescription = null,
                                tint = PureFrostWhite,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(Modifier.height(18.dp))
                        Text(
                            text = page.badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = page.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureFrostWhite,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = page.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MistSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Page indicator dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(pages.size) { index ->
                    val active = pagerState.currentPage == index
                    val color by animateColorAsState(
                        targetValue = if (active) palette.secondary else PureFrostWhite.copy(alpha = 0.24f),
                        label = "dot_$index"
                    )
                    Box(
                        modifier = Modifier
                            .height(7.dp)
                            .width(if (active) 24.dp else 7.dp)
                            .clip(CircleShape)
                            .background(color)
                            .clickable {
                                scope.launch { pagerState.animateScrollToPage(index) }
                            }
                    )
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    if (isLast) {
                        onFinished()
                    } else {
                        scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = palette.primary,
                    contentColor = PureFrostWhite
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_next_button")
            ) {
                Text(
                    text = stringResource(if (isLast) R.string.action_get_started else R.string.action_next),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(10.dp))
            Text(
                text = "Developed by Akash Kumar",
                style = MaterialTheme.typography.labelSmall,
                color = MistSecondary.copy(alpha = 0.7f)
            )
        }
    }
}
