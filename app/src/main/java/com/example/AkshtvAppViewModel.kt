package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.database.AkshtvDatabase
import com.example.core.database.SearchHistoryEntity
import com.example.core.network.TmdbHomeSections
import com.example.core.network.TmdbRepository
import com.example.data.Channel
import com.example.data.GlassFxSettings
import com.example.data.PreferencesRepository
import com.example.data.repository.AkshtvFirestoreRepository
import com.example.data.repository.FreeEntertainmentCatalog
import com.example.data.repository.OttDirectoryDefaults
import com.example.domain.model.AccessType
import com.example.domain.model.ContentReport
import com.example.domain.model.HeroBanner
import com.example.domain.model.MainTab
import com.example.domain.model.MediaKind
import com.example.domain.model.MovieItem
import com.example.domain.model.OttContent
import com.example.domain.model.ProviderOffer
import com.example.domain.model.TmdbStatus
import com.example.domain.model.UserProfile
import com.example.domain.model.WatchHistoryEntry
import com.example.domain.model.WatchlistEntry
import com.example.player.PlayerController
import com.example.player.PlayerUiState
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

class AkshtvAppViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsRepo = PreferencesRepository(application)
    private val database = AkshtvDatabase.getInstance(application)
    private val dao = database.dao()
    private val tmdbRepo = TmdbRepository(dao)
    private val firestoreRepo = AkshtvFirestoreRepository(application)
    val playerController = PlayerController(application)

    val playerState: StateFlow<PlayerUiState> = playerController.state

    val fxSettings: StateFlow<GlassFxSettings> = prefsRepo.fxSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GlassFxSettings())

    val hasCompletedOnboarding: StateFlow<Boolean> = prefsRepo.hasCompletedOnboarding
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    val preferredLanguage: StateFlow<String> = prefsRepo.preferredLanguage
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), "en")

    val customChannels: StateFlow<List<Channel>> = prefsRepo.customChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val searchHistory: StateFlow<List<String>> = dao.observeSearchHistory()
        .map { list -> list.map { it.query } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _currentTab = MutableStateFlow(MainTab.HOME)
    val currentTab: StateFlow<MainTab> = _currentTab.asStateFlow()

    private val _selectedContent = MutableStateFlow<OttContent?>(null)
    val selectedContent: StateFlow<OttContent?> = _selectedContent.asStateFlow()

    private val _detailProviders = MutableStateFlow<List<ProviderOffer>>(emptyList())
    val detailProviders: StateFlow<List<ProviderOffer>> = _detailProviders.asStateFlow()

    private val _detailSimilar = MutableStateFlow<List<OttContent>>(emptyList())
    val detailSimilar: StateFlow<List<OttContent>> = _detailSimilar.asStateFlow()

    private val _playingContent = MutableStateFlow<OttContent?>(null)
    val playingContent: StateFlow<OttContent?> = _playingContent.asStateFlow()

    private val _showFxStudio = MutableStateFlow(false)
    val showFxStudio: StateFlow<Boolean> = _showFxStudio.asStateFlow()

    private val _showAdminDashboard = MutableStateFlow(false)
    val showAdminDashboard: StateFlow<Boolean> = _showAdminDashboard.asStateFlow()

    private val _showAddCustomDialog = MutableStateFlow(false)
    val showAddCustomDialog: StateFlow<Boolean> = _showAddCustomDialog.asStateFlow()

    private val _tmdbSections = MutableStateFlow(
        TmdbHomeSections(status = if (tmdbRepo.isConfigured()) TmdbStatus.Loading else TmdbStatus.KeyMissing)
    )
    val tmdbSections: StateFlow<TmdbHomeSections> = _tmdbSections.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<OttContent>>(emptyList())
    val searchResults: StateFlow<List<OttContent>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    // Auth-scoped Firestore streams
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _watchlist = MutableStateFlow<List<WatchlistEntry>>(emptyList())
    val watchlist: StateFlow<List<WatchlistEntry>> = _watchlist.asStateFlow()

    private val _history = MutableStateFlow<List<WatchHistoryEntry>>(emptyList())
    val history: StateFlow<List<WatchHistoryEntry>> = _history.asStateFlow()

    private val _catalogMovies = MutableStateFlow<List<MovieItem>>(emptyList())
    val catalogMovies: StateFlow<List<MovieItem>> = _catalogMovies.asStateFlow()

    private val _banners = MutableStateFlow<List<HeroBanner>>(emptyList())
    val banners: StateFlow<List<HeroBanner>> = _banners.asStateFlow()

    private val _reports = MutableStateFlow<List<ContentReport>>(emptyList())
    val reports: StateFlow<List<ContentReport>> = _reports.asStateFlow()

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val freeOpenMovies: List<OttContent> = FreeEntertainmentCatalog.openMovies
    val freeLiveNews: List<OttContent> = FreeEntertainmentCatalog.liveFreeNews
    val allFreeContent: List<OttContent> = FreeEntertainmentCatalog.allFreeContent
    val ottProviders = OttDirectoryDefaults.providers

    private var activeUserUid: String? = null
    private var authJobs: MutableList<Job> = mutableListOf()
    private var searchJob: Job? = null

    init {
        refreshTmdb()
    }

    fun attachUser(user: FirebaseUser?) {
        val nextUid = user?.uid
        if (nextUid == activeUserUid) return
        authJobs.forEach { it.cancel() }
        authJobs.clear()
        activeUserUid = nextUid

        if (user == null) {
            _userProfile.value = null
            _isAdmin.value = false
            _watchlist.value = emptyList()
            _history.value = emptyList()
            _catalogMovies.value = emptyList()
            _banners.value = emptyList()
            _reports.value = emptyList()
            _showAdminDashboard.value = false
            return
        }

        authJobs += viewModelScope.launch {
            firestoreRepo.ensureUserProfile(user)
            val admin = firestoreRepo.checkIsAdmin(user)
            _isAdmin.value = admin
            authJobs += launch {
                firestoreRepo.observeReports(user.uid, admin).collect { _reports.value = it }
            }
        }
        authJobs += viewModelScope.launch {
            firestoreRepo.observeUserProfile(user.uid).collect { _userProfile.value = it }
        }
        authJobs += viewModelScope.launch {
            firestoreRepo.observeWatchlist(user.uid).collect { _watchlist.value = it }
        }
        authJobs += viewModelScope.launch {
            firestoreRepo.observeWatchHistory(user.uid).collect { _history.value = it }
        }
        authJobs += viewModelScope.launch {
            firestoreRepo.observeCatalogMovies().collect { _catalogMovies.value = it }
        }
        authJobs += viewModelScope.launch {
            firestoreRepo.observeBanners().collect { _banners.value = it }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch { prefsRepo.setOnboardingCompleted(true) }
    }

    fun selectTab(tab: MainTab) {
        _currentTab.value = tab
    }

    fun refreshTmdb() {
        viewModelScope.launch {
            if (tmdbRepo.isConfigured()) {
                _tmdbSections.value = _tmdbSections.value.copy(status = TmdbStatus.Loading)
            }
            _tmdbSections.value = tmdbRepo.loadHomeSections(preferredLanguage.value)
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.isBlank()) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            delay(320)
            val q = query.trim().lowercase()
            val localMatches = (allFreeContent + _catalogMovies.value.map { it.toOttContent() })
                .filter {
                    it.title.lowercase().contains(q) ||
                        it.description.lowercase().contains(q) ||
                        it.genres.any { g -> g.lowercase().contains(q) }
                }
            val remoteMatches = tmdbRepo.search(query.trim(), preferredLanguage.value).getOrDefault(emptyList())
            _searchResults.value = (localMatches + remoteMatches).distinctBy { it.id }
            _isSearching.value = false
        }
    }

    fun submitSearchHistory(query: String) {
        val clean = query.trim()
        if (clean.length < 2) return
        viewModelScope.launch {
            dao.insertSearchQuery(SearchHistoryEntity(clean))
        }
    }

    fun deleteSearchHistory(query: String) {
        viewModelScope.launch { dao.deleteSearchQuery(query) }
    }

    fun clearSearchHistory() {
        viewModelScope.launch { dao.clearSearchHistory() }
    }

    fun openContentDetails(item: OttContent) {
        _selectedContent.value = item
        _detailProviders.value = emptyList()
        _detailSimilar.value = emptyList()
        if (item.tmdbId != null) {
            viewModelScope.launch {
                tmdbRepo.fetchDetails(item, preferredLanguage.value).onSuccess { enriched ->
                    if (_selectedContent.value?.id == item.id) {
                        _selectedContent.value = enriched.content
                        _detailProviders.value = enriched.providers
                        _detailSimilar.value = enriched.similar
                    }
                }
            }
        }
    }

    fun closeContentDetails() {
        _selectedContent.value = null
    }

    fun startPlayback(content: OttContent, resumePositionMs: Long = 0L) {
        val streamUrl = content.streamUrl
        if (streamUrl.isNullOrBlank()) {
            _toastMessage.value = "No direct stream available. Open Official Source instead."
            return
        }
        val effectiveResume = if (resumePositionMs > 0L) {
            resumePositionMs
        } else {
            _history.value.firstOrNull { it.contentId == content.id }?.progressMs ?: 0L
        }
        _playingContent.value = content
        playerController.playStream(
            url = streamUrl,
            autoPlay = true,
            compactDataMode = fxSettings.value.compactDataMode,
            initialPositionMs = effectiveResume
        )
    }

    fun resumeHistory(entry: WatchHistoryEntry) {
        val found = FreeEntertainmentCatalog.findById(entry.contentId)
            ?: _catalogMovies.value.firstOrNull { it.id == entry.contentId }?.toOttContent()
        val content = found ?: OttContent(
            id = entry.contentId,
            title = entry.title,
            description = "Resuming from your AKSHTV watch history.",
            mediaType = MediaKind.safeParse(entry.mediaType),
            posterUrl = entry.posterUrl,
            streamUrl = entry.streamUrl,
            accessType = AccessType.FREE,
            rightsVerifiedFree = !entry.streamUrl.isNullOrBlank()
        )
        startPlayback(content, entry.progressMs)
    }

    fun closePlayer() {
        _playingContent.value?.let { item ->
            saveWatchProgress(item, playerController.getCurrentPositionMs(), playerController.getDurationMs())
        }
        playerController.pause()
        _playingContent.value = null
    }

    fun playAdjacentFree(step: Int) {
        val current = _playingContent.value ?: return
        val idx = allFreeContent.indexOfFirst { it.id == current.id }
        if (idx < 0 || allFreeContent.isEmpty()) return
        val next = allFreeContent[(idx + step + allFreeContent.size) % allFreeContent.size]
        startPlayback(next, 0L)
    }

    fun saveWatchProgress(content: OttContent, progressMs: Long, durationMs: Long) {
        val uid = activeUserUid ?: return
        viewModelScope.launch {
            firestoreRepo.saveWatchProgress(uid, content, progressMs, durationMs)
        }
    }

    fun toggleWatchlist(content: OttContent) {
        val uid = activeUserUid ?: return
        val isSaved = _watchlist.value.any { it.contentId == content.id || it.id == content.id }
        viewModelScope.launch {
            firestoreRepo.toggleWatchlist(uid, content, isSaved)
                .onSuccess {
                    _toastMessage.value = if (isSaved) "Removed from Watchlist" else "Added to Watchlist"
                }
                .onFailure {
                    _toastMessage.value = it.localizedMessage ?: "Watchlist sync failed"
                }
        }
    }

    fun removeWatchlistEntry(entry: WatchlistEntry) {
        val uid = activeUserUid ?: return
        viewModelScope.launch {
            firestoreRepo.toggleWatchlist(uid, entry.toOttContent(), currentlySaved = true)
        }
    }

    fun submitReport(content: OttContent, reason: String) {
        val uid = activeUserUid ?: return
        viewModelScope.launch {
            firestoreRepo.submitReport(uid, content.id, content.title, reason)
                .onSuccess { _toastMessage.value = "Report submitted. Thank you!" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Failed to submit report" }
        }
    }

    fun updateLanguage(code: String) {
        viewModelScope.launch {
            prefsRepo.setPreferredLanguage(code)
            activeUserUid?.let { firestoreRepo.updateUserPreferences(it, preferredLanguage = code) }
            refreshTmdb()
        }
    }

    fun toggleNotifications(enabled: Boolean) {
        val uid = activeUserUid ?: return
        viewModelScope.launch {
            firestoreRepo.updateUserPreferences(uid, notificationsEnabled = enabled)
        }
    }

    fun updateFxSettings(settings: GlassFxSettings) {
        viewModelScope.launch {
            prefsRepo.updateFxSettings(settings)
            playerController.applyTrackConstraints(settings.compactDataMode)
        }
    }

    fun openFxStudio() { _showFxStudio.value = true }
    fun closeFxStudio() { _showFxStudio.value = false }
    fun openAdminDashboard() { if (_isAdmin.value) _showAdminDashboard.value = true }
    fun closeAdminDashboard() { _showAdminDashboard.value = false }
    fun openAddCustomDialog() { _showAddCustomDialog.value = true }
    fun closeAddCustomDialog() { _showAddCustomDialog.value = false }

    fun addCustomChannel(name: String, url: String, category: String) {
        val ch = Channel(
            id = "custom_${UUID.randomUUID().toString().take(8)}",
            name = name,
            streamUrl = url,
            category = category,
            countryCode = "IN",
            isCustom = true,
            programTitle = "Authorized Stream"
        )
        viewModelScope.launch {
            prefsRepo.addCustomChannel(ch)
            _showAddCustomDialog.value = false
            _toastMessage.value = "Stream added to My List"
        }
    }

    fun deleteCustomChannel(id: String) {
        viewModelScope.launch { prefsRepo.removeCustomChannel(id) }
    }

    fun playCustomChannel(ch: Channel) {
        startPlayback(
            OttContent(
                id = ch.id,
                title = ch.name,
                description = "User-provided authorized stream.",
                mediaType = MediaKind.LIVE,
                streamUrl = ch.streamUrl,
                accessType = AccessType.LINK_ONLY,
                rightsVerifiedFree = false
            )
        )
    }

    // Admin actions
    fun saveAdminMovie(movie: MovieItem, existingId: String?) {
        viewModelScope.launch {
            firestoreRepo.saveMovie(movie, existingId)
                .onSuccess { _toastMessage.value = "Catalog saved" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Admin write failed" }
        }
    }

    fun deleteAdminMovie(movieId: String) {
        viewModelScope.launch { firestoreRepo.deleteMovie(movieId) }
    }

    fun saveAdminBanner(banner: HeroBanner, existingId: String?) {
        viewModelScope.launch {
            firestoreRepo.saveBanner(banner, existingId)
                .onSuccess { _toastMessage.value = "Banner saved" }
                .onFailure { _toastMessage.value = it.localizedMessage ?: "Banner write failed" }
        }
    }

    fun deleteAdminBanner(bannerId: String) {
        viewModelScope.launch { firestoreRepo.deleteBanner(bannerId) }
    }

    fun updateReportStatus(reportId: String, status: String) {
        viewModelScope.launch { firestoreRepo.updateReportStatus(reportId, status) }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
    }
}
