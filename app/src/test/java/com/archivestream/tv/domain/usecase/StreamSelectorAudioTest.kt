package com.archivestream.tv.domain.usecase

import com.archivestream.tv.domain.model.ArchiveFileEntry
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.StreamSelectionResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamSelectorAudioTest {

    private val selector = StreamSelector()

    @Test
    fun `deduplicates multi-format audio tracks prioritizing flac over mp3 and ogg`() {
        val files = listOf(
            ArchiveFileEntry(name = "01_intro.flac", source = "original", format = "Flac", title = "Intro Jam", track = "1"),
            ArchiveFileEntry(name = "01_intro_vbr.mp3", source = "derivative", format = "VBR MP3", track = "1"),
            ArchiveFileEntry(name = "01_intro.ogg", source = "derivative", format = "Ogg Vorbis", track = "1"),
            ArchiveFileEntry(name = "02_encore.ogg", source = "derivative", format = "Ogg Vorbis", title = "Encore", track = "2"),
            ArchiveFileEntry(name = "03_finale.opus", source = "original", format = "Opus", title = "Finale", track = "3"),
            ArchiveFileEntry(name = "01_intro_spectrogram.png", source = "derivative", format = "PNG")
        )

        val result = selector.select(
            identifier = "gd1977-05-08.sbd",
            files = files,
            mediaKindHint = MediaKind.AUDIO
        )

        assertTrue(result is StreamSelectionResult.AudioPlaylistSuccess)
        val playlist = result as StreamSelectionResult.AudioPlaylistSuccess
        assertEquals(3, playlist.tracks.size)
        assertEquals("FLAC", playlist.tracks[0].formatBadge)
        assertEquals("Intro Jam", playlist.tracks[0].title)
        assertEquals("OGG", playlist.tracks[1].formatBadge)
        assertEquals("OPUS", playlist.tracks[2].formatBadge)
    }
}
