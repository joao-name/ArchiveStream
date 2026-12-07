package com.archivestream.tv.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UploaderProfileTest {

    @Test
    fun `formatUploaderDisplayName masks email domains and preserves handles`() {
        assertEquals("retro_vhs", ArchiveMediaDetails.formatUploaderDisplayName("retro_vhs@gmail.com"))
        assertEquals("retro_vhs", ArchiveMediaDetails.formatUploaderDisplayName("uploader:retro_vhs@gmail.com"))
        assertEquals("@archive_curator", ArchiveMediaDetails.formatUploaderDisplayName("@archive_curator"))
        assertEquals("classic_user", ArchiveMediaDetails.formatUploaderDisplayName("classic_user"))
        assertNull(ArchiveMediaDetails.formatUploaderDisplayName("   "))
        assertNull(ArchiveMediaDetails.formatUploaderDisplayName(null))
    }

    @Test
    fun `buildUploaderProfileId prefixes non-handle uploaders and keeps at-handles`() {
        assertEquals(
            "uploader:retro_vhs@gmail.com",
            ArchiveMediaDetails.buildUploaderProfileId("retro_vhs@gmail.com")
        )
        assertEquals(
            "uploader:retro_vhs@gmail.com",
            ArchiveMediaDetails.buildUploaderProfileId("uploader:retro_vhs@gmail.com")
        )
        assertEquals(
            "@archive_curator",
            ArchiveMediaDetails.buildUploaderProfileId("@archive_curator")
        )
        assertNull(ArchiveMediaDetails.buildUploaderProfileId(""))
    }
}
