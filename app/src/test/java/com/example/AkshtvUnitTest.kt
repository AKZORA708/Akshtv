package com.example

import com.example.data.M3uParser
import com.example.data.repository.FreeEntertainmentCatalog
import com.example.data.repository.OttDirectoryDefaults
import com.example.domain.model.AccessType
import com.example.domain.model.MediaKind
import com.example.domain.model.MovieItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AkshtvUnitTest {

    @Test
    fun accessType_safeParseHandlesUnknownValues() {
        assertEquals(AccessType.FREE, AccessType.safeParse("free"))
        assertEquals(AccessType.SUBSCRIPTION, AccessType.safeParse("SUBSCRIPTION"))
        assertEquals(AccessType.RENT, AccessType.safeParse("Rent"))
        assertEquals(AccessType.LINK_ONLY, AccessType.safeParse("UNKNOWN_TIER"))
        assertEquals(AccessType.LINK_ONLY, AccessType.safeParse(null))
    }

    @Test
    fun mediaKind_safeParseHandlesUnknownValues() {
        assertEquals(MediaKind.SERIES, MediaKind.safeParse("series"))
        assertEquals(MediaKind.LIVE, MediaKind.safeParse("LIVE"))
        assertEquals(MediaKind.DOCUMENTARY, MediaKind.safeParse("documentary"))
        assertEquals(MediaKind.MOVIE, MediaKind.safeParse("invalid"))
    }

    @Test
    fun freeCatalog_allItemsAreVerifiedFreeWithHttpsStreams() {
        assertTrue(FreeEntertainmentCatalog.allFreeContent.isNotEmpty())
        FreeEntertainmentCatalog.allFreeContent.forEach { item ->
            assertEquals(AccessType.FREE, item.accessType)
            assertTrue("Expected rightsVerifiedFree on ${item.id}", item.rightsVerifiedFree)
            assertTrue("Expected https stream on ${item.id}", item.streamUrl?.startsWith("https://") == true)
        }
    }

    @Test
    fun movieItem_doesNotMarkFreeWithoutStreamUrl() {
        val noStream = MovieItem(id = "m1", title = "Link Only Film", accessType = "FREE", streamUrl = null)
        assertFalse(noStream.toOttContent().rightsVerifiedFree)

        val withStream = MovieItem(
            id = "m2",
            title = "Open Movie",
            accessType = "FREE",
            streamUrl = "https://example.org/open.mp4"
        )
        assertTrue(withStream.toOttContent().rightsVerifiedFree)
    }

    @Test
    fun ottDirectory_containsSafeOfficialHttpsUrlsOnly() {
        assertTrue(OttDirectoryDefaults.providers.size >= 8)
        OttDirectoryDefaults.providers.forEach { provider ->
            assertTrue(OttDirectoryDefaults.isSafeHttpUrl(provider.officialWebsite))
            assertTrue(provider.officialWebsite.startsWith("https://"))
        }
        assertFalse(OttDirectoryDefaults.isSafeHttpUrl("javascript:alert(1)"))
        assertFalse(OttDirectoryDefaults.isSafeHttpUrl("file:///etc/passwd"))
    }

    @Test
    fun m3uParser_extractsValidHlsEntry() {
        val sample = """
            #EXTM3U
            #EXTINF:-1 tvg-id="ddnews" group-title="News",DD News
            https://hls.media.nic.in/ddnews/index.m3u8
        """.trimIndent()
        val parsed = M3uParser.parse(sample, "IN")
        assertEquals(1, parsed.size)
        assertEquals("DD News", parsed.first().name)
        assertEquals("News", parsed.first().category)
    }
}
