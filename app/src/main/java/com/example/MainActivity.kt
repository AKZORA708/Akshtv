package com.example

import android.app.PictureInPictureParams
import android.os.Build
import android.os.Bundle
import android.util.Rational
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.remote.signOutGoogle
import com.example.domain.model.MainTab
import com.example.ui.components.AddCustomStreamDialog
import com.example.ui.components.AmbientGlassBackdrop
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.GlassNavigationRail
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DeveloperSplashScreen
import com.example.ui.screens.ExploreSearchScreen
import com.example.ui.screens.FxStudioScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MovieDetailsScreen
import com.example.ui.screens.MyListScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.OttUniverseScreen
import com.example.ui.screens.OttVideoPlayerScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.theme.AkshxTvTheme
import com.example.ui.theme.PureFrostWhite
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    private val viewModel: AkshtvAppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            AkshtvRootApp(
                viewModel = viewModel,
                onEnterPip = ::enterPipSafely
            )
        }
    }

    private fun enterPipSafely() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            runCatching {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInPictureInPictureMode) {
            return
        }
        viewModel.playerController.pause()
    }
}

@Composable
private fun AkshtvRootApp(
    viewModel: AkshtvAppViewModel,
    onEnterPip: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember { CredentialManager.create(context) }

    val fxSettings by viewModel.fxSettings.collectAsStateWithLifecycle()
    val hasCompletedOnboarding by viewModel.hasCompletedOnboarding.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    var showSplash by rememberSaveable { mutableStateOf(true) }
    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(currentUser?.uid) {
        viewModel.attachUser(currentUser)
    }

    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearToast()
        }
    }

    AkshxTvTheme(fxSettings = fxSettings) {
        when {
            !hasCompletedOnboarding && !showSplash -> {
                OnboardingScreen(onFinished = viewModel::completeOnboarding)
            }

            currentUser == null && !showSplash -> {
                AuthScreen(onSignedIn = { currentUser = Firebase.auth.currentUser })
            }

            currentUser != null -> {
                val user = currentUser!!
                key(user.uid) {
                    AuthenticatedOttApp(
                        user = user,
                        viewModel = viewModel,
                        onEnterPip = onEnterPip,
                        onReplaySplash = { showSplash = true },
                        onSignOut = {
                            viewModel.closePlayer()
                            viewModel.closeContentDetails()
                            signOutGoogle(
                                credentialManager = credentialManager,
                                scope = scope,
                                onSignOutComplete = {
                                    currentUser = null
                                }
                            )
                        }
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            enter = fadeIn(tween(260)),
            exit = fadeOut(tween(420))
        ) {
            DeveloperSplashScreen(
                onFinished = { showSplash = false }
            )
        }
    }
}

@Composable
private fun AuthenticatedOttApp(
    user: FirebaseUser,
    viewModel: AkshtvAppViewModel,
    onEnterPip: () -> Unit,
    onReplaySplash: () -> Unit,
    onSignOut: () -> Unit
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val fxSettings by viewModel.fxSettings.collectAsStateWithLifecycle()
    val preferredLanguage by viewModel.preferredLanguage.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val watchlist by viewModel.watchlist.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val catalogMovies by viewModel.catalogMovies.collectAsStateWithLifecycle()
    val banners by viewModel.banners.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val tmdbSections by viewModel.tmdbSections.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val searchHistory by viewModel.searchHistory.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val customChannels by viewModel.customChannels.collectAsStateWithLifecycle()
    val selectedContent by viewModel.selectedContent.collectAsStateWithLifecycle()
    val detailProviders by viewModel.detailProviders.collectAsStateWithLifecycle()
    val detailSimilar by viewModel.detailSimilar.collectAsStateWithLifecycle()
    val playingContent by viewModel.playingContent.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val showFxStudio by viewModel.showFxStudio.collectAsStateWithLifecycle()
    val showAdminDashboard by viewModel.showAdminDashboard.collectAsStateWithLifecycle()
    val showAddCustom by viewModel.showAddCustomDialog.collectAsStateWithLifecycle()

    var showNotifications by remember { mutableStateOf(false) }

    val catalogOtt = remember(catalogMovies) { catalogMovies.map { it.toOttContent() } }
    val activeBanner = remember(banners) { banners.firstOrNull { it.active } }
    val featuredContent = remember(activeBanner, catalogOtt, tmdbSections, viewModel.freeOpenMovies) {
        activeBanner?.let { b ->
            catalogOtt.firstOrNull { it.id == b.contentId }
                ?: viewModel.allFreeContent.firstOrNull { it.id == b.contentId }
        } ?: catalogOtt.firstOrNull { it.featured }
            ?: tmdbSections.trending.firstOrNull()
            ?: viewModel.freeOpenMovies.firstOrNull()
    }

    // Back handling from secondary tabs when no overlay is open
    BackHandler(
        enabled = playingContent == null &&
            selectedContent == null &&
            !showFxStudio &&
            !showAdminDashboard &&
            currentTab != MainTab.HOME
    ) {
        viewModel.selectTab(MainTab.HOME)
    }

    AmbientGlassBackdrop {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Row(modifier = Modifier.fillMaxSize()) {
                if (useRail) {
                    GlassNavigationRail(
                        currentTab = currentTab,
                        onSelectTab = viewModel::selectTab
                    )
                }

                Scaffold(
                    containerColor = Color.Transparent,
                    contentWindowInsets = WindowInsets(0, 0, 0, 0),
                    modifier = Modifier.weight(1f).fillMaxSize()
                ) { innerPadding ->
                    Box(
                        contentAlignment = Alignment.TopCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        val contentModifier = if (useRail) {
                            Modifier.widthIn(max = 820.dp)
                        } else {
                            Modifier.fillMaxSize()
                        }

                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(220),
                            label = "ott_tab_crossfade",
                            modifier = contentModifier
                        ) { tab ->
                            when (tab) {
                                MainTab.HOME -> HomeScreen(
                                    heroBanner = activeBanner,
                                    featuredContent = featuredContent,
                                    catalogContent = catalogOtt,
                                    freeContent = viewModel.allFreeContent,
                                    continueWatching = history,
                                    tmdbSections = tmdbSections,
                                    userAvatarUrl = userProfile?.avatarUrl ?: user.photoUrl?.toString(),
                                    onRefresh = viewModel::refreshTmdb,
                                    onSearchClick = { viewModel.selectTab(MainTab.EXPLORE) },
                                    onNotificationsClick = { showNotifications = true },
                                    onProfileClick = { viewModel.selectTab(MainTab.PROFILE) },
                                    onContentClick = viewModel::openContentDetails,
                                    onWatchNow = { item ->
                                        if (!item.streamUrl.isNullOrBlank()) viewModel.startPlayback(item)
                                        else viewModel.openContentDetails(item)
                                    },
                                    onResumeHistory = viewModel::resumeHistory,
                                    bottomPadding = innerPadding
                                )

                                MainTab.EXPLORE -> ExploreSearchScreen(
                                    query = searchQuery,
                                    isSearching = isSearching,
                                    searchResults = searchResults,
                                    searchHistory = searchHistory,
                                    freeOpenMovies = viewModel.freeOpenMovies,
                                    freeLiveNews = viewModel.freeLiveNews,
                                    onQueryChange = viewModel::updateSearchQuery,
                                    onSubmitSearch = viewModel::submitSearchHistory,
                                    onDeleteHistoryItem = viewModel::deleteSearchHistory,
                                    onClearHistory = viewModel::clearSearchHistory,
                                    onItemClick = viewModel::openContentDetails,
                                    bottomPadding = innerPadding
                                )

                                MainTab.OTT_HUB -> OttUniverseScreen(
                                    providers = viewModel.ottProviders,
                                    bottomPadding = innerPadding
                                )

                                MainTab.MY_LIST -> MyListScreen(
                                    watchlist = watchlist,
                                    history = history,
                                    customChannels = customChannels,
                                    onOpenContent = viewModel::openContentDetails,
                                    onRemoveWatchlist = viewModel::removeWatchlistEntry,
                                    onResumeHistory = viewModel::resumeHistory,
                                    onPlayCustom = viewModel::playCustomChannel,
                                    onDeleteCustom = viewModel::deleteCustomChannel,
                                    onOpenAddCustom = viewModel::openAddCustomDialog,
                                    bottomPadding = innerPadding
                                )

                                MainTab.PROFILE -> ProfileSettingsScreen(
                                    displayName = userProfile?.name?.ifBlank { user.displayName } ?: "AKSHTV Viewer",
                                    email = user.email ?: "",
                                    avatarUrl = userProfile?.avatarUrl ?: user.photoUrl?.toString(),
                                    profile = userProfile,
                                    preferredLanguage = preferredLanguage,
                                    isAdmin = isAdmin,
                                    watchlistCount = watchlist.size,
                                    historyCount = history.size,
                                    onSelectLanguage = viewModel::updateLanguage,
                                    onToggleNotifications = viewModel::toggleNotifications,
                                    onOpenFxStudio = viewModel::openFxStudio,
                                    onOpenAdminDashboard = viewModel::openAdminDashboard,
                                    onReplaySplash = onReplaySplash,
                                    onSignOut = onSignOut,
                                    bottomPadding = innerPadding
                                )
                            }
                        }

                        if (!useRail) {
                            FloatingGlassBottomBar(
                                currentTab = currentTab,
                                onSelectTab = viewModel::selectTab,
                                modifier = Modifier.align(Alignment.BottomCenter)
                            )
                        }
                    }
                }
            }
        }
    }

    // Overlays
    if (showFxStudio) {
        BackHandler(onBack = viewModel::closeFxStudio)
        AmbientGlassBackdrop {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    IconButton(onClick = viewModel::closeFxStudio) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = PureFrostWhite)
                    }
                    Text("Back to Profile", color = PureFrostWhite)
                }
                FxStudioScreen(
                    settings = fxSettings,
                    onUpdateSettings = viewModel::updateFxSettings,
                    onReplaySplash = {
                        viewModel.closeFxStudio()
                        onReplaySplash()
                    },
                    bottomPadding = PaddingValues(bottom = 24.dp)
                )
            }
        }
    }

    if (showAdminDashboard && isAdmin) {
        AdminDashboardScreen(
            movies = catalogMovies,
            banners = banners,
            reports = reports,
            onSaveMovie = viewModel::saveAdminMovie,
            onDeleteMovie = viewModel::deleteAdminMovie,
            onSaveBanner = viewModel::saveAdminBanner,
            onDeleteBanner = viewModel::deleteAdminBanner,
            onUpdateReportStatus = viewModel::updateReportStatus,
            onBack = viewModel::closeAdminDashboard
        )
    }

    selectedContent?.let { item ->
        MovieDetailsScreen(
            content = item,
            isSavedInWatchlist = watchlist.any { it.contentId == item.id || it.id == item.id },
            providers = detailProviders,
            similar = detailSimilar,
            onBack = viewModel::closeContentDetails,
            onWatchNow = { viewModel.startPlayback(it) },
            onToggleWatchlist = viewModel::toggleWatchlist,
            onSimilarClick = viewModel::openContentDetails,
            onSubmitReport = { reason -> viewModel.submitReport(item, reason) }
        )
    }

    playingContent?.let { item ->
        OttVideoPlayerScreen(
            content = item,
            exoPlayer = viewModel.playerController.exoPlayer,
            playerState = playerState,
            getPositionMs = viewModel.playerController::getCurrentPositionMs,
            getDurationMs = viewModel.playerController::getDurationMs,
            onTogglePlayPause = viewModel.playerController::togglePlayPause,
            onSeekTo = viewModel.playerController::seekTo,
            onSeekBy = viewModel.playerController::seekBy,
            onToggleMute = viewModel.playerController::toggleMute,
            onSetSpeed = viewModel.playerController::setPlaybackSpeed,
            onToggleCaptions = viewModel.playerController::toggleCaptions,
            onNext = { viewModel.playAdjacentFree(1) },
            onPrev = { viewModel.playAdjacentFree(-1) },
            onRetry = { viewModel.playerController.retry(fxSettings.compactDataMode) },
            onEnterPip = onEnterPip,
            onSaveProgress = { pos, dur -> viewModel.saveWatchProgress(item, pos, dur) },
            onBack = viewModel::closePlayer
        )
    }

    if (showAddCustom) {
        AddCustomStreamDialog(
            onDismiss = viewModel::closeAddCustomDialog,
            onAdd = viewModel::addCustomChannel
        )
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            title = { Text("Notifications") },
            text = {
                Text(
                    if (reports.isEmpty()) "You're all caught up! New free releases, live bulletins, and report updates will appear here."
                    else "Latest update: ${reports.first().contentTitle} — Status: ${reports.first().status}."
                )
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) { Text("OK") }
            }
        )
    }
}
