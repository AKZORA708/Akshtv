package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.LiveTv
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LiveTv
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.NavTab
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary

private fun tabIcons(tab: NavTab): Pair<ImageVector, ImageVector> = when (tab) {
    NavTab.LIVE -> Icons.Rounded.LiveTv to Icons.Outlined.LiveTv
    NavTab.EXPLORE -> Icons.Rounded.Explore to Icons.Outlined.Explore
    NavTab.SAVED -> Icons.Rounded.Favorite to Icons.Outlined.FavoriteBorder
    NavTab.STUDIO -> Icons.Rounded.AutoAwesome to Icons.Outlined.AutoAwesome
}

@Composable
fun FloatingGlassBottomBar(
    currentTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        GlassCard(
            shape = RoundedCornerShape(30.dp),
            highlighted = false,
            elevationAlpha = 1.25f,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                NavTab.entries.forEach { tab ->
                    val selected = tab == currentTab
                    val (activeIcon, inactiveIcon) = tabIcons(tab)
                    val tint by animateColorAsState(
                        targetValue = if (selected) palette.primary else MistSecondary,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "nav_tint_${tab.route}"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                if (selected) {
                                    Brush.linearGradient(
                                        listOf(
                                            palette.primary.copy(alpha = 0.22f),
                                            palette.secondary.copy(alpha = 0.16f)
                                        )
                                    )
                                } else {
                                    Brush.linearGradient(listOf(Color.Transparent, Color.Transparent))
                                }
                            )
                            .clickable(
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(vertical = 8.dp)
                            .testTag("nav_tab_${tab.route}")
                    ) {
                        Icon(
                            imageVector = if (selected) activeIcon else inactiveIcon,
                            contentDescription = tab.label,
                            tint = tint,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = tint,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun GlassNavigationRail(
    currentTab: NavTab,
    onSelectTab: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    GlassCard(
        shape = RoundedCornerShape(28.dp),
        modifier = modifier
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(12.dp)
            .width(84.dp)
            .fillMaxHeight()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(vertical = 18.dp, horizontal = 8.dp)
        ) {
            NavTab.entries.forEach { tab ->
                val selected = tab == currentTab
                val (activeIcon, inactiveIcon) = tabIcons(tab)
                val tint = if (selected) palette.primary else MistSecondary
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(
                            if (selected) palette.primary.copy(alpha = 0.18f) else Color.Transparent
                        )
                        .clickable(role = Role.Tab, onClick = { onSelectTab(tab) })
                        .padding(vertical = 10.dp)
                        .testTag("rail_tab_${tab.route}")
                ) {
                    Icon(
                        imageVector = if (selected) activeIcon else inactiveIcon,
                        contentDescription = tab.label,
                        tint = tint,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = tint
                    )
                }
            }
        }
    }
}
