package com.archivestream.tv.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RssUrlBuilderTest {

    @Test
    fun `builds collection and user favorite rss urls accurately`() {
        assertEquals(
            "https://archive.org/services/collection-rss.php?collection=feature_films&mediatype=movies",
            RssUrlBuilder.forCollection("feature_films")
        )
        assertEquals(
            "https://archive.org/services/collection-rss.php?collection=fav-cinephile&mediatype=movies",
            RssUrlBuilder.forUserFavorites("@cinephile")
        )
    }

    @Test
    fun `builds composite query rss url for local favorites list`() {
        val url = RssUrlBuilder.forLocalFavoritesList(listOf("film_a", "film_b", "film_a"))
        assertTrue(url.startsWith("https://archive.org/services/collection-rss.php?mediatype=movies&query="))
        assertTrue(url.contains("film_a+OR+film_b") || url.contains("film_a%20OR%20film_b"))
    }
}
