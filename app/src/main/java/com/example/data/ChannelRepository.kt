package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit

class ChannelRepository {
    private val client = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val cache = ConcurrentHashMap<String, List<Channel>>()

    suspend fun loadChannels(countryCode: String, forceRefresh: Boolean = false): Pair<List<Channel>, FeedSyncState> {
        val code = countryCode.uppercase()
        val curated = CuratedChannels.forCountry(code)

        if (!forceRefresh) {
            cache[code]?.let { cached ->
                return cached to FeedSyncState.Synced(cached.size, code)
            }
        }

        val country = ChannelCatalogDefaults.countries.firstOrNull { it.code == code }
        val playlistUrl = country?.playlistUrl

        if (playlistUrl == null) {
            val all = CuratedChannels.starterChannels
            cache[code] = all
            return all to FeedSyncState.Synced(all.size, code)
        }

        return withContext(Dispatchers.IO) {
            try {
                val request = Request.Builder()
                    .url(playlistUrl)
                    .header("User-Agent", "AkshxTV/1.0 (Android)")
                    .build()
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        val fallback = if (curated.isNotEmpty()) curated else CuratedChannels.starterChannels
                        return@withContext fallback to FeedSyncState.Fallback("HTTP ${response.code}")
                    }
                    val body = response.body?.string().orEmpty()
                    val parsed = M3uParser.parse(body, code, maxChannels = 160)
                    val merged = mergeUnique(curated, parsed)
                    if (merged.isNotEmpty()) {
                        cache[code] = merged
                        merged to FeedSyncState.Synced(merged.size, code)
                    } else {
                        val fallback = if (curated.isNotEmpty()) curated else CuratedChannels.starterChannels
                        fallback to FeedSyncState.Fallback("Empty playlist")
                    }
                }
            } catch (e: Exception) {
                val fallback = if (curated.isNotEmpty()) curated else CuratedChannels.starterChannels
                fallback to FeedSyncState.Fallback(e.localizedMessage ?: "Offline")
            }
        }
    }

    private fun mergeUnique(curated: List<Channel>, remote: List<Channel>): List<Channel> {
        val seenNames = HashSet<String>()
        val seenUrls = HashSet<String>()
        val merged = ArrayList<Channel>(curated.size + remote.size)
        for (ch in curated + remote) {
            val normName = ch.name.lowercase().trim()
            if (seenUrls.add(ch.streamUrl) && seenNames.add(normName)) {
                merged.add(ch)
            }
        }
        return merged
    }
}
