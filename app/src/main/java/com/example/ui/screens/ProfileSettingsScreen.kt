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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayCircleOutline
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.BuildConfig
import com.example.R
import com.example.domain.model.UserProfile
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite

@Composable
fun ProfileSettingsScreen(
    displayName: String,
    email: String,
    avatarUrl: String?,
    profile: UserProfile?,
    preferredLanguage: String,
    isAdmin: Boolean,
    watchlistCount: Int,
    historyCount: Int,
    onSelectLanguage: (String) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onOpenFxStudio: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onReplaySplash: () -> Unit,
    onSignOut: () -> Unit,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val palette = LocalGlassPalette.current
    var infoDialog by remember { mutableStateOf<Pair<String, String>?>(null) }
    val notificationsEnabled = profile?.notificationsEnabled ?: true

    LazyColumn(
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 14.dp,
            bottom = bottomPadding.calculateBottomPadding() + 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item(key = "header") {
            Column {
                Text(
                    text = stringResource(R.string.profile_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureFrostWhite,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.profile_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MistSecondary
                )
            }
        }

        // User Card
        item(key = "user_card") {
            GlassCard(
                shape = RoundedCornerShape(24.dp),
                highlighted = true,
                accentColor = palette.primary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(18.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(palette.primary.copy(alpha = 0.25f))
                            .border(1.5.dp, palette.secondary, CircleShape)
                    ) {
                        if (!avatarUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = avatarUrl,
                                contentDescription = displayName,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Person,
                                contentDescription = null,
                                tint = PureFrostWhite,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.titleMedium,
                                color = PureFrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            if (isAdmin) {
                                GlassBadge(text = "ADMIN", color = palette.secondary)
                            }
                        }
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = "Watchlist: $watchlistCount  •  Watched: $historyCount",
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.secondary
                        )
                    }
                }
            }
        }

        // Admin Entry (strictly role-gated)
        if (isAdmin) {
            item(key = "admin_entry") {
                GlassCard(
                    shape = RoundedCornerShape(20.dp),
                    highlighted = true,
                    accentColor = palette.secondary,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onOpenAdminDashboard)
                        .testTag("open_admin_dashboard_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    ) {
                        Icon(
                            Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = palette.secondary,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.admin_title),
                                style = MaterialTheme.typography.titleSmall,
                                color = PureFrostWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = stringResource(R.string.admin_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MistSecondary
                            )
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MistSecondary)
                    }
                }
            }
        }

        // Language & Preferences
        item(key = "prefs_card") {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Language, contentDescription = null, tint = palette.secondary)
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.settings_language),
                            style = MaterialTheme.typography.titleSmall,
                            color = PureFrostWhite,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        listOf("en" to "English", "hi" to "हिन्दी").forEach { (code, label) ->
                            val selected = preferredLanguage == code
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        if (selected) palette.primary.copy(alpha = 0.34f)
                                        else PureFrostWhite.copy(alpha = 0.06f)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) palette.secondary else PureFrostWhite.copy(alpha = 0.14f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { onSelectLanguage(code) }
                                    .testTag("lang_chip_$code")
                            ) {
                                Text(
                                    text = label,
                                    color = PureFrostWhite,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.Notifications, contentDescription = null, tint = palette.primary)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.settings_notifications),
                                style = MaterialTheme.typography.titleSmall,
                                color = PureFrostWhite
                            )
                        }
                        Switch(
                            checked = notificationsEnabled,
                            onCheckedChange = onToggleNotifications,
                            colors = SwitchDefaults.colors(checkedTrackColor = palette.primary)
                        )
                    }
                }
            }
        }

        // Studio + Info Menu
        item(key = "menu_card") {
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsRow(
                        icon = Icons.Rounded.AutoAwesome,
                        label = stringResource(R.string.studio_title),
                        onClick = onOpenFxStudio
                    )
                    SettingsRow(
                        icon = Icons.Rounded.PlayCircleOutline,
                        label = stringResource(R.string.fx_replay_splash_title),
                        onClick = onReplaySplash
                    )
                    SettingsRow(
                        icon = Icons.Rounded.Policy,
                        label = stringResource(R.string.settings_privacy),
                        onClick = {
                            infoDialog = "Privacy Policy" to
                                "AKSHTV stores your profile, watchlist, watch history, and reports securely in Firebase Firestore under your Google account. You control and can remove your watchlist items anytime."
                        }
                    )
                    SettingsRow(
                        icon = Icons.Rounded.Description,
                        label = stringResource(R.string.settings_terms),
                        onClick = {
                            infoDialog = "Terms of Service" to
                                "AKSHTV aggregates official OTT links and plays only rights-validated free/open movies or user-provided authorized streams. It does not bypass DRM, subscriptions, or paywalls."
                        }
                    )
                    SettingsRow(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        label = stringResource(R.string.settings_help),
                        onClick = {
                            infoDialog = "Help & Support" to
                                "To unlock live TMDB movies & series metadata, add TMDB_API_KEY in the AI Studio Secrets panel. Report broken streams directly from any title's Details page."
                        }
                    )
                    SettingsRow(
                        icon = Icons.Rounded.Info,
                        label = stringResource(R.string.settings_about),
                        onClick = {
                            infoDialog = "About AKSHTV" to
                                "AKSHTV v${BuildConfig.VERSION_NAME}\nOne App. Endless Entertainment.\n\nDeveloped by Akash Kumar — Creative Developer • Tech Enthusiast."
                        }
                    )
                }
            }
        }

        // Sign Out
        item(key = "logout_button") {
            Button(
                onClick = onSignOut,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LiveCrimson.copy(alpha = 0.22f),
                    contentColor = PureFrostWhite
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("sign_out_button")
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = LiveCrimson)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_logout), color = PureFrostWhite, fontWeight = FontWeight.Bold)
            }
        }
    }

    infoDialog?.let { (title, body) ->
        AlertDialog(
            onDismissRequest = { infoDialog = null },
            title = { Text(title) },
            text = { Text(body) },
            confirmButton = {
                TextButton(onClick = { infoDialog = null }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val palette = LocalGlassPalette.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Icon(icon, contentDescription = null, tint = palette.secondary, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall,
            color = PureFrostWhite,
            modifier = Modifier.weight(1f)
        )
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MistSecondary)
    }
}
