package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Channel
import com.example.data.ChannelRepository
import com.example.data.CuratedChannels
import com.example.data.FeedSyncState
import com.example.data.GlassFxSettings
import com.example.data.NavTab
import com.example.data.PreferencesRepository
import com.example.player.PlayerController
import com.example.player.PlayerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AkshxTvViewModel(application: Application) : AndroidViewModel(application) {
    private val channelRepository = ChannelRepository()
    private val prefsRepository = PreferencesRepository(application)
    val playerController = PlayerController(application)

    private val _currentTab = MutableStateFlow(NavTab.LIVE)
    val currentTab: StateFlow<NavTab> = _currentTab.asStateFlow()

    private val _selectedCountry = MutableStateFlow("IN")
    val selectedCountry: StateFlow<String> = _selectedCountry.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _countryChannels = MutableStateFlow(CuratedChannels.forCountry("IN"))
    private val _allKnownChannels = MutableStateFlow(CuratedChannels.starterChannels)

    private val _activeChannel = MutableStateFlow<Channel?>(CuratedChannels.forCountry("IN").firstOrNull())
    val activeChannel: StateFlow<Channel?> = _activeChannel.asStateFlow()

    private val _syncState = MutableStateFlow<FeedSyncState>(FeedSyncState.Idle)
    val syncState: StateFlow<FeedSyncState> = _syncState.asStateFlow()

    private val _isFullscreen = MutableStateFlow(false)
    val isFullscreen: StateFlow<Boolean> = _isFullscreen.asStateFlow()

    private val _showAddCustomDialog = MutableStateFlow(false)
    val showAddCustomDialog: StateFlow<Boolean> = _showAddCustomDialog.asStateFlow()

    val playerState: StateFlow<PlayerUiState> = playerController.state

    val favoriteIds: StateFlow<Set<String>> = prefsRepository.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), setOf("in_dd_news", "in_wion", "gl_redbull"))

    val recentIds: StateFlow<List<String>> = prefsRepository.recentIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customChannels: StateFlow<List<Channel>> = prefsRepository.customChannels
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val fxSettings: StateFlow<GlassFxSettings> = prefsRepository.fxSettings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GlassFxSettings())

    val mergedCountryChannels: StateFlow<List<Channel>> = combine(
        _countryChannels,
        customChannels,
        _selectedCountry
    ) { remote, custom, country ->
        val matchingCustom = if (country == "GL") custom else custom.filter {
            it.countryCode.equals(country, true) || it.countryCode.equals("IN", true)
        }
        (matchingCustom + remote).distinctBy { it.streamUrl }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CuratedChannels.forCountry("IN"))

    val filteredChannels: StateFlow<List<Channel>> = combine(
        mergedCountryChannels,
        _selectedCategory,
        _searchQuery
    ) { list, category, query ->
        val q = query.trim().lowercase()
        list.filter { ch ->
            val catOk = category.equals("All", true) || ch.category.equals(category, true)
            val queryOk = q.isEmpty() ||
                ch.name.lowercase().contains(q) ||
                ch.category.lowercase().contains(q) ||
                ch.language.lowercase().contains(q) ||
                ch.programTitle.lowercase().contains(q)
            catOk && queryOk
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CuratedChannels.forCountry("IN"))

    val favoriteChannels: StateFlow<List<Channel>> = combine(
        _allKnownChannels,
        customChannels,
        favoriteIds
    ) { known, custom, favs ->
        val map = (custom + known).associateBy { it.id }
        favs.mapNotNull { map[it] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentChannels: StateFlow<List<Channel>> = combine(
        _allKnownChannels,
        customChannels,
        recentIds
    ) { known, custom, recents ->
        val map = (custom + known).associateBy { it.id }
        recents.mapNotNull { map[it] }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            val savedCountry = prefsRepository.selectedCountry.first()
            _selectedCountry.value = savedCountry
            val initialList = CuratedChannels.forCountry(savedCountry).ifEmpty { CuratedChannels.starterChannels }
            _countryChannels.value = initialList
            val initialActive = initialList.firstOrNull()
            _activeChannel.value = initialActive
            if (initialActive != null) {
                val fx = prefsRepository.fxSettings.first()
                playerController.playStream(
                    url = initialActive.streamUrl,
                    autoPlay = fx.autoPlayOnSelect,
                    compactDataMode = fx.compactDataMode
                )
            }
            refreshCountryChannels(savedCountry, forceRefresh = false)
        }
    }

    fun selectTab(tab: NavTab) {
        _currentTab.value = tab
    }

    fun selectCountry(code: String) {
        val normalized = code.uppercase()
        if (_selectedCountry.value == normalized) return
        _selectedCountry.value = normalized
        _selectedCategory.value = "All"
        _searchQuery.value = ""
        viewModelScope.launch {
            prefsRepository.setSelectedCountry(normalized)
        }
        val immediate = CuratedChannels.forCountry(normalized)
        if (immediate.isNotEmpty()) {
            _countryChannels.value = immediate
        }
        refreshCountryChannels(normalized, forceRefresh = false)
    }

    fun jumpToCountry(code: String) {
        selectCountry(code)
        _currentTab.value = NavTab.LIVE
    }

    fun jumpToCategory(category: String) {
        _selectedCategory.value = category
        _currentTab.value = NavTab.LIVE
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun updateSearch(query: String) {
        _searchQuery.value = query
    }

    fun selectChannel(channel: Channel, switchToLive: Boolean = false) {
        _activeChannel.value = channel
        if (switchToLive) {
            _currentTab.value = NavTab.LIVE
        }
        val fx = fxSettings.value
        playerController.playStream(
            url = channel.streamUrl,
            autoPlay = fx.autoPlayOnSelect,
            compactDataMode = fx.compactDataMode
        )
        viewModelScope.launch {
            prefsRepository.recordRecent(channel.id)
        }
    }

    fun nextChannel() {
        val list = filteredChannels.value.ifEmpty { mergedCountryChannels.value }
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == _activeChannel.value?.id }
        val next = list[(currentIdx + 1).mod(list.size)]
        selectChannel(next)
    }

    fun prevChannel() {
        val list = filteredChannels.value.ifEmpty { mergedCountryChannels.value }
        if (list.isEmpty()) return
        val currentIdx = list.indexOfFirst { it.id == _activeChannel.value?.id }
        val prev = list[(currentIdx - 1).mod(list.size)]
        selectChannel(prev)
    }

    fun togglePlayPause() = playerController.togglePlayPause()

    fun toggleMute() = playerController.toggleMute()

    fun retryPlayer() = playerController.retry(compactDataMode = fxSettings.value.compactDataMode)

    fun toggleFullscreen() {
        _isFullscreen.value = !_isFullscreen.value
    }

    fun exitFullscreen() {
        _isFullscreen.value = false
    }

    fun toggleFavorite(channelId: String) {
        viewModelScope.launch {
            prefsRepository.toggleFavorite(channelId)
        }
    }

    fun openAddCustomDialog() {
        _showAddCustomDialog.value = true
    }

    fun dismissAddCustomDialog() {
        _showAddCustomDialog.value = false
    }

    fun addCustomChannel(name: String, url: String, category: String) {
        val newChannel = Channel(
            id = "custom_${System.currentTimeMillis()}",
            name = name,
            streamUrl = url,
            countryCode = _selectedCountry.value,
            category = category,
            quality = "HD",
            isCustom = true,
            programTitle = "Custom Live Stream",
            accentIndex = (name.hashCode().mod(6) + 6) % 6
        )
        viewModelScope.launch {
            prefsRepository.addCustomChannel(newChannel)
            prefsRepository.toggleFavorite(newChannel.id)
            _showAddCustomDialog.value = false
            selectChannel(newChannel, switchToLive = true)
        }
    }

    fun deleteCustomChannel(channelId: String) {
        viewModelScope.launch {
            prefsRepository.removeCustomChannel(channelId)
        }
    }

    fun updateFxSettings(settings: GlassFxSettings) {
        playerController.applyTrackConstraints(settings.compactDataMode)
        viewModelScope.launch {
            prefsRepository.updateFxSettings(settings)
        }
    }

    fun refreshFeed() {
        refreshCountryChannels(_selectedCountry.value, forceRefresh = true)
    }

    private fun refreshCountryChannels(countryCode: String, forceRefresh: Boolean) {
        viewModelScope.launch {
            _syncState.value = FeedSyncState.Syncing
            val (list, state) = channelRepository.loadChannels(countryCode, forceRefresh)
            if (_selectedCountry.value.equals(countryCode, true)) {
                _countryChannels.value = list
                _syncState.value = state
            }
            val mergedKnown = (_allKnownChannels.value + list).distinctBy { it.id }
            _allKnownChannels.value = mergedKnown
            if (_activeChannel.value == null && list.isNotEmpty()) {
                _activeChannel.value = list.first()
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        playerController.release()
    }
}
