package com.archivestream.tv.data.remote.rss

import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import java.io.StringReader
import javax.inject.Inject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory

data class ParsedRssFeed(
    val channelTitle: String,
    val items: List<ArchiveMediaSummary>
)

class RssFeedParser @Inject constructor() {

    fun parse(xmlContent: String, fallbackChannelTitle: String = "RSS"): ParsedRssFeed {
        val parser = createPullParser(xmlContent)
        val state = RssParseState(fallbackChannelTitle)

        var eventType = parser.eventType
        while (eventType != XmlPullParser.END_DOCUMENT) {
            state.handleEvent(eventType, parser)
            eventType = parser.next()
        }

        return state.toParsedFeed()
    }

    private fun createPullParser(xmlContent: String): XmlPullParser {
        val factory = XmlPullParserFactory.newInstance().apply {
            isNamespaceAware = true
        }
        return factory.newPullParser().apply {
            setInput(StringReader(xmlContent))
        }
    }

    private class RssParseState(private val fallbackTitle: String) {
        private var channelTitle: String = fallbackTitle
        private val items = mutableListOf<ArchiveMediaSummary>()
        private var insideItem = false
        private val itemBuilder = RssItemBuilder()

        fun handleEvent(eventType: Int, parser: XmlPullParser) {
            val tagName = parser.name.orEmpty().lowercase()
            when (eventType) {
                XmlPullParser.START_TAG -> handleStartTag(tagName, parser)
                XmlPullParser.END_TAG -> handleEndTag(tagName)
            }
        }

        fun toParsedFeed(): ParsedRssFeed = ParsedRssFeed(
            channelTitle = channelTitle,
            items = items.distinctBy { it.identifier }
        )

        private fun handleStartTag(tagName: String, parser: XmlPullParser) {
            if (insideItem) {
                itemBuilder.readTag(tagName, parser)
                return
            }
            if (tagName == "item") {
                insideItem = true
                itemBuilder.reset()
                return
            }
            if (tagName == "title" && channelTitle == fallbackTitle) {
                channelTitle = readChannelTitleOrFallback(parser, fallbackTitle)
            }
        }

        private fun handleEndTag(tagName: String) {
            if (!insideItem || tagName != "item") return
            insideItem = false
            itemBuilder.buildSummaryOrNull(channelTitle)?.let { items += it }
        }

        private fun readChannelTitleOrFallback(parser: XmlPullParser, fallback: String): String {
            val rawTitle = parser.nextText().trim()
            if (rawTitle.isEmpty()) return fallback
            return rawTitle
                .removePrefix("Internet Archive - ")
                .removePrefix("Archive.org - ")
                .trim()
                .ifEmpty { fallback }
        }
    }

    private class RssItemBuilder {
        private var title: String? = null
        private var link: String? = null
        private var guid: String? = null
        private var description: String? = null
        private var pubDate: String? = null
        private var thumbnail: String? = null

        fun reset() {
            title = null
            link = null
            guid = null
            description = null
            pubDate = null
            thumbnail = null
        }

        fun readTag(tagName: String, parser: XmlPullParser) {
            when (tagName) {
                "title" -> title = parser.nextText().trim()
                "link" -> link = parser.nextText().trim()
                "guid" -> guid = parser.nextText().trim()
                "description" -> description = parser.nextText()
                "pubdate", "date" -> pubDate = parser.nextText().trim()
                "thumbnail" -> readThumbnailAttribute(parser)
            }
        }

        fun buildSummaryOrNull(channelTitle: String): ArchiveMediaSummary? {
            val identifier = extractIdentifier(link) ?: extractIdentifier(guid)
            if (identifier.isNullOrBlank()) return null
            return ArchiveMediaSummary(
                identifier = identifier,
                title = title?.takeIf { it.isNotBlank() } ?: identifier,
                year = ArchiveMetadataSanitizer.cleanYear(pubDate),
                cleanSynopsis = ArchiveMetadataSanitizer.cleanDescription(description),
                primaryCollection = channelTitle,
                thumbnailUrl = thumbnail ?: ArchiveMetadataSanitizer.buildThumbnailUrl(identifier),
                isFromRss = true
            )
        }

        private fun readThumbnailAttribute(parser: XmlPullParser) {
            val urlAttr = parser.getAttributeValue(null, "url")?.trim()
            if (!urlAttr.isNullOrEmpty()) {
                thumbnail = urlAttr
            }
        }
    }

    companion object {
        private val detailsOrDownloadRegex =
            Regex("archive\\.org/(?:details|download)/([^/?#&]+)", RegexOption.IGNORE_CASE)

        fun extractIdentifier(urlOrGuid: String?): String? {
            if (urlOrGuid.isNullOrBlank()) return null
            val trimmed = urlOrGuid.trim()
            val match = detailsOrDownloadRegex.find(trimmed)
            if (match != null) {
                return match.groupValues[1].trim().takeIf { it.isNotEmpty() }
            }
            if (!trimmed.contains("/") && !trimmed.contains(" ")) {
                return trimmed
            }
            return null
        }
    }
}

