package com.archivestream.tv.domain.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ArchiveMetadataSanitizerTest {

    @Test
    fun `strips html tags and decodes entities cleanly`() {
        val raw = "<p>Um filme <b>cl&aacute;ssico</b> &amp; hist&oacute;rico.<br/>Restaurado em &quot;35mm&quot;&#39;s.</p>"
        val cleaned = ArchiveMetadataSanitizer.cleanDescription(raw)
        assertEquals("Um filme clássico & histórico. Restaurado em \"35mm\"'s.", cleaned)
    }

    @Test
    fun `extracts four digit year from heterogeneous date strings`() {
        assertEquals("1968", ArchiveMetadataSanitizer.cleanYear("1968-10-01"))
        assertEquals("1922", ArchiveMetadataSanitizer.cleanYear("c. 1922"))
        assertNull(ArchiveMetadataSanitizer.cleanYear("   "))
    }

    @Test
    fun `formats runtime seconds and parses hh mm ss strings`() {
        assertEquals("1h 36m", ArchiveMetadataSanitizer.formatDurationSeconds(5760.0))
        assertEquals("42 min", ArchiveMetadataSanitizer.formatDurationSeconds(2520.0))
        assertEquals(5760.0, ArchiveMetadataSanitizer.parseDurationSeconds("01:36:00") ?: 0.0, 0.1)
    }

    @Test
    fun `normalizes public internet archive usernames`() {
        assertEquals("cinephile", ArchiveMetadataSanitizer.normalizeUsername(" @cinephile "))
        assertEquals("cinephile", ArchiveMetadataSanitizer.normalizeUsername("fav-cinephile"))
    }
}
