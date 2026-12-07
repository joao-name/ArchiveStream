package com.archivestream.tv.domain.model

import com.archivestream.tv.ui.screens.player.shouldShowUpNextCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class V350FeaturesTest {

    @Test
    fun `mediaFilterCriteria generates sanitized Solr clauses for collection subject language creator and year`() {
        val criteria = MediaFilterCriteria(
            yearRange = YearRange(1980, 1999),
            collection = "classic_cartoons",
            subject = "anime (90s)",
            language = "Portuguese",
            creator = "Toei:Animation",
            mediaKind = MediaKind.VIDEO
        )
        assertTrue(criteria.isActive)
        val clauses = criteria.toSolrClauses(includeCollection = true)
        assertEquals(
            listOf(
                "year:[1980 TO 1999]",
                "collection:(classic_cartoons)",
                "subject:(anime 90s)",
                "language:(Portuguese)",
                "creator:(Toei Animation)"
            ),
            clauses
        )

        val withoutCollection = criteria.toSolrClauses(includeCollection = false)
        assertFalse(withoutCollection.any { it.startsWith("collection:") })
    }

    @Test
    fun `sortHomeRailsByOrder respects custom order ignores stale keys and appends new rails`() {
        val rails = listOf("curated_a", "curated_b", "curated_c", "rss_1")
        val saved = listOf("rss_1", "stale_deleted", "curated_c")
        val sorted = sortHomeRailsByOrder(rails, saved) { it }
        assertEquals(listOf("rss_1", "curated_c", "curated_a", "curated_b"), sorted)
    }

    @Test
    fun `shouldShowUpNextCard activates only during last 15 seconds when next video exists and not dismissed`() {
        assertFalse(
            shouldShowUpNextCard(
                isAudioMode = false,
                hasError = false,
                hasNextVideo = true,
                dismissed = false,
                durationMs = 120_000L,
                positionMs = 90_000L
            )
        )
        assertTrue(
            shouldShowUpNextCard(
                isAudioMode = false,
                hasError = false,
                hasNextVideo = true,
                dismissed = false,
                durationMs = 120_000L,
                positionMs = 110_000L
            )
        )
        assertFalse(
            shouldShowUpNextCard(
                isAudioMode = false,
                hasError = false,
                hasNextVideo = true,
                dismissed = true,
                durationMs = 120_000L,
                positionMs = 110_000L
            )
        )
        assertFalse(
            shouldShowUpNextCard(
                isAudioMode = false,
                hasError = false,
                hasNextVideo = false,
                dismissed = false,
                durationMs = 120_000L,
                positionMs = 110_000L
            )
        )
    }

    @Test
    fun `extractFilterFacets ranks collections subjects and creators by frequency and filters generic collections`() {
        val items = listOf(
            ArchiveMediaSummary(
                identifier = "a",
                title = "A",
                year = "1990",
                cleanSynopsis = "",
                primaryCollection = "vhstvshows",
                thumbnailUrl = "",
                collections = listOf("movies", "vhstvshows", "fav-user1"),
                subjects = listOf("VHS", "Music"),
                creators = listOf("MTV")
            ),
            ArchiveMediaSummary(
                identifier = "b",
                title = "B",
                year = "1991",
                cleanSynopsis = "",
                primaryCollection = "vhstvshows",
                thumbnailUrl = "",
                collections = listOf("vhstvshows", "classic_cartoons"),
                subjects = listOf("vhs", "Cartoons"),
                creators = listOf("MTV", "Warner")
            )
        )

        val facets = extractFilterFacets(items)
        assertEquals(listOf("vhstvshows", "classic_cartoons"), facets.collections)
        assertEquals(listOf("VHS", "Cartoons", "Music"), facets.subjects)
        assertEquals(listOf("MTV", "Warner"), facets.creators)
    }
}
