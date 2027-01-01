package com.example.data.repository

import com.example.domain.model.AccessType
import com.example.domain.model.MediaKind
import com.example.domain.model.OttContent

/**
 * Strictly rights-validated, legal free content:
 * 1. Creative Commons open movies produced by the Blender Foundation.
 * 2. Official free-to-air public news HLS broadcasts.
 * Never add pirated, scraped, DRM-bypassed, or unauthorized movie streams here.
 */
object FreeEntertainmentCatalog {
    val openMovies: List<OttContent> = listOf(
        OttContent(
            id = "open_big_buck_bunny",
            title = "Big Buck Bunny",
            description = "A giant, kind-hearted rabbit faces off against three mischievous rodents in this beloved Creative Commons animated short film by the Blender Foundation.",
            mediaType = MediaKind.MOVIE,
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/Big_buck_bunny_poster_big.jpg/480px-Big_buck_bunny_poster_big.jpg",
            backdropUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/70/Big.Buck.Bunny.-.Opening.Screen.png/1280px-Big.Buck.Bunny.-.Opening.Screen.png",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
            releaseYear = 2008,
            runtimeMinutes = 10,
            rating = 7.4,
            ratingSource = "Open Movie • CC BY 3.0",
            genres = listOf("Animation", "Comedy", "Family"),
            director = "Sacha Goedegebure",
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "Blender Open Movie",
            officialWatchUrl = "https://peach.blender.org/",
            featured = true,
            accentIndex = 0
        ),
        OttContent(
            id = "open_sintel",
            title = "Sintel",
            description = "A lonely young woman journeys across harsh lands in search of her beloved pet dragon in this stunning open-source fantasy short.",
            mediaType = MediaKind.MOVIE,
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/8f/Sintel_poster.jpg/480px-Sintel_poster.jpg",
            backdropUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/dc/Sintel_movie_poster_horizontal.jpg/1280px-Sintel_movie_poster_horizontal.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
            releaseYear = 2010,
            runtimeMinutes = 15,
            rating = 7.8,
            ratingSource = "Open Movie • CC BY 3.0",
            genres = listOf("Animation", "Fantasy", "Adventure"),
            director = "Colin Levy",
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "Blender Open Movie",
            officialWatchUrl = "https://durian.blender.org/",
            featured = true,
            accentIndex = 1
        ),
        OttContent(
            id = "open_tears_of_steel",
            title = "Tears of Steel",
            description = "In a futuristic Amsterdam, warriors and scientists gather at the Oude Kerk to rescue the world from destructive robots.",
            mediaType = MediaKind.MOVIE,
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/7/70/Tos-poster.png/480px-Tos-poster.png",
            backdropUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/d/d3/Tears_of_Steel_shot_01.jpg/1280px-Tears_of_Steel_shot_01.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
            releaseYear = 2012,
            runtimeMinutes = 12,
            rating = 7.2,
            ratingSource = "Open Movie • CC BY 3.0",
            genres = listOf("Sci-Fi", "Action"),
            director = "Ian Hubert",
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "Blender Open Movie",
            officialWatchUrl = "https://mango.blender.org/",
            featured = false,
            accentIndex = 2
        ),
        OttContent(
            id = "open_elephants_dream",
            title = "Elephants Dream",
            description = "Two companions explore the bizarre, shifting corridors of a surreal mechanical world in the world's first open movie.",
            mediaType = MediaKind.MOVIE,
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/90/Elephants_Dream_s1_proog.jpg/480px-Elephants_Dream_s1_proog.jpg",
            backdropUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/9/90/Elephants_Dream_s1_proog.jpg/1280px-Elephants_Dream_s1_proog.jpg",
            streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
            releaseYear = 2006,
            runtimeMinutes = 11,
            rating = 6.9,
            ratingSource = "Open Movie • CC BY 2.5",
            genres = listOf("Animation", "Sci-Fi", "Drama"),
            director = "Bassam Kurdali",
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "Blender Open Movie",
            officialWatchUrl = "https://orange.blender.org/",
            featured = false,
            accentIndex = 3
        )
    )

    val liveFreeNews: List<OttContent> = listOf(
        OttContent(
            id = "live_dd_news",
            title = "DD News Live",
            description = "India's official public broadcaster providing 24/7 national headlines, policy debates, and Hindi/English bulletins.",
            mediaType = MediaKind.LIVE,
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e1/DD_News_logo.svg/512px-DD_News_logo.svg.png",
            streamUrl = "https://hls.media.nic.in/ddnews/index.m3u8",
            releaseYear = 2025,
            ratingSource = "Public Broadcaster",
            genres = listOf("News", "India", "Live"),
            language = "hi",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "Prasar Bharati",
            officialWatchUrl = "https://ddnews.gov.in/",
            accentIndex = 0
        ),
        OttContent(
            id = "live_wion",
            title = "WION World News",
            description = "International news and geopolitical coverage from India's global English news network.",
            mediaType = MediaKind.LIVE,
            posterUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/26/WION_Logo.svg/512px-WION_Logo.svg.png",
            streamUrl = "https://d7x8z4yuq42qn.cloudfront.net/index_7.m3u8",
            releaseYear = 2025,
            ratingSource = "Free Broadcast",
            genres = listOf("News", "World", "Live"),
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "WION",
            officialWatchUrl = "https://www.wionews.com/",
            accentIndex = 1
        ),
        OttContent(
            id = "live_dw_news",
            title = "DW News English",
            description = "Live global journalism, science documentaries, and European news from Deutsche Welle.",
            mediaType = MediaKind.LIVE,
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            releaseYear = 2025,
            ratingSource = "Public Broadcaster",
            genres = listOf("News", "Documentary", "Live"),
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "Deutsche Welle",
            officialWatchUrl = "https://www.dw.com/",
            accentIndex = 2
        ),
        OttContent(
            id = "live_nhk_world",
            title = "NHK World Japan",
            description = "Japanese culture, technology, and Asia-Pacific live news broadcast by NHK.",
            mediaType = MediaKind.LIVE,
            streamUrl = "https://nhkwlive-ojp.akamaized.net/hls/live/2003459/nhkwlive-ojp-en/index.m3u8",
            releaseYear = 2025,
            ratingSource = "Public Broadcaster",
            genres = listOf("News", "Culture", "Live"),
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "NHK World",
            officialWatchUrl = "https://www3.nhk.or.jp/nhkworld/",
            accentIndex = 3
        ),
        OttContent(
            id = "live_france24",
            title = "France 24 English",
            description = "24/7 international news, business, and global affairs live from Paris.",
            mediaType = MediaKind.LIVE,
            streamUrl = "https://static.france24.com/live/F24_EN_LO_HLS/live_web.m3u8",
            releaseYear = 2025,
            ratingSource = "Public Broadcaster",
            genres = listOf("News", "World", "Live"),
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "France 24",
            officialWatchUrl = "https://www.france24.com/en/",
            accentIndex = 4
        ),
        OttContent(
            id = "live_aljazeera",
            title = "Al Jazeera English",
            description = "Round-the-clock global news desk and award-winning investigative reporting.",
            mediaType = MediaKind.LIVE,
            streamUrl = "https://live-hls-web-aje.getaj.net/AJE/01.m3u8",
            releaseYear = 2025,
            ratingSource = "Free Broadcast",
            genres = listOf("News", "World", "Live"),
            language = "en",
            accessType = AccessType.FREE,
            rightsVerifiedFree = true,
            providerName = "Al Jazeera",
            officialWatchUrl = "https://www.aljazeera.com/",
            accentIndex = 5
        )
    )

    val allFreeContent: List<OttContent> = openMovies + liveFreeNews

    fun findById(id: String): OttContent? = allFreeContent.firstOrNull { it.id == id }
}
