package com.archivestream.tv.domain.usecase

import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.ArchiveFileEntry
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.StreamSelectionResult
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.util.ArchiveLinkParser
import com.archivestream.tv.domain.util.isPortugueseLocale
import com.archivestream.tv.domain.util.resolveEffectiveLocale
import com.archivestream.tv.domain.util.resolveSystemLanguageCode
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamSelectorTest {

    private val selector = StreamSelector()

    @Test
    fun `selects derivative h264 mp4 in preferred 720p over mpeg2 original and thumbs`() {
        val files = listOf(
            ArchiveFileEntry(name = "night.thumbs.mp4", source = "derivative", format = "MPEG4", height = 180),
            ArchiveFileEntry(name = "night_original.mpeg", source = "original", format = "MPEG2", height = 1080, sizeBytes = 4_200_000_000L),
            ArchiveFileEntry(name = "night_512kb.mp4", source = "derivative", format = "512Kb MPEG4", height = 360),
            ArchiveFileEntry(name = "night_720p.mp4", source = "derivative", format = "h.264", height = 720, sizeBytes = 750_000_000L),
            ArchiveFileEntry(name = "night_1080p.mp4", source = "derivative", format = "h.264 HD", height = 1080, sizeBytes = 1_400_000_000L),
            ArchiveFileEntry(name = "night.ogv", source = "derivative", format = "Ogg Video", height = 480)
        )

        val result = selector.select(
            identifier = "night_of_the_living_dead",
            files = files,
            preferredQuality = PlaybackQuality.P720,
            subtitlePreference = SubtitlePreference.PORTUGUESE
        )

        assertTrue(result is StreamSelectionResult.VideoSuccess)
        val stream = (result as StreamSelectionResult.VideoSuccess).stream
        assertEquals("night_720p.mp4", stream.fileName)
        assertEquals("720p", stream.resolutionBadge)
        assertFalse(stream.isOriginalFallback)
        assertEquals(
            "https://archive.org/download/night_of_the_living_dead/night_720p.mp4",
            stream.videoUrl
        )
    }

    @Test
    fun `selects 1080p h264 when preferredQuality is P1080`() {
        val files = listOf(
            ArchiveFileEntry(name = "film_720.mp4", source = "derivative", format = "h.264", height = 720),
            ArchiveFileEntry(name = "film_1080.mp4", source = "derivative", format = "h.264 HD", height = 1080)
        )

        val result = selector.select(
            identifier = "charade_1963",
            files = files,
            preferredQuality = PlaybackQuality.P1080
        )

        val stream = (result as StreamSelectionResult.VideoSuccess).stream
        assertEquals("film_1080.mp4", stream.fileName)
        assertEquals("1080p", stream.resolutionBadge)
    }

    @Test
    fun `falls back to mkv or webm when no mp4 is available`() {
        val files = listOf(
            ArchiveFileEntry(name = "nosferatu.avi", source = "original", format = "Cinepak"),
            ArchiveFileEntry(name = "nosferatu.webm", source = "derivative", format = "WebM", height = 720),
            ArchiveFileEntry(name = "nosferatu_meta.xml", source = "metadata", format = "Metadata")
        )

        val result = selector.select(identifier = "nosferatu_1922", files = files)

        assertTrue(result is StreamSelectionResult.VideoSuccess)
        val stream = (result as StreamSelectionResult.VideoSuccess).stream
        assertEquals("nosferatu.webm", stream.fileName)
        assertEquals("WEBM", stream.formatBadge)
        assertFalse(stream.isOriginalFallback)
    }

    @Test
    fun `falls back to safe original mov when no mp4 mkv or webm derivative exists`() {
        val files = listOf(
            ArchiveFileEntry(name = "short_film.mov", source = "original", format = "QuickTime", height = 720)
        )

        val result = selector.select(identifier = "prelinger_short", files = files)

        assertTrue(result is StreamSelectionResult.VideoSuccess)
        val stream = (result as StreamSelectionResult.VideoSuccess).stream
        assertTrue(stream.isOriginalFallback)
        assertEquals("short_film.mov", stream.fileName)
    }

    @Test
    fun `returns UnsupportedFormat when only legacy ogv avi and mpeg2 exist`() {
        val files = listOf(
            ArchiveFileEntry(name = "legacy.avi", source = "original", format = "Cinepak"),
            ArchiveFileEntry(name = "legacy.ogv", source = "derivative", format = "Ogg Video"),
            ArchiveFileEntry(name = "legacy.mpeg", source = "original", format = "MPEG2"),
            ArchiveFileEntry(name = "legacy_thumb.jpg", source = "derivative", format = "JPEG")
        )

        val result = selector.select(identifier = "broken_legacy_item", files = files)

        assertTrue(result is StreamSelectionResult.UnsupportedFormat)
        val unsupported = result as StreamSelectionResult.UnsupportedFormat
        assertTrue(unsupported.availableFormats.contains("Ogg Video"))
    }

    @Test
    fun `attaches subtitles sorted by preferred language and encodes spaces in download URL`() {
        val files = listOf(
            ArchiveFileEntry(name = "My Classic Film (1940).mp4", source = "derivative", format = "h.264", height = 720),
            ArchiveFileEntry(name = "subs/My Classic Film.en.srt", source = "original", format = "SubRip"),
            ArchiveFileEntry(name = "subs/My Classic Film.pt-BR.vtt", source = "derivative", format = "WebVTT"),
            ArchiveFileEntry(name = "subs/My Classic Film.es.srt", source = "original", format = "SubRip")
        )

        val result = selector.select(
            identifier = "his_girl_friday",
            files = files,
            subtitlePreference = SubtitlePreference.PORTUGUESE
        )

        val stream = (result as StreamSelectionResult.VideoSuccess).stream
        assertEquals(
            "https://archive.org/download/his_girl_friday/My%20Classic%20Film%20%281940%29.mp4",
            stream.videoUrl
        )
        assertEquals(3, stream.subtitles.size)
        assertEquals("pt", stream.subtitles[0].languageCode)
        assertTrue(stream.subtitles[0].isDefault)
        assertEquals(StreamSelector.MIME_TEXT_VTT, stream.subtitles[0].mimeType)
        assertEquals(
            "https://archive.org/download/his_girl_friday/subs/My%20Classic%20Film.pt-BR.vtt",
            stream.subtitles[0].url
        )
        assertFalse(stream.subtitles[1].isDefault)
    }

    @Test
    fun `groups multi-episode derivatives and selects explicit preferredFileName`() {
        val files = listOf(
            ArchiveFileEntry(name = "ep01_pilot.mp4", source = "derivative", format = "h.264", height = 720),
            ArchiveFileEntry(name = "ep01_pilot_512kb.mp4", source = "derivative", format = "512Kb MPEG4", height = 360),
            ArchiveFileEntry(name = "ep02_finale.mp4", source = "derivative", format = "h.264", height = 720),
            ArchiveFileEntry(name = "ep02_finale.ogv", source = "derivative", format = "Ogg Video")
        )

        val result = selector.select(
            identifier = "vhs_compilation",
            files = files,
            preferredFileName = "ep02_finale.mp4"
        ) as StreamSelectionResult.VideoSuccess

        assertEquals(2, result.availableVideos.size)
        assertEquals("ep02_finale.mp4", result.stream.fileName)
    }

    @Test
    fun `filters tiny VIDEO_TS menu clips while preserving duration and size on real videos`() {
        val files = listOf(
            ArchiveFileEntry(
                name = "DISC1/VIDEO_TS/VIDEO_TS.mp4",
                source = "derivative",
                format = "h.264",
                height = 360,
                durationSeconds = 0.03,
                sizeBytes = 12_000L
            ),
            ArchiveFileEntry(
                name = "DISC1/VIDEO_TS/VTS_01_1.mp4",
                source = "derivative",
                format = "h.264",
                height = 720,
                durationSeconds = 1043.0,
                sizeBytes = 108_000_000L
            )
        )

        val result = selector.select(
            identifier = "nindrivev2.0_201706",
            files = files
        ) as StreamSelectionResult.VideoSuccess

        assertEquals(1, result.availableVideos.size)
        assertEquals("DISC1/VIDEO_TS/VTS_01_1.mp4", result.stream.fileName)
        assertEquals(1043.0, result.stream.durationSeconds ?: 0.0, 0.01)
        assertEquals(108_000_000L, result.stream.sizeBytes)
    }

    @Test
    fun `parses account profile links and maps account mediatype to COLLECTION`() {
        assertEquals(
            "@mtvmediaarchivesbr",
            ArchiveLinkParser.extractIdentifierOrNull("https://archive.org/details/@mtvmediaarchivesbr")
        )
        assertEquals(
            "@mtvmediaarchivesbr",
            ArchiveLinkParser.extractIdentifierOrNull("@mtvmediaarchivesbr")
        )
        assertEquals(MediaKind.COLLECTION, MediaKind.fromArchiveMediaType("account"))
    }

    @Test
    fun `resolves AppTheme from storage key with safe default fallback`() {
        assertEquals(AppTheme.CABO_90S, AppTheme.fromKey("cabo-90s"))
        assertEquals(AppTheme.SATELLITE_2000, AppTheme.fromKey("satellite-2000"))
        assertEquals(AppTheme.TELETEXT_GREEN, AppTheme.fromKey("teletext-green"))
        assertEquals(AppTheme.CABO_90S, AppTheme.fromKey(null))
        assertEquals(AppTheme.CABO_90S, AppTheme.fromKey("unknown"))
    }

    @Test
    fun `when subtitle preference is OFF, all tracks start disabled and sort by system language`() {
        val files = listOf(
            ArchiveFileEntry(name = "classic.mp4", source = "derivative", format = "h.264", height = 720),
            ArchiveFileEntry(name = "classic.es.srt", source = "original", format = "SubRip"),
            ArchiveFileEntry(name = "classic.pt-BR.vtt", source = "derivative", format = "WebVTT"),
            ArchiveFileEntry(name = "classic.en.vtt", source = "derivative", format = "WebVTT")
        )

        val enResult = selector.select(
            identifier = "classic_film",
            files = files,
            subtitlePreference = SubtitlePreference.OFF,
            preferredLanguageCode = "en"
        ) as StreamSelectionResult.VideoSuccess
        assertEquals("en", enResult.stream.subtitles.first().languageCode)
        assertTrue(enResult.stream.subtitles.none { it.isDefault })

        val ptResult = selector.select(
            identifier = "classic_film",
            files = files,
            subtitlePreference = SubtitlePreference.OFF,
            preferredLanguageCode = "pt"
        ) as StreamSelectionResult.VideoSuccess
        assertEquals("pt", ptResult.stream.subtitles.first().languageCode)
        assertTrue(ptResult.stream.subtitles.none { it.isDefault })
    }

    @Test
    fun `system locale helper activates Portuguese only for pt-BR or pt-PT and supports manual overrides`() {
        assertTrue(isPortugueseLocale(Locale("pt", "BR"), AppLanguage.SYSTEM))
        assertTrue(isPortugueseLocale(Locale("pt", "PT"), AppLanguage.SYSTEM))
        assertFalse(isPortugueseLocale(Locale.US, AppLanguage.SYSTEM))
        assertFalse(isPortugueseLocale(Locale.FRENCH, AppLanguage.SYSTEM))

        assertEquals("pt", resolveSystemLanguageCode(Locale("pt", "BR"), AppLanguage.SYSTEM))
        assertEquals("pt", resolveSystemLanguageCode(Locale("pt", "PT"), AppLanguage.SYSTEM))
        assertEquals("en", resolveSystemLanguageCode(Locale.US, AppLanguage.SYSTEM))
        assertEquals("en", resolveSystemLanguageCode(Locale.FRENCH, AppLanguage.SYSTEM))

        assertFalse(isPortugueseLocale(Locale("pt", "BR"), AppLanguage.ENGLISH))
        assertTrue(isPortugueseLocale(Locale.US, AppLanguage.PORTUGUESE))
        assertEquals("en", resolveSystemLanguageCode(Locale("pt", "BR"), AppLanguage.ENGLISH))
        assertEquals("pt", resolveSystemLanguageCode(Locale.US, AppLanguage.PORTUGUESE))

        assertEquals(Locale.ENGLISH, resolveEffectiveLocale(AppLanguage.ENGLISH, Locale("pt", "BR")))
        assertEquals(Locale("pt", "BR"), resolveEffectiveLocale(AppLanguage.PORTUGUESE, Locale.US))
        assertEquals(Locale.ENGLISH, resolveEffectiveLocale(AppLanguage.SYSTEM, Locale.FRENCH))
        assertEquals(Locale("pt", "PT"), resolveEffectiveLocale(AppLanguage.SYSTEM, Locale("pt", "PT")))
    }
}
