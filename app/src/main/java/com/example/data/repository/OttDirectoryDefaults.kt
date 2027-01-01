package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.domain.model.StreamingProvider

object OttDirectoryDefaults {
    val providers: List<StreamingProvider> = listOf(
        StreamingProvider(
            id = "jiohotstar",
            name = "JioHotstar",
            tagline = "Live cricket, Bollywood, HBO & Star originals",
            officialWebsite = "https://www.hotstar.com/in",
            androidPackage = "in.startv.hotstar",
            accessSummary = "Free + Subscription",
            accentHex = 0xFF2563EB,
            supportsFreeTier = true,
            region = "IN"
        ),
        StreamingProvider(
            id = "netflix",
            name = "Netflix",
            tagline = "Global series, films, anime & documentaries",
            officialWebsite = "https://www.netflix.com/in/",
            androidPackage = "com.netflix.mediaclient",
            accessSummary = "Subscription",
            accentHex = 0xFFE50914,
            supportsFreeTier = false,
            region = "Global"
        ),
        StreamingProvider(
            id = "prime_video",
            name = "Amazon Prime Video",
            tagline = "Blockbusters, Indian originals & rentals",
            officialWebsite = "https://www.primevideo.com/",
            androidPackage = "com.amazon.avod.thirdpartyclient",
            accessSummary = "Subscription + Rent",
            accentHex = 0xFF00A8E1,
            supportsFreeTier = false,
            region = "Global"
        ),
        StreamingProvider(
            id = "sonyliv",
            name = "SonyLIV",
            tagline = "Live sports, Sony originals & acclaimed dramas",
            officialWebsite = "https://www.sonyliv.com/",
            androidPackage = "com.sonyliv",
            accessSummary = "Free + Subscription",
            accentHex = 0xFFF59E0B,
            supportsFreeTier = true,
            region = "IN"
        ),
        StreamingProvider(
            id = "zee5",
            name = "ZEE5",
            tagline = "Regional Indian cinema, TV shows & news",
            officialWebsite = "https://www.zee5.com/",
            androidPackage = "com.graymatrix.did",
            accessSummary = "Free + Subscription",
            accentHex = 0xFF8B5CF6,
            supportsFreeTier = true,
            region = "IN"
        ),
        StreamingProvider(
            id = "apple_tv",
            name = "Apple TV",
            tagline = "Award-winning Apple Originals in 4K HDR",
            officialWebsite = "https://tv.apple.com/in",
            androidPackage = "com.apple.atve.androidtv.appletv",
            accessSummary = "Subscription + Rent",
            accentHex = 0xFF94A3B8,
            supportsFreeTier = false,
            region = "Global"
        ),
        StreamingProvider(
            id = "youtube",
            name = "YouTube",
            tagline = "Creators, official trailers, music & free movies",
            officialWebsite = "https://www.youtube.com/",
            androidPackage = "com.google.android.youtube",
            accessSummary = "Free + Premium",
            accentHex = 0xFFFF0033,
            supportsFreeTier = true,
            region = "Global"
        ),
        StreamingProvider(
            id = "mx_player",
            name = "MX Player",
            tagline = "Free ad-supported movies, web series & shows",
            officialWebsite = "https://www.mxplayer.in/",
            androidPackage = "com.mxtech.videoplayer.ad",
            accessSummary = "Free (Ad-Supported)",
            accentHex = 0xFF22D3EE,
            supportsFreeTier = true,
            region = "IN"
        )
    )

    fun openOfficialPlatform(
        context: Context,
        provider: StreamingProvider,
        deepLinkUrl: String? = null
    ) {
        val pm = context.packageManager
        val launchIntent = pm.getLaunchIntentForPackage(provider.androidPackage)
        if (launchIntent != null && deepLinkUrl.isNullOrBlank()) {
            launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            runCatching { context.startActivity(launchIntent) }
                .onFailure { openSafeHttpsUrl(context, provider.officialWebsite) }
            return
        }
        val target = deepLinkUrl?.takeIf { isSafeHttpUrl(it) } ?: provider.officialWebsite
        openSafeHttpsUrl(context, target)
    }

    fun openSafeHttpsUrl(context: Context, url: String) {
        if (!isSafeHttpUrl(url)) {
            Toast.makeText(context, "Invalid link blocked for security.", Toast.LENGTH_SHORT).show()
            return
        }
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }.onFailure {
            Toast.makeText(context, "No app available to open this link.", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareContent(context: Context, title: String, url: String?) {
        val shareText = buildString {
            append("Check out \"$title\" on AKSHTV — One App. Endless Entertainment.")
            if (!url.isNullOrBlank() && isSafeHttpUrl(url)) {
                append("\n")
                append(url)
            }
        }
        runCatching {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareText)
            }
            context.startActivity(Intent.createChooser(intent, "Share via").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    fun isSafeHttpUrl(url: String): Boolean {
        val lower = url.trim().lowercase()
        return lower.startsWith("https://") || lower.startsWith("http://")
    }
}
