package com.archivestream.tv.data.remote.rss

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RssFeedParserTest {

    private val parser = RssFeedParser()

    @Test
    fun `parses internet archive media rss items and extracts clean identifiers`() {
        val sampleXml = """
            <?xml version="1.0" encoding="UTF-8"?>
            <rss version="2.0" xmlns:media="http://search.yahoo.com/mrss/">
              <channel>
                <title>Internet Archive - Film_Noir</title>
                <item>
                  <title>Detour (1945)</title>
                  <link>https://archive.org/details/detour_1945</link>
                  <description>&lt;p&gt;Classic noir road thriller.&lt;/p&gt;</description>
                  <pubDate>Mon, 01 Jan 1945 00:00:00 GMT</pubDate>
                  <media:thumbnail url="https://archive.org/services/img/detour_1945" />
                </item>
                <item>
                  <title>Scarlet Street</title>
                  <guid>https://archive.org/download/scarlet_street_1945/scarlet.mp4</guid>
                  <description>Directed by Fritz Lang.</description>
                </item>
              </channel>
            </rss>
        """.trimIndent()

        val parsed = parser.parse(sampleXml)
        assertEquals("Film_Noir", parsed.channelTitle)
        assertEquals(2, parsed.items.size)

        val first = parsed.items[0]
        assertEquals("detour_1945", first.identifier)
        assertEquals("1945", first.year)
        assertEquals("Classic noir road thriller.", first.cleanSynopsis)
        assertTrue(first.isFromRss)

        val second = parsed.items[1]
        assertEquals("scarlet_street_1945", second.identifier)
        assertEquals("https://archive.org/services/img/scarlet_street_1945", second.thumbnailUrl)
    }
}
