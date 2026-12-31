package com.example.data

object M3uParser {
    private val attrRegex = Regex("""([a-zA-Z0-9-]+)="([^"]*)"""")
    private val adultTokens = listOf("adult", "xxx", "18+", "nsfw", "porn", "erotic", "sex")

    fun parse(content: String, countryCode: String, maxChannels: Int = 180): List<Channel> {
        val result = ArrayList<Channel>(maxChannels)
        val seenUrls = HashSet<String>()
        val lines = content.lineSequence().iterator()

        var pendingName = ""
        var pendingLogo: String? = null
        var pendingGroup = "Entertainment"
        var pendingId = ""
        var hasExtInf = false

        while (lines.hasNext() && result.size < maxChannels) {
            val raw = lines.next().trim()
            if (raw.isEmpty()) continue

            if (raw.startsWith("#EXTINF", ignoreCase = true)) {
                hasExtInf = true
                val attrs = attrRegex.findAll(raw).associate {
                    it.groupValues[1].lowercase() to it.groupValues[2].trim()
                }
                pendingId = attrs["tvg-id"].orEmpty()
                pendingLogo = attrs["tvg-logo"]?.takeIf { it.startsWith("http") }
                pendingGroup = normalizeCategory(attrs["group-title"].orEmpty())

                val commaIdx = raw.lastIndexOf(',')
                val rawName = if (commaIdx >= 0 && commaIdx < raw.lastIndex) {
                    raw.substring(commaIdx + 1).trim()
                } else {
                    attrs["tvg-name"].orEmpty()
                }
                pendingName = cleanChannelName(rawName)
            } else if (!raw.startsWith("#") && hasExtInf) {
                hasExtInf = false
                val url = raw
                val validHttp = url.startsWith("https://", ignoreCase = true) ||
                    url.startsWith("http://", ignoreCase = true)
                val lowerMeta = "${pendingName.lowercase()} ${pendingGroup.lowercase()} ${pendingId.lowercase()}"
                val isAdult = adultTokens.any { lowerMeta.contains(it) }
                if (validHttp && !isAdult && pendingName.isNotBlank() && seenUrls.add(url)) {
                    val quality = extractQuality(pendingName, url)
                    val cleanId = if (pendingId.isNotBlank()) {
                        "${countryCode.lowercase()}_${pendingId.lowercase()}"
                    } else {
                        "${countryCode.lowercase()}_${url.hashCode().toUInt()}"
                    }
                    result.add(
                        Channel(
                            id = cleanId,
                            name = pendingName,
                            streamUrl = url,
                            logoUrl = pendingLogo,
                            countryCode = countryCode,
                            category = pendingGroup,
                            language = if (countryCode == "IN") inferIndianLanguage(pendingName) else "",
                            quality = quality,
                            isFeatured = false,
                            programTitle = "$pendingGroup Live Feed",
                            accentIndex = result.size % 6
                        )
                    )
                }
                pendingName = ""
                pendingLogo = null
                pendingGroup = "Entertainment"
                pendingId = ""
            }
        }
        return result
    }

    private fun cleanChannelName(raw: String): String {
        return raw
            .replace(Regex("""\([^)]*p\)|\[[^\]]*\]"""), "")
            .replace(Regex("""\s{2,}"""), " ")
            .trim()
            .ifBlank { "Live Channel" }
    }

    private fun extractQuality(name: String, url: String): String {
        val combined = "$name $url".lowercase()
        return when {
            combined.contains("1080") || combined.contains("fhd") -> "FHD"
            combined.contains("720") || combined.contains(" hd") -> "HD"
            combined.contains("4k") || combined.contains("uhd") -> "4K"
            else -> "HD"
        }
    }

    fun normalizeCategory(raw: String): String {
        val first = raw.split(";", ",").firstOrNull()?.trim().orEmpty().lowercase()
        return when {
            first.contains("news") -> "News"
            first.contains("sport") || first.contains("cricket") -> "Sports"
            first.contains("movie") || first.contains("cinema") || first.contains("film") -> "Movies"
            first.contains("music") -> "Music"
            first.contains("kid") || first.contains("anim") || first.contains("cartoon") -> "Kids"
            first.contains("business") || first.contains("financ") -> "Business"
            first.contains("doc") || first.contains("educ") || first.contains("cultur") ||
                first.contains("travel") || first.contains("science") -> "Culture"
            first.contains("entertain") || first.contains("general") || first.contains("series") ||
                first.contains("comedy") || first.contains("life") -> "Entertainment"
            first.isBlank() -> "Entertainment"
            else -> "Entertainment"
        }
    }

    private fun inferIndianLanguage(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("tamil") || lower.contains("sun ") -> "Tamil"
            lower.contains("telugu") || lower.contains("tv9 telugu") -> "Telugu"
            lower.contains("malayalam") || lower.contains("asianet") -> "Malayalam"
            lower.contains("kannada") -> "Kannada"
            lower.contains("bengali") || lower.contains("bangla") -> "Bengali"
            lower.contains("marathi") -> "Marathi"
            lower.contains("punjabi") -> "Punjabi"
            lower.contains("gujarati") -> "Gujarati"
            lower.contains("hindi") || lower.contains("aaj") || lower.contains("bharat") ||
                lower.contains("zee") || lower.contains("ndtv india") -> "Hindi"
            lower.contains("india today") || lower.contains("wion") || lower.contains("cnbc") -> "English"
            else -> "India"
        }
    }
}
