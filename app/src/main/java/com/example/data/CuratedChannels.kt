package com.example.data

object CuratedChannels {
    val starterChannels: List<Channel> = listOf(
        // Featured India (IN) free-to-air / public streams
        Channel(
            id = "in_dd_news",
            name = "DD News",
            streamUrl = "https://hls.media.nic.in/ddnews/index.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/e/e1/DD_News_logo.svg/256px-DD_News_logo.svg.png",
            countryCode = "IN",
            category = "News",
            language = "Hindi • English",
            quality = "FHD",
            isFeatured = true,
            programTitle = "National Headline Live",
            accentIndex = 0
        ),
        Channel(
            id = "in_wion",
            name = "WION World News",
            streamUrl = "https://d7x8z4yuq42qn.cloudfront.net/index_7.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/26/WION_Logo.svg/256px-WION_Logo.svg.png",
            countryCode = "IN",
            category = "News",
            language = "English",
            quality = "HD",
            isFeatured = true,
            programTitle = "Gravitas Global Desk",
            accentIndex = 1
        ),
        Channel(
            id = "in_ndtv_24x7",
            name = "NDTV 24x7",
            streamUrl = "https://ndtv24x7elemarchana.akamaized.net/hls/live/2003678/ndtv24x7/master.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/c/c5/NDTV_logo.svg/256px-NDTV_logo.svg.png",
            countryCode = "IN",
            category = "News",
            language = "English",
            quality = "HD",
            isFeatured = true,
            programTitle = "India Prime Bulletin",
            accentIndex = 2
        ),
        Channel(
            id = "in_india_today",
            name = "India Today",
            streamUrl = "https://indiatodaylive.akamaized.net/hls/live/2014320/indiatoday/indiatodaylive/playlist.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/0/00/India_Today_logo.svg/256px-India_Today_logo.svg.png",
            countryCode = "IN",
            category = "News",
            language = "English",
            quality = "HD",
            isFeatured = true,
            programTitle = "Newsroom Live IN",
            accentIndex = 3
        ),
        Channel(
            id = "in_aaj_tak",
            name = "Aaj Tak",
            streamUrl = "https://aajtaklive-amd.akamaized.net/hls/live/2014416/aajtak/aajtaklive/live_720p/chunks.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/commons/thumb/2/28/Aaj_tak_logo.png/256px-Aaj_tak_logo.png",
            countryCode = "IN",
            category = "News",
            language = "Hindi",
            quality = "HD",
            isFeatured = true,
            programTitle = "Sabse Tez Live",
            accentIndex = 4
        ),
        Channel(
            id = "in_9xm",
            name = "9XM Music",
            streamUrl = "https://d35j504z0x2vu2.cloudfront.net/v1/master/0bc8e8376bd8417a1b6761138aa41c26c7309312/9xm/master.m3u8",
            logoUrl = null,
            countryCode = "IN",
            category = "Music",
            language = "Hindi",
            quality = "HD",
            isFeatured = false,
            programTitle = "Bollywood Beats Nonstop",
            accentIndex = 5
        ),
        Channel(
            id = "in_b4u_movies",
            name = "B4U Movies",
            streamUrl = "https://cdnb4u.wiseplayout.com/B4U_Movies/master.m3u8",
            logoUrl = null,
            countryCode = "IN",
            category = "Movies",
            language = "Hindi",
            quality = "HD",
            isFeatured = false,
            programTitle = "Classic Cinema Showcase",
            accentIndex = 0
        ),
        Channel(
            id = "in_b4u_music",
            name = "B4U Music",
            streamUrl = "https://cdnb4u.wiseplayout.com/B4U_Music/master.m3u8",
            logoUrl = null,
            countryCode = "IN",
            category = "Music",
            language = "Hindi",
            quality = "HD",
            isFeatured = false,
            programTitle = "Chartbusters Live",
            accentIndex = 2
        ),
        // High-reliability global / cross-region live HLS feeds
        Channel(
            id = "gl_redbull",
            name = "Red Bull TV",
            streamUrl = "https://rbmn-live.akamaized.net/hls/live/590964/BoRB-AT/master.m3u8",
            logoUrl = "https://upload.wikimedia.org/wikipedia/en/thumb/f/f5/RedBullEnergyDrink.svg/256px-RedBullEnergyDrink.svg.png",
            countryCode = "GL",
            category = "Sports",
            language = "Global",
            quality = "FHD",
            isFeatured = true,
            programTitle = "Extreme Sports Live",
            accentIndex = 4
        ),
        Channel(
            id = "gl_aljazeera",
            name = "Al Jazeera English",
            streamUrl = "https://live-hls-web-aje.getaj.net/AJE/01.m3u8",
            logoUrl = null,
            countryCode = "GL",
            category = "News",
            language = "English",
            quality = "FHD",
            isFeatured = true,
            programTitle = "World Desk 24/7",
            accentIndex = 0
        ),
        Channel(
            id = "gl_dw",
            name = "DW News",
            streamUrl = "https://dwamdstream102.akamaized.net/hls/live/2015525/dwstream102/index.m3u8",
            logoUrl = null,
            countryCode = "GL",
            category = "Culture",
            language = "English",
            quality = "HD",
            isFeatured = false,
            programTitle = "Global Science & World",
            accentIndex = 1
        ),
        Channel(
            id = "us_abc_news",
            name = "ABC News Live",
            streamUrl = "https://content.uplynk.com/channel/3324f2467c414329b3b0cc5cd987b6be.m3u8",
            logoUrl = null,
            countryCode = "US",
            category = "News",
            language = "English",
            quality = "HD",
            isFeatured = true,
            programTitle = "America Live Coverage",
            accentIndex = 2
        ),
        Channel(
            id = "us_bloomberg",
            name = "Bloomberg TV",
            streamUrl = "https://bloomberg.com/media-manifest/streams/us.m3u8",
            logoUrl = null,
            countryCode = "US",
            category = "Business",
            language = "English",
            quality = "FHD",
            isFeatured = false,
            programTitle = "Global Markets Live",
            accentIndex = 3
        ),
        Channel(
            id = "gb_france24",
            name = "France 24 English",
            streamUrl = "https://static.france24.com/live/F24_EN_LO_HLS/live_web.m3u8",
            logoUrl = null,
            countryCode = "GB",
            category = "News",
            language = "English",
            quality = "HD",
            isFeatured = true,
            programTitle = "Europe Live Edition",
            accentIndex = 5
        ),
        Channel(
            id = "jp_nhk",
            name = "NHK World Japan",
            streamUrl = "https://nhkwlive-ojp.akamaized.net/hls/live/2003459/nhkwlive-ojp-en/index.m3u8",
            logoUrl = null,
            countryCode = "JP",
            category = "Culture",
            language = "English • JP",
            quality = "FHD",
            isFeatured = true,
            programTitle = "Tokyo Insight Live",
            accentIndex = 1
        ),
        Channel(
            id = "kr_arirang",
            name = "Arirang TV",
            streamUrl = "https://amdlive-ch01-ctnd-com.akamaized.net/arirang_1ch/smil:arirang_1ch.smil/playlist.m3u8",
            logoUrl = null,
            countryCode = "KR",
            category = "Entertainment",
            language = "English • KR",
            quality = "HD",
            isFeatured = true,
            programTitle = "K-Culture & Music",
            accentIndex = 4
        )
    )

    fun forCountry(code: String): List<Channel> {
        return when (code.uppercase()) {
            "GL" -> starterChannels
            else -> starterChannels.filter { it.countryCode.equals(code, ignoreCase = true) }
        }
    }
}
