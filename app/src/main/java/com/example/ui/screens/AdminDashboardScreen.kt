package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.domain.model.ContentReport
import com.example.domain.model.HeroBanner
import com.example.domain.model.MovieItem
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.theme.LiveCrimson
import com.example.ui.theme.LocalGlassPalette
import com.example.ui.theme.MistSecondary
import com.example.ui.theme.PureFrostWhite
import com.example.ui.theme.SignalEmerald
import com.example.ui.theme.VoidObsidian

@Composable
fun AdminDashboardScreen(
    movies: List<MovieItem>,
    banners: List<HeroBanner>,
    reports: List<ContentReport>,
    onSaveMovie: (MovieItem, String?) -> Unit,
    onDeleteMovie: (String) -> Unit,
    onSaveBanner: (HeroBanner, String?) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onUpdateReportStatus: (reportId: String, status: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(onBack = onBack)
    val palette = LocalGlassPalette.current
    var activeTab by remember { mutableIntStateOf(0) }
    var editingMovie by remember { mutableStateOf<MovieItem?>(null) }
    var showMovieDialog by remember { mutableStateOf(false) }
    var editingBanner by remember { mutableStateOf<HeroBanner?>(null) }
    var showBannerDialog by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = VoidObsidian,
        floatingActionButton = {
            if (activeTab == 0 || activeTab == 1) {
                FloatingActionButton(
                    onClick = {
                        if (activeTab == 0) {
                            editingMovie = null
                            showMovieDialog = true
                        } else {
                            editingBanner = null
                            showBannerDialog = true
                        }
                    },
                    containerColor = palette.primary,
                    contentColor = PureFrostWhite,
                    modifier = Modifier.testTag("admin_fab_add")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add")
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureFrostWhite)
                }
                Column {
                    Text(
                        text = stringResource(R.string.admin_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = PureFrostWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Movies: ${movies.size} • Banners: ${banners.size} • Open Reports: ${reports.count { it.status == "OPEN" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondary
                    )
                }
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                listOf("Movies", "Banners", "Reports").forEachIndexed { idx, label ->
                    val selected = activeTab == idx
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) palette.primary.copy(alpha = 0.34f) else PureFrostWhite.copy(alpha = 0.06f))
                            .clickable { activeTab = idx }
                            .testTag("admin_tab_${label.lowercase()}")
                    ) {
                        Text(label, color = if (selected) PureFrostWhite else MistSecondary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                when (activeTab) {
                    0 -> {
                        if (movies.isEmpty()) {
                            item { Text("No catalog movies yet. Tap + to add an authorized title.", color = MistSecondary) }
                        }
                        items(movies, key = { it.id }) { m ->
                            GlassCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(m.title, color = PureFrostWhite, fontWeight = FontWeight.Bold)
                                        Text("${m.releaseYear} • ${m.mediaType} • ${m.accessType}", color = MistSecondary, style = MaterialTheme.typography.bodySmall)
                                    }
                                    IconButton(onClick = { editingMovie = m; showMovieDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = palette.secondary)
                                    }
                                    IconButton(onClick = { onDeleteMovie(m.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = LiveCrimson)
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        if (banners.isEmpty()) {
                            item { Text("No hero banners yet. Tap + to feature a banner on Home.", color = MistSecondary) }
                        }
                        items(banners, key = { it.id }) { b ->
                            GlassCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth().padding(14.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(b.title, color = PureFrostWhite, fontWeight = FontWeight.Bold)
                                        Text(if (b.active) "ACTIVE" else "HIDDEN", color = if (b.active) SignalEmerald else MistSecondary, style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = { editingBanner = b; showBannerDialog = true }) {
                                        Icon(Icons.Rounded.Edit, contentDescription = "Edit", tint = palette.secondary)
                                    }
                                    IconButton(onClick = { onDeleteBanner(b.id) }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "Delete", tint = LiveCrimson)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        if (reports.isEmpty()) {
                            item { Text("No user reports submitted.", color = MistSecondary) }
                        }
                        items(reports, key = { it.id }) { r ->
                            GlassCard(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(r.contentTitle, color = PureFrostWhite, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        GlassBadge(
                                            text = r.status,
                                            color = when (r.status) {
                                                "RESOLVED" -> SignalEmerald
                                                "DISMISSED" -> MistSecondary
                                                else -> LiveCrimson
                                            }
                                        )
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Text(r.reason, color = MistSecondary, style = MaterialTheme.typography.bodySmall)
                                    if (r.status == "OPEN") {
                                        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                            TextButton(onClick = { onUpdateReportStatus(r.id, "DISMISSED") }) {
                                                Text("Dismiss", color = MistSecondary)
                                            }
                                            TextButton(onClick = { onUpdateReportStatus(r.id, "RESOLVED") }) {
                                                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = SignalEmerald)
                                                Spacer(Modifier.width(4.dp))
                                                Text("Resolve", color = SignalEmerald)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showMovieDialog) {
        MovieEditorDialog(
            initial = editingMovie,
            onDismiss = { showMovieDialog = false },
            onSave = { item ->
                onSaveMovie(item, editingMovie?.id)
                showMovieDialog = false
            }
        )
    }

    if (showBannerDialog) {
        BannerEditorDialog(
            initial = editingBanner,
            onDismiss = { showBannerDialog = false },
            onSave = { item ->
                onSaveBanner(item, editingBanner?.id)
                showBannerDialog = false
            }
        )
    }
}

@Composable
private fun MovieEditorDialog(
    initial: MovieItem?,
    onDismiss: () -> Unit,
    onSave: (MovieItem) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var desc by remember { mutableStateOf(initial?.description.orEmpty()) }
    var streamUrl by remember { mutableStateOf(initial?.streamUrl.orEmpty()) }
    var posterUrl by remember { mutableStateOf(initial?.posterUrl.orEmpty()) }
    var year by remember { mutableStateOf((initial?.releaseYear ?: 2025L).toString()) }
    var accessType by remember { mutableStateOf(initial?.accessType ?: "FREE") }
    var featured by remember { mutableStateOf(initial?.featured ?: false) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(shape = RoundedCornerShape(22.dp), highlighted = true, elevationAlpha = 1.4f) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState())
            ) {
                Text(if (initial == null) "Add Catalog Title" else "Edit Title", color = PureFrostWhite, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = streamUrl, onValueChange = { streamUrl = it }, label = { Text("Authorized Stream URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = posterUrl, onValueChange = { posterUrl = it }, label = { Text("Poster URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("Release Year") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("FREE", "LINK_ONLY", "SUBSCRIPTION").forEach { mode ->
                        TextButton(onClick = { accessType = mode }) {
                            Text(mode, color = if (accessType == mode) SignalEmerald else MistSecondary)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = featured, onCheckedChange = { featured = it })
                    Text("Featured on Home", color = PureFrostWhite)
                }
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        onClick = {
                            if (title.isNotBlank()) {
                                onSave(
                                    MovieItem(
                                        title = title.trim(),
                                        description = desc.trim(),
                                        mediaType = initial?.mediaType ?: "MOVIE",
                                        streamUrl = streamUrl.trim().ifBlank { null },
                                        posterUrl = posterUrl.trim().ifBlank { null },
                                        releaseYear = year.toLongOrNull()?.coerceIn(1888L, 2035L) ?: 2025L,
                                        accessType = accessType,
                                        featured = featured
                                    )
                                )
                            }
                        }
                    ) { Text("Save") }
                }
            }
        }
    }
}

@Composable
private fun BannerEditorDialog(
    initial: HeroBanner?,
    onDismiss: () -> Unit,
    onSave: (HeroBanner) -> Unit
) {
    var title by remember { mutableStateOf(initial?.title.orEmpty()) }
    var subtitle by remember { mutableStateOf(initial?.subtitle.orEmpty()) }
    var imageUrl by remember { mutableStateOf(initial?.imageUrl.orEmpty()) }
    var contentId by remember { mutableStateOf(initial?.contentId ?: "open_big_buck_bunny") }
    var active by remember { mutableStateOf(initial?.active ?: true) }

    Dialog(onDismissRequest = onDismiss) {
        GlassCard(shape = RoundedCornerShape(22.dp), highlighted = true, elevationAlpha = 1.4f) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(18.dp).verticalScroll(rememberScrollState())
            ) {
                Text(if (initial == null) "Add Hero Banner" else "Edit Hero Banner", color = PureFrostWhite, style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = subtitle, onValueChange = { subtitle = it }, label = { Text("Subtitle") }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Image HTTPS URL") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(value = contentId, onValueChange = { contentId = it }, label = { Text("Linked Content ID") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = active, onCheckedChange = { active = it })
                    Text("Active on Home", color = PureFrostWhite)
                }
                Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF8B5CF6)),
                        onClick = {
                            if (title.isNotBlank() && imageUrl.trim().startsWith("https://")) {
                                onSave(
                                    HeroBanner(
                                        title = title.trim(),
                                        subtitle = subtitle.trim(),
                                        imageUrl = imageUrl.trim(),
                                        contentId = contentId.trim().ifBlank { "open_big_buck_bunny" },
                                        active = active
                                    )
                                )
                            }
                        }
                    ) { Text("Save") }
                }
            }
        }
    }
}
