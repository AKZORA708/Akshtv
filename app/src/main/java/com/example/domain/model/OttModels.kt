package com.example.domain.model

import androidx.annotation.Keep
import androidx.compose.runtime.Immutable
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class MainTab(val route: String, val label: String) {
    HOME("home", "Home"),
    EXPLORE("explore", "Explore"),
    OTT_HUB("ott_hub", "OTT Hub"),
    MY_LIST("my_list", "My List"),
    PROFILE("profile", "Profile")
}

enum class MediaKind(val value: String) {
    MOVIE("MOVIE"),
    SERIES("SERIES"),
    LIVE("LIVE"),
    DOCUMENTARY("DOCUMENTARY");

    companion object {
        fun safeParse(raw: String?): MediaKind =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: MOVIE
    }
}

enum class AccessType(val value: String) {
    FREE("FREE"),
    SUBSCRIPTION("SUBSCRIPTION"),
    RENT("RENT"),
    LINK_ONLY("LINK_ONLY");

    companion object {
        fun safeParse(raw: String?): AccessType =
            entries.firstOrNull { it.value.equals(raw, ignoreCase = true) } ?: LINK_ONLY
    }
}

@Immutable
data class OttContent(
    val id: String,
    val title: String,
    val description: String,
    val mediaType: MediaKind = MediaKind.MOVIE,
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val streamUrl: String? = null,
    val trailerUrl: String? = null,
    val releaseYear: Int = 0,
    val runtimeMinutes: Int = 0,
    val rating: Double = 0.0,
    val ratingSource: String = "",
    val genres: List<String> = emptyList(),
    val cast: List<String> = emptyList(),
    val director: String = "",
    val language: String = "en",
    val accessType: AccessType = AccessType.LINK_ONLY,
    val rightsVerifiedFree: Boolean = false,
    val providerId: String? = null,
    val providerName: String? = null,
    val officialWatchUrl: String? = null,
    val featured: Boolean = false,
    val tmdbId: Int? = null,
    val accentIndex: Int = 0
)

@Immutable
data class StreamingProvider(
    val id: String,
    val name: String,
    val tagline: String,
    val officialWebsite: String,
    val androidPackage: String,
    val accessSummary: String,
    val accentHex: Long,
    val supportsFreeTier: Boolean = false,
    val region: String = "IN"
)

@Immutable
data class ProviderOffer(
    val providerName: String,
    val logoUrl: String? = null,
    val accessType: AccessType = AccessType.SUBSCRIPTION,
    val officialLink: String
)

// --- Firestore Models (@Keep + @IgnoreExtraProperties + @DocumentId + Defaults) ---

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val email: String = "",
    val avatarUrl: String? = null,
    val preferredLanguage: String = "en",
    val favouriteGenres: List<String> = emptyList(),
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class MovieItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val mediaType: String = "MOVIE",
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val streamUrl: String? = null,
    val trailerUrl: String? = null,
    val releaseYear: Long = 2024L,
    val runtimeMinutes: Long = 0L,
    val rating: Double = 0.0,
    val ratingSource: String = "AKSHTV Catalog",
    val genres: List<String> = emptyList(),
    val director: String = "",
    val language: String = "en",
    val accessType: String = "LINK_ONLY",
    val providerId: String? = null,
    val officialWatchUrl: String? = null,
    val featured: Boolean = false,
    val createdBy: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toOttContent(): OttContent = OttContent(
        id = id.ifBlank { "cat_${title.hashCode().toUInt()}" },
        title = title,
        description = description,
        mediaType = MediaKind.safeParse(mediaType),
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        streamUrl = streamUrl,
        trailerUrl = trailerUrl,
        releaseYear = releaseYear.toInt(),
        runtimeMinutes = runtimeMinutes.toInt(),
        rating = rating,
        ratingSource = ratingSource,
        genres = genres,
        director = director,
        language = language,
        accessType = AccessType.safeParse(accessType),
        rightsVerifiedFree = accessType.equals("FREE", ignoreCase = true) && !streamUrl.isNullOrBlank(),
        providerId = providerId,
        officialWatchUrl = officialWatchUrl,
        featured = featured
    )
}

@Keep
@IgnoreExtraProperties
data class HeroBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val imageUrl: String = "",
    val contentId: String = "",
    val active: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class WatchlistEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val title: String = "",
    val mediaType: String = "MOVIE",
    val posterUrl: String? = null,
    val backdropUrl: String? = null,
    val releaseYear: Long = 0L,
    val rating: Double = 0.0,
    val accessType: String = "LINK_ONLY",
    @ServerTimestamp val addedAt: Timestamp? = null
) {
    fun toOttContent(): OttContent = OttContent(
        id = contentId.ifBlank { id },
        title = title,
        description = "Saved in your cloud-synced AKSHTV Watchlist.",
        mediaType = MediaKind.safeParse(mediaType),
        posterUrl = posterUrl,
        backdropUrl = backdropUrl,
        releaseYear = releaseYear.toInt(),
        rating = rating,
        accessType = AccessType.safeParse(accessType),
        rightsVerifiedFree = accessType.equals("FREE", ignoreCase = true)
    )
}

@Keep
@IgnoreExtraProperties
data class WatchHistoryEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val title: String = "",
    val mediaType: String = "MOVIE",
    val posterUrl: String? = null,
    val streamUrl: String? = null,
    val progressMs: Long = 0L,
    val durationMs: Long = 0L,
    @ServerTimestamp val lastWatchedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ContentReport(
    @DocumentId val id: String = "",
    val userId: String = "",
    val contentId: String = "",
    val contentTitle: String = "",
    val reason: String = "",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface TmdbStatus {
    data object KeyMissing : TmdbStatus
    data object Loading : TmdbStatus
    data object Connected : TmdbStatus
    data class Error(val message: String) : TmdbStatus
}
