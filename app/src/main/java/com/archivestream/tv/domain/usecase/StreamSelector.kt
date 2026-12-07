package com.archivestream.tv.domain.usecase

import com.archivestream.tv.domain.model.ArchiveFileEntry
import com.archivestream.tv.domain.model.AudioTrackItem
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.SelectedStream
import com.archivestream.tv.domain.model.StreamSelectionResult
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.SubtitleTrack
import com.archivestream.tv.domain.util.resolveSystemLanguageCode
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale
import javax.inject.Inject
import kotlin.math.abs

class StreamSelector @Inject constructor() {

    fun select(
        identifier: String,
        files: List<ArchiveFileEntry>,
        preferredQuality: PlaybackQuality = PlaybackQuality.P720,
        subtitlePreference: SubtitlePreference = SubtitlePreference.OFF,
        mediaKindHint: MediaKind = MediaKind.VIDEO,
        preferredFileName: String? = null,
        preferredLanguageCode: String = resolveSystemLanguageCode()
    ): StreamSelectionResult {
        val cleanId = identifier.trim()
        val subtitles = extractSubtitles(cleanId, files, subtitlePreference, preferredLanguageCode)

        // Se o item for explicitamente de áudio/show (audio/etree), prioriza playlist de áudio nativa
        if (mediaKindHint == MediaKind.AUDIO) {
            val audioTracks = extractAudioPlaylist(cleanId, files)
            if (audioTracks.isNotEmpty()) {
                return StreamSelectionResult.AudioPlaylistSuccess(
                    identifier = cleanId,
                    formatBadge = audioTracks.first().formatBadge,
                    tracks = audioTracks
                )
            }
        }

        val distinctVideos = extractDistinctVideos(
            identifier = cleanId,
            files = files,
            preferredQuality = preferredQuality,
            subtitles = subtitles
        )

        if (distinctVideos.isNotEmpty()) {
            val chosen = if (!preferredFileName.isNullOrBlank()) {
                distinctVideos.firstOrNull { it.fileName == preferredFileName } ?: distinctVideos.first()
            } else {
                distinctVideos.first()
            }
            return StreamSelectionResult.VideoSuccess(
                stream = chosen,
                availableVideos = distinctVideos
            )
        }

        // Fallback para áudio nativo (itens sem vídeo compatível, mas com faixas de áudio)
        val audioTracks = extractAudioPlaylist(cleanId, files)
        if (audioTracks.isNotEmpty()) {
            return StreamSelectionResult.AudioPlaylistSuccess(
                identifier = cleanId,
                formatBadge = audioTracks.first().formatBadge,
                tracks = audioTracks
            )
        }

        val detectedFormats = files
            .filterNot { it.isMetadataOrImageOnly() }
            .mapNotNull { entry -> entry.format?.takeIf { it.isNotBlank() } ?: entry.extension().takeIf { it.isNotBlank() } }
            .distinct()

        return StreamSelectionResult.UnsupportedFormat(availableFormats = detectedFormats)
    }

    fun extractDistinctVideos(
        identifier: String,
        files: List<ArchiveFileEntry>,
        preferredQuality: PlaybackQuality,
        subtitles: List<SubtitleTrack>
    ): List<SelectedStream> {
        val rankedCandidates = files
            .asSequence()
            .filterNot { it.isNonPlayableArtifact() }
            .mapNotNull { it.toVideoCandidateOrNull() }
            .toList()

        if (rankedCandidates.isEmpty()) return emptyList()

        // Agrupa derivados do mesmo vídeo (ex: ep01.mp4, ep01_512kb.mp4, ep01.ogv)
        // escolhendo o melhor formato/resolução para cada mídia distinta.
        val bestPerVideoGroup = rankedCandidates
            .groupBy { it.entry.baseVideoKey() }
            .values
            .map { variants -> selectBestVideoCandidate(variants, preferredQuality) }
            .dropTinyDvdMenus()
            .sortedWith(
                compareBy<VideoCandidate> { parseTrackOrder(it.entry.track, it.entry.name) }
                    .thenBy { it.entry.name.lowercase(Locale.ROOT) }
            )

        return bestPerVideoGroup.map { candidate ->
            candidate.entry.toSelectedStream(
                identifier = identifier,
                formatBadge = candidate.formatBadge,
                subtitles = subtitles,
                isOriginalFallback = candidate.isFallback
            )
        }
    }

    fun extractAudioPlaylist(
        identifier: String,
        files: List<ArchiveFileEntry>
    ): List<AudioTrackItem> {
        val cleanId = identifier.trim()
        val audioCandidates = files.mapNotNull { entry ->
            val audioSpec = entry.resolveAudioSpec() ?: return@mapNotNull null
            if (entry.name.contains("_64kb", ignoreCase = true) && files.any { it.isSameBaseTrackDifferentQuality(entry) }) {
                return@mapNotNull null
            }
            val baseKey = entry.baseTrackKey()
            AudioCandidate(
                entry = entry,
                baseKey = baseKey,
                priority = audioSpec.priority,
                formatBadge = audioSpec.badge,
                mimeType = audioSpec.mimeType,
                trackOrder = parseTrackOrder(entry.track, entry.name)
            )
        }

        if (audioCandidates.isEmpty()) return emptyList()

        val bestPerTrack = audioCandidates
            .groupBy { it.baseKey }
            .values
            .map { variants ->
                variants.minWith(
                    compareBy<AudioCandidate> { it.priority }
                        .thenBy { if (it.entry.source.equals("original", ignoreCase = true)) 0 else 1 }
                )
            }
            .sortedWith(
                compareBy<AudioCandidate> { it.trackOrder }
                    .thenBy { it.entry.name.lowercase(Locale.ROOT) }
            )

        return bestPerTrack.mapIndexed { index, candidate ->
            val rawNameTitle = candidate.entry.name
                .substringAfterLast('/')
                .substringBeforeLast('.')
                .replace('_', ' ')
                .trim()
            val resolvedTitle = candidate.entry.title?.trim()?.takeIf { it.isNotEmpty() } ?: rawNameTitle
            AudioTrackItem(
                id = "audio_${index}_${candidate.baseKey}",
                title = resolvedTitle,
                fileName = candidate.entry.name,
                streamUrl = buildDownloadUrl(cleanId, candidate.entry.name),
                formatBadge = candidate.formatBadge,
                mimeType = candidate.mimeType,
                durationSeconds = candidate.entry.durationSeconds,
                trackNumber = index + 1
            )
        }
    }

    fun extractSubtitles(
        identifier: String,
        files: List<ArchiveFileEntry>,
        subtitlePreference: SubtitlePreference,
        preferredLanguageCode: String = resolveSystemLanguageCode()
    ): List<SubtitleTrack> {
        val rawTracks = files.mapNotNull { file ->
            val ext = file.extension()
            val fmt = file.format?.lowercase(Locale.ROOT).orEmpty()
            val mimeType = when {
                ext == "vtt" || fmt == "webvtt" -> MIME_TEXT_VTT
                ext == "srt" || fmt == "subrip" -> MIME_SUBRIP
                else -> null
            } ?: return@mapNotNull null

            val detectedLang = inferLanguage(file.name)
            SubtitleCandidate(
                fileName = file.name,
                url = buildDownloadUrl(identifier, file.name),
                mimeType = mimeType,
                languageCode = detectedLang.code,
                label = detectedLang.label,
                isVtt = mimeType == MIME_TEXT_VTT
            )
        }

        val sorted = rawTracks.sortedWith(
            compareByDescending<SubtitleCandidate> {
                subtitlePreference != SubtitlePreference.OFF && it.languageCode == subtitlePreference.code
            }
                .thenByDescending { it.languageCode == preferredLanguageCode }
                .thenByDescending { it.languageCode == "en" }
                .thenByDescending { it.languageCode == "pt" }
                .thenByDescending { it.isVtt }
                .thenBy { it.fileName.lowercase(Locale.ROOT) }
        )

        var defaultAssigned = false
        return sorted.mapIndexed { index, candidate ->
            val shouldBeDefault = !defaultAssigned &&
                subtitlePreference != SubtitlePreference.OFF &&
                candidate.languageCode == subtitlePreference.code
            if (shouldBeDefault) {
                defaultAssigned = true
            }
            SubtitleTrack(
                id = "sub_${index}_${candidate.languageCode}",
                url = candidate.url,
                mimeType = candidate.mimeType,
                languageCode = candidate.languageCode,
                label = "${candidate.label} (${if (candidate.isVtt) "VTT" else "SRT"})",
                isDefault = shouldBeDefault
            )
        }
    }

    private fun ArchiveFileEntry.toVideoCandidateOrNull(): VideoCandidate? = when {
        isMp4OrH264() -> VideoCandidate(
            entry = this,
            tier = 1,
            formatBadge = "MP4 · H.264",
            isFallback = false
        )
        isSupportedMkvOrWebm() -> VideoCandidate(
            entry = this,
            tier = 2,
            formatBadge = resolveMkvOrWebmBadge(),
            isFallback = false
        )
        isMedia3SafeOriginalFallback() -> VideoCandidate(
            entry = this,
            tier = 3,
            formatBadge = format?.uppercase(Locale.ROOT) ?: extension().uppercase(Locale.ROOT),
            isFallback = true
        )
        else -> null
    }

    private fun ArchiveFileEntry.resolveMkvOrWebmBadge(): String {
        val isWebm = extension() == "webm" || format.equals("WebM", ignoreCase = true)
        return if (isWebm) "WEBM" else "MKV"
    }

    private fun selectBestVideoCandidate(
        variants: List<VideoCandidate>,
        preferredQuality: PlaybackQuality
    ): VideoCandidate {
        return variants.minWith { a, b ->
            if (a.tier != b.tier) return@minWith a.tier.compareTo(b.tier)
            videoComparator(preferredQuality, preferDerivative = a.tier == 1)
                .compare(a.entry, b.entry)
        }
    }

    private fun List<VideoCandidate>.dropTinyDvdMenus(): List<VideoCandidate> {
        val withoutTinyMenus = filterNot { it.isTinyDvdMenu() }
        return withoutTinyMenus.ifEmpty { this }
    }

    private fun VideoCandidate.isTinyDvdMenu(): Boolean {
        val dur = entry.durationSeconds ?: return false
        return dur < 2.0 && entry.name.contains("VIDEO_TS", ignoreCase = true)
    }

    private fun videoComparator(
        preferredQuality: PlaybackQuality,
        preferDerivative: Boolean
    ): Comparator<ArchiveFileEntry> {
        return compareBy<ArchiveFileEntry> { it.derivativeSortRank(preferDerivative) }
            .thenBy { it.lowBitrateSortRank() }
            .thenBy { it.resolutionDistanceScore(preferredQuality.targetHeight) }
            .thenBy { it.sizeBytes ?: Long.MAX_VALUE }
    }

    private fun ArchiveFileEntry.derivativeSortRank(preferDerivative: Boolean): Int =
        if (preferDerivative && !isDerivative()) 1 else 0

    private fun ArchiveFileEntry.lowBitrateSortRank(): Int =
        if (format.equals("512Kb MPEG4", ignoreCase = true)) 1 else 0

    private fun ArchiveFileEntry.resolutionDistanceScore(targetHeight: Int): Int {
        val h = inferredHeight() ?: return 400
        return when {
            h == targetHeight -> 0
            h in 700..1088 -> abs(targetHeight - h)
            h in 460..699 -> 250 + abs(targetHeight - h)
            h in 240..459 -> 500 + abs(targetHeight - h)
            h > 1088 -> 350 + (h - targetHeight)
            else -> 900
        }
    }

    private fun ArchiveFileEntry.inferredHeight(): Int? {
        if (height != null && height > 0) return height
        val lower = name.lowercase(Locale.ROOT) + " " + format.orEmpty().lowercase(Locale.ROOT)
        return when {
            "1080p" in lower || "h.264 hd" in lower -> 1080
            "720p" in lower -> 720
            "480p" in lower -> 480
            "512kb mpeg4" in lower -> 360
            else -> null
        }
    }

    private fun ArchiveFileEntry.isDerivative(): Boolean =
        !source.equals("original", ignoreCase = true)

    private fun ArchiveFileEntry.isMp4OrH264(): Boolean {
        val ext = extension()
        val fmt = format.orEmpty().lowercase(Locale.ROOT)
        val mp4Container = ext == "mp4" || ext == "m4v"
        val h264Format = fmt == "h.264" ||
            fmt == "h.264 ia" ||
            fmt == "h.264 hd" ||
            fmt == "mpeg4" ||
            fmt == "hires mpeg4" ||
            fmt == "512kb mpeg4"
        if (ext in NON_VIDEO_EXTENSIONS) return false
        return mp4Container || (h264Format && ext !in UNSUPPORTED_ORIGINAL_EXTENSIONS)
    }

    private fun ArchiveFileEntry.isSupportedMkvOrWebm(): Boolean {
        val ext = extension()
        val fmt = format.orEmpty().lowercase(Locale.ROOT)
        return ext == "mkv" || ext == "webm" || fmt == "matroska" || fmt == "webm"
    }

    private fun ArchiveFileEntry.isMedia3SafeOriginalFallback(): Boolean {
        if (!source.equals("original", ignoreCase = true)) return false
        val ext = extension()
        val fmt = format.orEmpty().lowercase(Locale.ROOT)
        if (ext in UNSUPPORTED_ORIGINAL_EXTENSIONS) return false
        if (UNSUPPORTED_FORMAT_KEYWORDS.any { it in fmt }) return false

        return ext in SAFE_FALLBACK_EXTENSIONS || fmt in SAFE_FALLBACK_FORMATS
    }

    private fun ArchiveFileEntry.isNonPlayableArtifact(): Boolean {
        val lowerName = name.lowercase(Locale.ROOT)
        val ext = extension()
        val fmt = format.orEmpty().lowercase(Locale.ROOT)
        if (lowerName.isBlank()) return true
        if (lowerName.endsWith(".thumbs.mp4") || "_thumbs/" in lowerName || lowerName.contains("__ia_thumb")) return true
        if (ext in NON_VIDEO_EXTENSIONS) return true
        return NON_VIDEO_FORMATS.any { fmt == it || fmt.contains(it) }
    }

    private fun ArchiveFileEntry.isMetadataOrImageOnly(): Boolean {
        val ext = extension()
        return ext in setOf("xml", "sqlite", "json", "txt", "jpg", "jpeg", "png", "gif", "torrent", "srt", "vtt")
    }

    private fun ArchiveFileEntry.baseVideoKey(): String {
        val fileOnly = name.substringAfterLast('/').substringBeforeLast('.')
        return fileOnly
            .replace(
                Regex("(_512kb|_256kb|_720p|_1080p|_480p|_hd|_sd|\\.ia|_h264)$", RegexOption.IGNORE_CASE),
                ""
            )
            .lowercase(Locale.ROOT)
    }

    private fun ArchiveFileEntry.resolveAudioSpec(): AudioSpec? {
        val ext = extension()
        if (isNonAudioArtifact(ext)) return null
        val fmt = format.orEmpty().lowercase(Locale.ROOT)
        return AUDIO_SPEC_RULES.firstOrNull { it.matches(ext, fmt) }?.spec
    }

    private fun ArchiveFileEntry.isNonAudioArtifact(ext: String): Boolean =
        "spectrogram" in name.lowercase(Locale.ROOT) || ext == "png" || ext == "afpk"

    private fun ArchiveFileEntry.baseTrackKey(): String {
        val fileOnly = name.substringAfterLast('/').substringBeforeLast('.')
        return fileOnly
            .replace(Regex("(_vbr|_64kb|_128kb|_24bit|_16bit)$", RegexOption.IGNORE_CASE), "")
            .lowercase(Locale.ROOT)
    }

    private fun ArchiveFileEntry.isSameBaseTrackDifferentQuality(other: ArchiveFileEntry): Boolean {
        return this !== other && this.baseTrackKey() == other.baseTrackKey() && this.resolveAudioSpec() != null
    }

    private fun parseTrackOrder(rawTrack: String?, fileName: String): Int {
        val fromMeta = rawTrack?.substringBefore('/')?.trim()?.toIntOrNull()
        if (fromMeta != null) return fromMeta
        val match = Regex("(?:^|[^\\d])(\\d{1,3})(?:[^\\d]|$)").find(fileName.substringAfterLast('/'))
        return match?.groupValues?.getOrNull(1)?.toIntOrNull() ?: Int.MAX_VALUE
    }

    private fun ArchiveFileEntry.toSelectedStream(
        identifier: String,
        formatBadge: String,
        subtitles: List<SubtitleTrack>,
        isOriginalFallback: Boolean
    ): SelectedStream {
        val resolvedHeight = inferredHeight()
        val resBadge = when {
            resolvedHeight != null && resolvedHeight >= 1080 -> "1080p"
            resolvedHeight != null && resolvedHeight >= 720 -> "720p"
            resolvedHeight != null && resolvedHeight >= 480 -> "480p"
            resolvedHeight != null -> "${resolvedHeight}p"
            else -> null
        }
        return SelectedStream(
            identifier = identifier,
            videoUrl = buildDownloadUrl(identifier, name),
            fileName = name,
            formatBadge = formatBadge,
            resolutionBadge = resBadge,
            subtitles = subtitles,
            isOriginalFallback = isOriginalFallback,
            durationSeconds = durationSeconds,
            sizeBytes = sizeBytes,
            title = title?.trim()?.takeIf { it.isNotEmpty() }
        )
    }

    private fun ArchiveFileEntry.extension(): String =
        name.substringAfterLast('.', "").lowercase(Locale.ROOT)

    private data class VideoCandidate(
        val entry: ArchiveFileEntry,
        val tier: Int,
        val formatBadge: String,
        val isFallback: Boolean
    )

    private data class AudioSpec(val priority: Int, val badge: String, val mimeType: String)

    private data class AudioSpecRule(
        val extensions: Set<String>,
        val formatKeywords: Set<String>,
        val spec: AudioSpec
    ) {
        fun matches(ext: String, formatLower: String): Boolean =
            ext in extensions || formatKeywords.any { it in formatLower }
    }

    private data class AudioCandidate(
        val entry: ArchiveFileEntry,
        val baseKey: String,
        val priority: Int,
        val formatBadge: String,
        val mimeType: String,
        val trackOrder: Int
    )

    private data class SubtitleCandidate(
        val fileName: String,
        val url: String,
        val mimeType: String,
        val languageCode: String,
        val label: String,
        val isVtt: Boolean
    )

    private data class DetectedLanguage(val code: String, val label: String)

    private fun inferLanguage(fileName: String): DetectedLanguage {
        val base = fileName.substringBeforeLast('.').lowercase(Locale.ROOT)
        val tokens = base.split('.', '_', '-', ' ', '(', ')', '[', ']').filter { it.isNotBlank() }
        return when {
            tokens.any { it in setOf("pt", "por", "ptbr", "br", "portuguese", "portugues", "brasil") } ||
                "pt-br" in base || "pt_br" in base -> DetectedLanguage("pt", "Português")
            tokens.any { it in setOf("en", "eng", "english", "us", "uk") } ||
                "en-us" in base || "en_us" in base -> DetectedLanguage("en", "English")
            tokens.any { it in setOf("es", "spa", "esp", "spanish", "espanol") } -> DetectedLanguage("es", "Español")
            tokens.any { it in setOf("fr", "fra", "fre", "french", "francais") } -> DetectedLanguage("fr", "Français")
            else -> DetectedLanguage("und", fileName.substringAfterLast('/').substringBeforeLast('.').take(24))
        }
    }

    companion object {
        const val MIME_TEXT_VTT = "text/vtt"
        const val MIME_SUBRIP = "application/x-subrip"

        private val NON_VIDEO_EXTENSIONS = setOf(
            "xml", "sqlite", "json", "txt", "jpg", "jpeg", "png", "gif", "webp",
            "torrent", "srt", "vtt", "ass", "ssa", "mp3", "ogg", "oga", "flac", "wav",
            "m4a", "aac", "opus", "alac", "wma", "aiff", "aif", "pdf", "zip", "afpk"
        )

        private val NON_VIDEO_FORMATS = setOf(
            "animated gif", "thumbnail", "tile", "metadata", "archive bittorrent",
            "item image", "jpeg", "png", "subrip", "webvtt", "vbr mp3", "ogg vorbis", "flac"
        )

        private val UNSUPPORTED_ORIGINAL_EXTENSIONS = setOf(
            "ogv", "avi", "wmv", "asf", "rm", "rmvb", "flv", "iso", "vob", "mpg", "mpeg", "divx", "dv"
        )

        private val UNSUPPORTED_FORMAT_KEYWORDS = setOf(
            "ogg video", "theora", "windows media", "cinepak", "realvideo", "flash video", "mpeg2", "dvd"
        )

        private val SAFE_FALLBACK_EXTENSIONS = setOf("mp4", "m4v", "mkv", "webm", "m3u8", "mov")
        private val SAFE_FALLBACK_FORMATS = setOf("h.264", "mpeg4", "matroska", "webm", "quicktime")

        private val AUDIO_SPEC_RULES = listOf(
            AudioSpecRule(setOf("flac"), setOf("flac"), AudioSpec(1, "FLAC", "audio/flac")),
            AudioSpecRule(setOf("alac"), setOf("alac"), AudioSpec(2, "ALAC", "audio/mp4")),
            AudioSpecRule(setOf("wav"), setOf("wave"), AudioSpec(3, "WAV", "audio/wav")),
            AudioSpecRule(setOf("mp3"), setOf("mp3"), AudioSpec(4, "MP3", "audio/mpeg")),
            AudioSpecRule(setOf("m4a", "aac"), setOf("aac", "apple lossless"), AudioSpec(5, "AAC/M4A", "audio/mp4")),
            AudioSpecRule(setOf("ogg", "oga"), setOf("vorbis"), AudioSpec(6, "OGG", "audio/ogg")),
            AudioSpecRule(setOf("opus"), setOf("opus"), AudioSpec(7, "OPUS", "audio/opus")),
            AudioSpecRule(setOf("wma"), setOf("windows media audio"), AudioSpec(8, "WMA", "audio/x-ms-wma")),
            AudioSpecRule(setOf("aiff", "aif"), setOf("aiff"), AudioSpec(9, "AIFF", "audio/aiff"))
        )

        fun buildDownloadUrl(identifier: String, fileName: String): String {
            val encodedId = encodeSegment(identifier.trim())
            val encodedPath = fileName
                .trimStart('/')
                .split('/')
                .filter { it.isNotEmpty() }
                .joinToString("/") { encodeSegment(it) }
            return "https://archive.org/download/$encodedId/$encodedPath"
        }

        private fun encodeSegment(segment: String): String =
            URLEncoder.encode(segment, StandardCharsets.UTF_8.name())
                .replace("+", "%20")
                .replace("%7E", "~")
    }
}
