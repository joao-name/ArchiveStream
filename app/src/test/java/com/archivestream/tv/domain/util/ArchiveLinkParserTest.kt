package com.archivestream.tv.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveLinkParserTest {

    @Test
    fun `extracts collection or item identifier from archive org urls`() {
        assertEquals("vhstvshows", ArchiveLinkParser.extractIdentifierOrNull("https://archive.org/details/vhstvshows"))
        assertEquals("etree", ArchiveLinkParser.extractIdentifierOrNull("https://archive.org/details/etree?tab=collection"))
        assertEquals("musicvideobin", ArchiveLinkParser.extractIdentifierOrNull("http://archive.org/download/musicvideobin/clip.mp4"))
        assertNull(ArchiveLinkParser.extractIdentifierOrNull("grateful dead 1977"))
    }
}
