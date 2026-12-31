package com.example

import android.app.Activity
import android.content.pm.ActivityInfo
import android.os.Bundle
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.NavTab
import com.example.ui.components.AddCustomStreamDialog
import com.example.ui.components.AmbientGlassBackdrop
import com.example.ui.components.FloatingGlassBottomBar
import com.example.ui.components.GlassNavigationRail
import com.example.ui.components.LivePlayerSurface
import com.example.ui.screens.DeveloperSplashScreen
import com.example.ui.screens.ExploreScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.FxStudioScreen
import com.example.ui.screens.LiveScreen
import com.example.ui.theme.AkshxTvTheme

class MainActivity : ComponentActivity() {
    private val viewModel: AkshxTvViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(Color.Transparent.toArgb())
        )
        setContent {
            AkshxTvApp(viewModel = viewModel)
        }
    }

    override fun onStop() {
        super.onStop()
        viewModel.playerController.pause()
    }
}

@Composable
private fun AkshxTvApp(viewModel: AkshxTvViewModel) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val selectedCountry by viewModel.selectedCountry.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredChannels by viewModel.filteredChannels.collectAsStateWithLifecycle()
    val mergedCountryChannels by viewModel.mergedCountryChannels.collectAsStateWithLifecycle()
    val activeChannel by viewModel.activeChannel.collectAsStateWithLifecycle()
    val favoriteIds by viewModel.favoriteIds.collectAsStateWithLifecycle()
    val favoriteChannels by viewModel.favoriteChannels.collectAsStateWithLifecycle()
    val recentChannels by viewModel.recentChannels.collectAsStateWithLifecycle()
    val customChannels by viewModel.customChannels.collectAsStateWithLifecycle()
    val syncState by viewModel.syncState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()
    val fxSettings by viewModel.fxSettings.collectAsStateWithLifecycle()
    val isFullscreen by viewModel.isFullscreen.collectAsStateWithLifecycle()
    val showAddCustom by viewModel.showAddCustomDialog.collectAsStateWithLifecycle()
    var showSplash by rememberSaveable { mutableStateOf(true) }

    val view = LocalView.current
    DisposableEffect(isFullscreen) {
        val window = (view.context as? Activity)?.window
        val activity = view.context as? Activity
        if (window != null && activity != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            if (isFullscreen) {
                controller.hide(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            } else {
                controller.show(WindowInsetsCompat.Type.systemBars())
                activity.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
        onDispose { }
    }

    // Predictive back handling: exit fullscreen first, or return to Live tab from secondary tabs
    BackHandler(enabled = isFullscreen || currentTab != NavTab.LIVE) {
        if (isFullscreen) {
            viewModel.exitFullscreen()
        } else {
            viewModel.selectTab(NavTab.LIVE)
        }
    }

    AkshxTvTheme(fxSettings = fxSettings) {
        if (isFullscreen) {
            LivePlayerSurface(
                channel = activeChannel,
                exoPlayer = viewModel.playerController.exoPlayer,
                playerState = playerState,
                isFavorite = activeChannel?.let { it.id in favoriteIds } == true,
                isFullscreen = true,
                onTogglePlayPause = viewModel::togglePlayPause,
                onToggleMute = viewModel::toggleMute,
                onToggleFavorite = { activeChannel?.let { viewModel.toggleFavorite(it.id) } },
                onToggleFullscreen = viewModel::toggleFullscreen,
                onNextChannel = viewModel::nextChannel,
                onPrevChannel = viewModel::prevChannel,
                onRetry = viewModel::retryPlayer,
                modifier = Modifier.fillMaxSize()
            )
        } else {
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
                                    Modifier.widthIn(max = 760.dp)
                                } else {
                                    Modifier.fillMaxSize()
                                }

                                Crossfade(
                                    targetState = currentTab,
                                    animationSpec = tween(220),
                                    label = "tab_crossfade",
                                    modifier = contentModifier
                                ) { tab ->
                                    when (tab) {
                                        NavTab.LIVE -> LiveScreen(
                                            channels = filteredChannels,
                                            allCountryCount = mergedCountryChannels.size,
                                            activeChannel = activeChannel,
                                            selectedCountry = selectedCountry,
                                            selectedCategory = selectedCategory,
                                            searchQuery = searchQuery,
                                            favoriteIds = favoriteIds,
                                            syncState = syncState,
                                            exoPlayer = viewModel.playerController.exoPlayer,
                                            playerState = playerState,
                                            onSelectChannel = { viewModel.selectChannel(it) },
                                            onSelectCountry = viewModel::selectCountry,
                                            onSelectCategory = viewModel::selectCategory,
                                            onSearchChange = viewModel::updateSearch,
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onDeleteCustom = viewModel::deleteCustomChannel,
                                            onTogglePlayPause = viewModel::togglePlayPause,
                                            onToggleMute = viewModel::toggleMute,
                                            onToggleFullscreen = viewModel::toggleFullscreen,
                                            onNextChannel = viewModel::nextChannel,
                                            onPrevChannel = viewModel::prevChannel,
                                            onRetryPlayer = viewModel::retryPlayer,
                                            onRefreshFeed = viewModel::refreshFeed,
                                            onOpenAddCustom = viewModel::openAddCustomDialog,
                                            bottomPadding = innerPadding
                                        )

                                        NavTab.EXPLORE -> ExploreScreen(
                                            activeChannelId = activeChannel?.id,
                                            selectedCountry = selectedCountry,
                                            onWatchChannel = { viewModel.selectChannel(it, switchToLive = true) },
                                            onJumpCountry = viewModel::jumpToCountry,
                                            onJumpCategory = viewModel::jumpToCategory,
                                            bottomPadding = innerPadding
                                        )

                                        NavTab.SAVED -> FavoritesScreen(
                                            favoriteChannels = favoriteChannels,
                                            recentChannels = recentChannels,
                                            customChannels = customChannels,
                                            activeChannelId = activeChannel?.id,
                                            favoriteIds = favoriteIds,
                                            onSelectChannel = { viewModel.selectChannel(it, switchToLive = true) },
                                            onToggleFavorite = viewModel::toggleFavorite,
                                            onDeleteCustom = viewModel::deleteCustomChannel,
                                            onOpenAddCustom = viewModel::openAddCustomDialog,
                                            bottomPadding = innerPadding
                                        )

                                        NavTab.STUDIO -> FxStudioScreen(
                                            settings = fxSettings,
                                            onUpdateSettings = viewModel::updateFxSettings,
                                            onReplaySplash = { showSplash = true },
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

            if (showAddCustom) {
                AddCustomStreamDialog(
                    onDismiss = viewModel::dismissAddCustomDialog,
                    onAdd = viewModel::addCustomChannel
                )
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
