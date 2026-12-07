package com.archivestream.tv.domain.util

import java.net.URLEncoder
import java.nio.charset.StandardCharsets

object RssUrlBuilder {

    private const val BASE_RSS_URL = "https://archive.org/services/collection-rss.php"

    fun forCollection(collectionId: String): String {
        val clean = collectionId.trim()
        return "$BASE_RSS_URL?collection=${encodeQueryParam(clean)}&mediatype=movies"
    }

    fun forUserFavorites(username: String): String {
        val normalized = ArchiveMetadataSanitizer.normalizeUsername(username)
        return "$BASE_RSS_URL?collection=${encodeQueryParam("fav-$normalized")}&mediatype=movies"
    }

    fun forSingleItem(identifier: String, fallbackCollection: String? = null): String {
        val cleanId = identifier.trim()
        return if (!fallbackCollection.isNullOrBlank() && !fallbackCollection.equals("movies", ignoreCase = true)) {
            "$BASE_RSS_URL?query=${encodeQueryParam("identifier:$cleanId")}&mediatype=movies"
        } else {
            "$BASE_RSS_URL?query=${encodeQueryParam("identifier:$cleanId")}&mediatype=movies"
        }
    }

    fun forLocalFavoritesList(identifiers: List<String>): String {
        val distinctIds = identifiers.map { it.trim() }.filter { it.isNotEmpty() }.distinct().take(40)
        if (distinctIds.isEmpty()) {
            return "$BASE_RSS_URL?mediatype=movies"
        }
        val joined = distinctIds.joinToString(" OR ")
        val query = "identifier:($joined)"
        return "$BASE_RSS_URL?mediatype=movies&query=${encodeQueryParam(query)}"
    }

    fun normalizeUserInputToFeedUrl(rawInput: String): String {
        val trimmed = rawInput.trim()
        if (trimmed.startsWith("http://", ignoreCase = true) || trimmed.startsWith("https://", ignoreCase = true)) {
            return trimmed
        }
        if (trimmed.startsWith("@")) {
            return forUserFavorites(trimmed)
        }
        return forCollection(trimmed)
    }

    private fun encodeQueryParam(value: String): String =
        URLEncoder.encode(value, StandardCharsets.UTF_8.name())
}

