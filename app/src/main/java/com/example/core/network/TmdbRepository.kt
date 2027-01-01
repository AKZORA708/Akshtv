package com.example.core.network

import com.example.BuildConfig
import com.example.core.database.AkshtvDao
import com.example.core.database.CachedContentEntity
import com.example.domain.model.AccessType
import com.example.domain.model.MediaKind
import com.example.domain.model.OttContent
import com.example.domain.model.ProviderOffer
import com.example.domain.model.TmdbStatus
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

data class TmdbHomeSections(
    val status: TmdbStatus = TmdbStatus.KeyMissing,
    val trending: List<OttContent> = emptyList(),
    val popularMovies: List<OttContent> = emptyList(),
    val popularTv: List<OttContent> = emptyList(),
    val topRated: List<OttContent> = emptyList(),
    val popularInIndia: List<OttContent> = emptyList(),
    val actionMovies: List<OttContent> = emptyList(),
    val sciFiMovies: List<OttContent> = emptyList(),
    val comedyMovies: List<OttContent> = emptyList(),
    val documentaries: List<OttContent> = emptyList()
)

data class TmdbEnrichedDetails(
    val content: OttContent,
    val providers: List<ProviderOffer> = emptyList(),
    val similar: List<OttContent> = emptyList()
)

class TmdbRepository(private val dao: AkshtvDao) {

    private val api: TmdbApiService by lazy {
        val moshi = Moshi.Builder()
            .addLast(KotlinJsonAdapterFactory())
            .build()
        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        Retrofit.Builder()
            .baseUrl("https://api.themoviedb.org/3/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(TmdbApiService::class.java)
    }

    private fun readApiKey(): String =
        runCatching { BuildConfig.TMDB_API_KEY.trim() }
            .getOrDefault("")
            .takeUnless { it.isBlank() || it.equals("MY_TMDB_API_KEY", ignoreCase = true) }
            .orEmpty()

    fun isConfigured(): Boolean = readApiKey().isNotBlank()

    suspend fun loadHomeSections(languageCode: String = "en"): TmdbHomeSections = withContext(Dispatchers.IO) {
        val key = readApiKey()
        if (key.isBlank()) {
            return@withContext TmdbHomeSections(status = TmdbStatus.KeyMissing)
        }
        val tmdbLang = if (languageCode == "hi") "hi-IN" else "en-US"
        try {
            coroutineScope {
                val trendingDef = async { api.getTrending(key, tmdbLang).results.mapNotNull { it.toOttContent() } }
                val popMoviesDef = async { api.getPopularMovies(key, tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.MOVIE) } }
                val popTvDef = async { api.getPopularTv(key, tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.SERIES) } }
                val topRatedDef = async { api.getTopRatedMovies(key, tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.MOVIE) } }
                val indiaDef = async { api.discoverMovies(key, region = "IN", language = tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.MOVIE) } }
                val actionDef = async { api.discoverMovies(key, genres = "28", language = tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.MOVIE) } }
                val sciFiDef = async { api.discoverMovies(key, genres = "878", language = tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.MOVIE) } }
                val comedyDef = async { api.discoverMovies(key, genres = "35", language = tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.MOVIE) } }
                val docDef = async { api.discoverMovies(key, genres = "99", language = tmdbLang).results.mapNotNull { it.toOttContent(MediaKind.DOCUMENTARY) } }

                val trending = trendingDef.await()
                val popMovies = popMoviesDef.await()
                val popTv = popTvDef.await()
                val topRated = topRatedDef.await()
                val india = indiaDef.await()
                val action = actionDef.await()
                val sciFi = sciFiDef.await()
                val comedy = comedyDef.await()
                val docs = docDef.await()

                cacheBucket("trending", trending)
                cacheBucket("popular_movies", popMovies)
                cacheBucket("popular_tv", popTv)
                cacheBucket("top_rated", topRated)
                cacheBucket("india", india)

                TmdbHomeSections(
                    status = TmdbStatus.Connected,
                    trending = trending,
                    popularMovies = popMovies,
                    popularTv = popTv,
                    topRated = topRated,
                    popularInIndia = india,
                    actionMovies = action,
                    sciFiMovies = sciFi,
                    comedyMovies = comedy,
                    documentaries = docs
                )
            }
        } catch (e: Exception) {
            // Fall back to Room cache if offline
            val cachedTrending = dao.observeByBucket("trending").first().map { it.toOttContent() }
            val cachedMovies = dao.observeByBucket("popular_movies").first().map { it.toOttContent() }
            val cachedTv = dao.observeByBucket("popular_tv").first().map { it.toOttContent() }
            val cachedTop = dao.observeByBucket("top_rated").first().map { it.toOttContent() }
            val cachedIndia = dao.observeByBucket("india").first().map { it.toOttContent() }
            if (cachedTrending.isNotEmpty() || cachedMovies.isNotEmpty()) {
                TmdbHomeSections(
                    status = TmdbStatus.Error("Showing cached catalog (offline)"),
                    trending = cachedTrending,
                    popularMovies = cachedMovies,
                    popularTv = cachedTv,
                    topRated = cachedTop,
                    popularInIndia = cachedIndia
                )
            } else {
                TmdbHomeSections(
                    status = TmdbStatus.Error(e.localizedMessage ?: "Unable to connect to TMDB")
                )
            }
        }
    }

    suspend fun search(query: String, languageCode: String = "en"): Result<List<OttContent>> =
        withContext(Dispatchers.IO) {
            val key = readApiKey()
            if (key.isBlank()) return@withContext Result.success(emptyList())
            val tmdbLang = if (languageCode == "hi") "hi-IN" else "en-US"
            runCatching {
                api.searchMulti(key, query, language = tmdbLang)
                    .results
                    .filter { it.mediaType != "person" }
                    .mapNotNull { it.toOttContent() }
            }
        }

    suspend fun fetchDetails(item: OttContent, languageCode: String = "en"): Result<TmdbEnrichedDetails> =
        withContext(Dispatchers.IO) {
            val key = readApiKey()
            val tmdbId = item.tmdbId ?: return@withContext Result.success(TmdbEnrichedDetails(item))
            if (key.isBlank()) return@withContext Result.success(TmdbEnrichedDetails(item))
            val tmdbLang = if (languageCode == "hi") "hi-IN" else "en-US"
            runCatching {
                val dto = if (item.mediaType == MediaKind.SERIES) {
                    api.getTvDetails(tmdbId, key, language = tmdbLang)
                } else {
                    api.getMovieDetails(tmdbId, key, language = tmdbLang)
                }
                val trailerKey = dto.videos?.results
                    ?.firstOrNull { it.site.equals("YouTube", true) && it.type.equals("Trailer", true) }
                    ?.key
                    ?: dto.videos?.results?.firstOrNull { it.site.equals("YouTube", true) }?.key
                val director = dto.credits?.crew
                    ?.firstOrNull { it.job.equals("Director", true) }
                    ?.name.orEmpty()
                val cast = dto.credits?.cast?.take(8)?.map { it.name }.orEmpty()
                val regionProviders = dto.watchProviders?.results?.get("IN")
                    ?: dto.watchProviders?.results?.get("US")
                val watchLink = regionProviders?.link ?: "https://www.themoviedb.org/${
                    if (item.mediaType == MediaKind.SERIES) "tv" else "movie"
                }/$tmdbId/watch"

                val offers = buildList {
                    regionProviders?.free?.forEach {
                        add(
                            ProviderOffer(
                                providerName = it.providerName,
                                logoUrl = it.logoPath?.let { p -> "$TMDB_IMAGE_LOGO$p" },
                                accessType = AccessType.FREE,
                                officialLink = watchLink
                            )
                        )
                    }
                    regionProviders?.flatrate?.forEach {
                        add(
                            ProviderOffer(
                                providerName = it.providerName,
                                logoUrl = it.logoPath?.let { p -> "$TMDB_IMAGE_LOGO$p" },
                                accessType = AccessType.SUBSCRIPTION,
                                officialLink = watchLink
                            )
                        )
                    }
                    regionProviders?.rent?.forEach {
                        add(
                            ProviderOffer(
                                providerName = it.providerName,
                                logoUrl = it.logoPath?.let { p -> "$TMDB_IMAGE_LOGO$p" },
                                accessType = AccessType.RENT,
                                officialLink = watchLink
                            )
                        )
                    }
                }.distinctBy { it.providerName }

                val enriched = item.copy(
                    title = dto.title ?: dto.name ?: item.title,
                    description = dto.overview?.ifBlank { item.description } ?: item.description,
                    posterUrl = dto.posterPath?.let { "$TMDB_IMAGE_POSTER$it" } ?: item.posterUrl,
                    backdropUrl = dto.backdropPath?.let { "$TMDB_IMAGE_BACKDROP$it" } ?: item.backdropUrl,
                    runtimeMinutes = dto.runtime ?: dto.episodeRunTime.firstOrNull() ?: item.runtimeMinutes,
                    releaseYear = parseYear(dto.releaseDate ?: dto.firstAirDate) ?: item.releaseYear,
                    rating = dto.voteAverage ?: item.rating,
                    ratingSource = "TMDB",
                    genres = dto.genres.map { it.name }.ifEmpty { item.genres },
                    cast = cast,
                    director = director,
                    trailerUrl = trailerKey?.let { "https://www.youtube.com/watch?v=$it" } ?: item.trailerUrl,
                    officialWatchUrl = watchLink,
                    language = dto.originalLanguage ?: item.language
                )

                val similar = dto.similar?.results
                    ?.mapNotNull { it.toOttContent(item.mediaType) }
                    ?.take(12)
                    .orEmpty()

                TmdbEnrichedDetails(
                    content = enriched,
                    providers = offers,
                    similar = similar
                )
            }
        }

    private suspend fun cacheBucket(bucket: String, items: List<OttContent>) {
        if (items.isEmpty()) return
        runCatching {
            dao.clearBucket(bucket)
            dao.insertAll(
                items.map {
                    CachedContentEntity(
                        id = "${bucket}_${it.id}",
                        bucket = bucket,
                        title = it.title,
                        description = it.description,
                        mediaType = it.mediaType.value,
                        posterUrl = it.posterUrl,
                        backdropUrl = it.backdropUrl,
                        streamUrl = it.streamUrl,
                        releaseYear = it.releaseYear,
                        rating = it.rating,
                        ratingSource = it.ratingSource,
                        accessType = it.accessType.value
                    )
                }
            )
        }
    }

    private fun TmdbItemDto.toOttContent(forcedKind: MediaKind? = null): OttContent? {
        val displayTitle = (title ?: name)?.trim().orEmpty()
        if (displayTitle.isEmpty()) return null
        val kind = forcedKind ?: when {
            mediaType.equals("tv", true) -> MediaKind.SERIES
            99 in genreIds -> MediaKind.DOCUMENTARY
            else -> MediaKind.MOVIE
        }
        return OttContent(
            id = "tmdb_${kind.value.lowercase()}_$id",
            title = displayTitle,
            description = overview?.ifBlank { "Explore full details, cast, and official streaming options." }
                ?: "Explore full details, cast, and official streaming options.",
            mediaType = kind,
            posterUrl = posterPath?.let { "$TMDB_IMAGE_POSTER$it" },
            backdropUrl = backdropPath?.let { "$TMDB_IMAGE_BACKDROP$it" },
            releaseYear = parseYear(releaseDate ?: firstAirDate) ?: 0,
            rating = voteAverage ?: 0.0,
            ratingSource = "TMDB",
            genres = genreIds.mapNotNull { TMDB_GENRE_NAMES[it] },
            language = originalLanguage ?: "en",
            accessType = AccessType.LINK_ONLY,
            rightsVerifiedFree = false,
            tmdbId = id,
            officialWatchUrl = "https://www.themoviedb.org/${
                if (kind == MediaKind.SERIES) "tv" else "movie"
            }/$id/watch",
            accentIndex = (id % 6).coerceAtLeast(0)
        )
    }

    private fun parseYear(date: String?): Int? =
        date?.take(4)?.toIntOrNull()

    companion object {
        private const val TMDB_IMAGE_POSTER = "https://image.tmdb.org/t/p/w500"
        private const val TMDB_IMAGE_BACKDROP = "https://image.tmdb.org/t/p/w1280"
        private const val TMDB_IMAGE_LOGO = "https://image.tmdb.org/t/p/w92"

        private val TMDB_GENRE_NAMES = mapOf(
            28 to "Action",
            12 to "Adventure",
            16 to "Animation",
            35 to "Comedy",
            80 to "Crime",
            99 to "Documentary",
            18 to "Drama",
            10751 to "Family",
            14 to "Fantasy",
            36 to "History",
            27 to "Horror",
            10402 to "Music",
            9648 to "Mystery",
            10749 to "Romance",
            878 to "Sci-Fi",
            53 to "Thriller",
            10752 to "War",
            37 to "Western"
        )
    }
}
