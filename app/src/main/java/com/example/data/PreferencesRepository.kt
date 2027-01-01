package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.akshxDataStore: DataStore<Preferences> by preferencesDataStore(name = "akshxtv_prefs")

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val FAVORITE_IDS = stringSetPreferencesKey("favorite_ids")
        val RECENT_IDS = stringPreferencesKey("recent_ids_csv")
        val SELECTED_COUNTRY = stringPreferencesKey("selected_country")
        val CUSTOM_CHANNELS = stringPreferencesKey("custom_channels_json")
        val FX_PRESET = stringPreferencesKey("fx_preset")
        val FX_FROST = floatPreferencesKey("fx_frost")
        val FX_GLOW = floatPreferencesKey("fx_glow")
        val FX_SHIMMER = booleanPreferencesKey("fx_shimmer")
        val FX_PARTICLES = booleanPreferencesKey("fx_particles")
        val FX_VIGNETTE = booleanPreferencesKey("fx_vignette")
        val FX_AUTOPLAY = booleanPreferencesKey("fx_autoplay")
        val FX_DATA_SAVER = booleanPreferencesKey("fx_data_saver")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
    }

    val hasCompletedOnboarding: Flow<Boolean> = context.akshxDataStore.data.map { prefs ->
        prefs[Keys.ONBOARDING_DONE] ?: false
    }

    val preferredLanguage: Flow<String> = context.akshxDataStore.data.map { prefs ->
        prefs[Keys.PREFERRED_LANGUAGE] ?: "en"
    }

    val favoriteIds: Flow<Set<String>> = context.akshxDataStore.data.map { prefs ->
        prefs[Keys.FAVORITE_IDS] ?: setOf("in_dd_news", "in_wion", "gl_redbull")
    }

    val recentIds: Flow<List<String>> = context.akshxDataStore.data.map { prefs ->
        prefs[Keys.RECENT_IDS]?.split(",")?.filter { it.isNotBlank() } ?: emptyList()
    }

    val selectedCountry: Flow<String> = context.akshxDataStore.data.map { prefs ->
        prefs[Keys.SELECTED_COUNTRY] ?: "IN"
    }

    val customChannels: Flow<List<Channel>> = context.akshxDataStore.data.map { prefs ->
        decodeCustomChannels(prefs[Keys.CUSTOM_CHANNELS].orEmpty())
    }

    val fxSettings: Flow<GlassFxSettings> = context.akshxDataStore.data.map { prefs ->
        val presetId = prefs[Keys.FX_PRESET]
        val preset = GlassFxPreset.entries.firstOrNull { it.id == presetId } ?: GlassFxPreset.AURORA
        GlassFxSettings(
            preset = preset,
            frostOpacity = prefs[Keys.FX_FROST] ?: 0.62f,
            glowIntensity = prefs[Keys.FX_GLOW] ?: 0.80f,
            prismShimmer = prefs[Keys.FX_SHIMMER] ?: true,
            floatingParticles = prefs[Keys.FX_PARTICLES] ?: true,
            cinemaVignette = prefs[Keys.FX_VIGNETTE] ?: true,
            autoPlayOnSelect = prefs[Keys.FX_AUTOPLAY] ?: true,
            compactDataMode = prefs[Keys.FX_DATA_SAVER] ?: false
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean = true) {
        context.akshxDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = completed
        }
    }

    suspend fun setPreferredLanguage(code: String) {
        context.akshxDataStore.edit { prefs ->
            prefs[Keys.PREFERRED_LANGUAGE] = code
        }
    }

    suspend fun toggleFavorite(channelId: String) {
        context.akshxDataStore.edit { prefs ->
            val current = (prefs[Keys.FAVORITE_IDS] ?: setOf("in_dd_news", "in_wion", "gl_redbull")).toMutableSet()
            if (!current.add(channelId)) current.remove(channelId)
            prefs[Keys.FAVORITE_IDS] = current
        }
    }

    suspend fun recordRecent(channelId: String) {
        context.akshxDataStore.edit { prefs ->
            val current = prefs[Keys.RECENT_IDS]?.split(",")?.filter { it.isNotBlank() }?.toMutableList()
                ?: mutableListOf()
            current.remove(channelId)
            current.add(0, channelId)
            prefs[Keys.RECENT_IDS] = current.take(12).joinToString(",")
        }
    }

    suspend fun setSelectedCountry(code: String) {
        context.akshxDataStore.edit { prefs ->
            prefs[Keys.SELECTED_COUNTRY] = code.uppercase()
        }
    }

    suspend fun addCustomChannel(channel: Channel) {
        context.akshxDataStore.edit { prefs ->
            val list = decodeCustomChannels(prefs[Keys.CUSTOM_CHANNELS].orEmpty()).toMutableList()
            list.removeAll { it.streamUrl == channel.streamUrl }
            list.add(0, channel)
            prefs[Keys.CUSTOM_CHANNELS] = encodeCustomChannels(list)
        }
    }

    suspend fun removeCustomChannel(channelId: String) {
        context.akshxDataStore.edit { prefs ->
            val list = decodeCustomChannels(prefs[Keys.CUSTOM_CHANNELS].orEmpty())
                .filterNot { it.id == channelId }
            prefs[Keys.CUSTOM_CHANNELS] = encodeCustomChannels(list)
        }
    }

    suspend fun updateFxSettings(settings: GlassFxSettings) {
        context.akshxDataStore.edit { prefs ->
            prefs[Keys.FX_PRESET] = settings.preset.id
            prefs[Keys.FX_FROST] = settings.frostOpacity
            prefs[Keys.FX_GLOW] = settings.glowIntensity
            prefs[Keys.FX_SHIMMER] = settings.prismShimmer
            prefs[Keys.FX_PARTICLES] = settings.floatingParticles
            prefs[Keys.FX_VIGNETTE] = settings.cinemaVignette
            prefs[Keys.FX_AUTOPLAY] = settings.autoPlayOnSelect
            prefs[Keys.FX_DATA_SAVER] = settings.compactDataMode
        }
    }

    private fun encodeCustomChannels(channels: List<Channel>): String {
        val arr = JSONArray()
        for (ch in channels) {
            arr.put(
                JSONObject().apply {
                    put("id", ch.id)
                    put("name", ch.name)
                    put("url", ch.streamUrl)
                    put("category", ch.category)
                    put("country", ch.countryCode)
                    put("accent", ch.accentIndex)
                }
            )
        }
        return arr.toString()
    }

    private fun decodeCustomChannels(json: String): List<Channel> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(json)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                Channel(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    streamUrl = obj.getString("url"),
                    category = obj.optString("category", "Entertainment"),
                    countryCode = obj.optString("country", "IN"),
                    quality = "HD",
                    isCustom = true,
                    programTitle = "Custom Live Stream",
                    accentIndex = obj.optInt("accent", i % 6)
                )
            }
        }.getOrDefault(emptyList())
    }
}
