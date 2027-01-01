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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.OttDirectoryDefaults
import com.example.domain.model.StreamingProvider
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.SignalEmerald

@Composable
fun OttUniverseScreen(
    providers: List<StreamingProvider>,
    bottomPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalGlassPalette.current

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
        item(key = "ott_header") {
            Column {
                Text(
                    text = stringResource(R.string.ott_hub_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = PureFrostWhite,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = stringResource(R.string.ott_hub_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MistSecondary
                )
            }
        }

        item(key = "compliance_notice") {
            GlassCard(
                shape = RoundedCornerShape(18.dp),
                accentColor = palette.secondary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = palette.secondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Official platform deep-links only. Opens the installed app or verified HTTPS website — no DRM bypass, scraping, or paywall circumvention.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MistSecondary
                    )
                }
            }
        }

        items(providers, key = { it.id }) { provider ->
            val accent = Color(provider.accentHex)
            GlassCard(
                shape = RoundedCornerShape(22.dp),
                accentColor = accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { OttDirectoryDefaults.openOfficialPlatform(context, provider) }
                    .testTag("ott_provider_${provider.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(accent.copy(alpha = 0.85f), accent.copy(alpha = 0.35f))
                                )
                            )
                            .border(1.dp, PureFrostWhite.copy(alpha = 0.28f), RoundedCornerShape(16.dp))
                    ) {
                        Text(
                            text = provider.name.take(2).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = PureFrostWhite,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = provider.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureFrostWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = provider.tagline,
                            style = MaterialTheme.typography.bodySmall,
                            color = MistSecondary
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            GlassBadge(
                                text = provider.accessSummary.uppercase(),
                                color = if (provider.supportsFreeTier) SignalEmerald else palette.primary
                            )
                            GlassBadge(text = provider.region, color = palette.secondary)
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    Button(
                        onClick = { OttDirectoryDefaults.openOfficialPlatform(context, provider) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent.copy(alpha = 0.26f),
                            contentColor = PureFrostWhite
                        ),
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                            contentDescription = "Open ${provider.name}",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Open", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}
