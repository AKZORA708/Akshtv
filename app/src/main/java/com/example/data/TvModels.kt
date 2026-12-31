package com.example.data

import androidx.compose.runtime.Immutable

@Immutable
data class Channel(
    val id: String,
    val name: String,
    val streamUrl: String,
    val logoUrl: String? = null,
    val countryCode: String = "IN",
    val category: String = "General",
    val language: String = "",
    val quality: String = "HD",
    val isFeatured: Boolean = false,
    val isCustom: Boolean = false,
    val programTitle: String = "Live Broadcast",
    val accentIndex: Int = 0
)

@Immutable
data class CountryOption(
    val code: String,
    val name: String,
    val flagEmoji: String,
    val playlistUrl: String?
)

@Immutable
enum class GlassFxPreset(
    val id: String,
    val label: String,
    val tagline: String
) {
    AURORA("aurora", "Aurora Glass", "Cyan & violet prism glow"),
    PRISM("prism", "Neon Prism", "Electric magenta & aqua"),
    OBSIDIAN("obsidian", "Obsidian Frost", "Silver mist & ice blue"),
    EMBER("ember", "Solar Ember", "Warm amber & rose gold")
}

@Immutable
data class GlassFxSettings(
    val preset: GlassFxPreset = GlassFxPreset.AURORA,
    val frostOpacity: Float = 0.62f,
    val glowIntensity: Float = 0.80f,
    val prismShimmer: Boolean = true,
    val floatingParticles: Boolean = true,
    val cinemaVignette: Boolean = true,
    val autoPlayOnSelect: Boolean = true,
    val compactDataMode: Boolean = false
)

enum class NavTab(val route: String, val label: String) {
    LIVE("live", "Live"),
    EXPLORE("explore", "Explore"),
    SAVED("saved", "Saved"),
    STUDIO("studio", "Studio")
}

sealed interface FeedSyncState {
    data object Idle : FeedSyncState
    data object Syncing : FeedSyncState
    data class Synced(val count: Int, val countryCode: String) : FeedSyncState
    data class Fallback(val reason: String) : FeedSyncState
}

object ChannelCatalogDefaults {
    val countries = listOf(
        CountryOption("IN", "India", "🇮🇳", "https://iptv-org.github.io/iptv/countries/in.m3u"),
        CountryOption("US", "USA", "🇺🇸", "https://iptv-org.github.io/iptv/countries/us.m3u"),
        CountryOption("GB", "UK", "🇬🇧", "https://iptv-org.github.io/iptv/countries/gb.m3u"),
        CountryOption("JP", "Japan", "🇯🇵", "https://iptv-org.github.io/iptv/countries/jp.m3u"),
        CountryOption("KR", "Korea", "🇰🇷", "https://iptv-org.github.io/iptv/countries/kr.m3u"),
        CountryOption("GL", "Global", "🌐", null)
    )

    val categories = listOf(
        "All",
        "News",
        "Entertainment",
        "Movies",
        "Music",
        "Sports",
        "Business",
        "Culture",
        "Kids"
    )
}
