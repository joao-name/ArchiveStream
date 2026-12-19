package com.archivestream.tv.domain.model

enum class PlaybackQuality(val targetHeight: Int, val storageKey: String) {
    P1080(1080, "1080p"),
    P720(720, "720p");

    companion object {
        fun fromKey(key: String?): PlaybackQuality =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: P720
    }
}

enum class SubtitlePreference(val code: String) {
    PORTUGUESE("pt"),
    ENGLISH("en"),
    OFF("off");

    companion object {
        fun fromCode(code: String?): SubtitlePreference =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: OFF
    }
}

enum class AppLanguage(val storageKey: String) {
    SYSTEM("system"),
    ENGLISH("en"),
    PORTUGUESE("pt");

    companion object {
        fun fromKey(key: String?): AppLanguage =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}

enum class AppThemeGroup {
    CABLE_SATELLITE,
    DVR_PPV,
    CRT_BROADCAST,
    OS_RETRO_DIGITAL
}

enum class AppTheme(
    val storageKey: String,
    val firmwareBadge: String,
    val group: AppThemeGroup,
    val isLight: Boolean = false,
    val isMonospace: Boolean = false
) {
    // Grupo 1 — TV a Cabo & Satélite (12)
    CABO_90S("cabo-90s", "DIGITAL BOX v4.2", AppThemeGroup.CABLE_SATELLITE),
    SATELLITE_2000("satellite-2000", "SAT-DIGITAL 2000", AppThemeGroup.CABLE_SATELLITE),
    CABLE_CRIMSON("cable-crimson", "RUBI-BOX DIGITAL v6.0", AppThemeGroup.CABLE_SATELLITE),
    SKY_BRASIL_2000("sky-brasil-2000", "NUVEM BRASIL • 2000", AppThemeGroup.CABLE_SATELLITE),
    DIRECTV_HD_2008("directv-hd-2008", "DIRETOTV HD • 2008", AppThemeGroup.CABLE_SATELLITE),
    SAT_AQUA_2003("sat-aqua-2003", "SAT-TEAL • 2003", AppThemeGroup.CABLE_SATELLITE),
    PREVUE_CLASSIC("prevue-classic", "CUEVUE GUIDE • 24H", AppThemeGroup.CABLE_SATELLITE),
    DTV_EMERALD_2000("dtv-emerald-2000", "DTV CLASSIC • 2000", AppThemeGroup.CABLE_SATELLITE),
    RCA_JADE_2004("rca-jade-2004", "ARC GUIDE • 2004", AppThemeGroup.CABLE_SATELLITE),
    PROGRAM_GUIDE_2005("program-guide-2005", "PROG GUIDE • 2005", AppThemeGroup.CABLE_SATELLITE),
    DTV_MIDNIGHT_2005("dtv-midnight-2005", "DTV BANNER • 2005", AppThemeGroup.CABLE_SATELLITE),
    TVGUIDE_SILVER_2006("tvguide-silver-2006", "TUBE GUIDE • 2006", AppThemeGroup.CABLE_SATELLITE, isLight = true),

    // Grupo 2 — DVR, TV Interativa & Cinema (6)
    TIVO_CLASSIC_2001("tivo-classic-2001", "TEVO DVR • 2001", AppThemeGroup.DVR_PPV),
    TIVO_STEEL_2001("tivo-steel-2001", "TEVO GUIDE • 2001", AppThemeGroup.DVR_PPV),
    WEBTV_DISH_2000("webtv-dish-2000", "TEIATV PLUS • 2000", AppThemeGroup.DVR_PPV),
    ULTIMATETV_SLATE_2002("ultimatetv-slate-2002", "PENULTIMATV • 2002", AppThemeGroup.DVR_PPV),
    DTV_TIVO_PPV_2001("dtv-tivo-ppv-2001", "DIRETOTV PPV • 2001", AppThemeGroup.DVR_PPV),
    PPV_GOLD("ppv-gold", "PPV CINEMA • SURROUND 5.1", AppThemeGroup.DVR_PPV),

    // Grupo 3 — Telas CRT, VHS & Teletexto (3)
    TELETEXT_GREEN("teletext-green", "TELETEXT P100 • ZEEFAX", AppThemeGroup.CRT_BROADCAST, isMonospace = true),
    VHS_BLUE("vhs-blue", "VHS HI-FI • SP AUTO", AppThemeGroup.CRT_BROADCAST, isMonospace = true),
    AMBER_STUDIO("amber-studio", "BROADCAST MON • CH-A", AppThemeGroup.CRT_BROADCAST, isMonospace = true),

    // Grupo 4 — Sistemas, Players & Estéticas Retrô (9)
    WIN95("win95", "SHELL95 • 4.0", AppThemeGroup.OS_RETRO_DIGITAL, isLight = true),
    MACOS_AQUA("macos-aqua", "PERA OS • 10.2", AppThemeGroup.OS_RETRO_DIGITAL, isLight = true),
    WMP_9("wmp-9", "VMP 10 • DIGITAL MEDIA", AppThemeGroup.OS_RETRO_DIGITAL),
    MPC_HC("mpc-hc", "VMP CLASSIC • v6.4.9", AppThemeGroup.OS_RETRO_DIGITAL, isLight = true),
    MEDIA_CENTER_AERO("media-center-aero", "MEDIA CENTER HD • 720p", AppThemeGroup.OS_RETRO_DIGITAL),
    FRUTIGER_AERO("frutiger-aero", "AERO GLASS • 2007", AppThemeGroup.OS_RETRO_DIGITAL),
    GENX_SOFT_CLUB("genx-soft-club", "SOFT CLUB • 1999", AppThemeGroup.OS_RETRO_DIGITAL),
    Y2K_CHROME("y2k-chrome", "Y2K CYBER • 2000", AppThemeGroup.OS_RETRO_DIGITAL),
    SKEUOMORPHISM("skeuomorphism", "SKEUO HD • LEATHER", AppThemeGroup.OS_RETRO_DIGITAL);

    companion object {
        fun fromKey(key: String?): AppTheme =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: CABO_90S
    }
}

enum class SplashStyle(val storageKey: String) {
    BRAND_SMPTE("brand-smpte"),
    THEME_ADAPTIVE("theme-adaptive");

    companion object {
        fun fromKey(key: String?): SplashStyle =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: THEME_ADAPTIVE
    }
}

enum class ThemeSplashArchetype {
    DECODER_EPG,
    PHOSPHOR_VCR,
    DVR_CINEMA,
    CLASSIC_WIN32,
    AERO_AQUA,
    Y2K_SOFTCLUB
}

fun AppTheme.splashArchetype(): ThemeSplashArchetype = when (this) {
    AppTheme.CABO_90S,
    AppTheme.SATELLITE_2000,
    AppTheme.CABLE_CRIMSON,
    AppTheme.PREVUE_CLASSIC,
    AppTheme.DIRECTV_HD_2008,
    AppTheme.RCA_JADE_2004,
    AppTheme.SAT_AQUA_2003,
    AppTheme.PROGRAM_GUIDE_2005,
    AppTheme.DTV_EMERALD_2000,
    AppTheme.DTV_MIDNIGHT_2005,
    AppTheme.SKY_BRASIL_2000,
    AppTheme.TVGUIDE_SILVER_2006,
    AppTheme.WEBTV_DISH_2000,
    AppTheme.ULTIMATETV_SLATE_2002 -> ThemeSplashArchetype.DECODER_EPG

    AppTheme.TELETEXT_GREEN,
    AppTheme.VHS_BLUE,
    AppTheme.AMBER_STUDIO -> ThemeSplashArchetype.PHOSPHOR_VCR

    AppTheme.PPV_GOLD,
    AppTheme.TIVO_CLASSIC_2001,
    AppTheme.TIVO_STEEL_2001,
    AppTheme.DTV_TIVO_PPV_2001,
    AppTheme.SKEUOMORPHISM -> ThemeSplashArchetype.DVR_CINEMA

    AppTheme.WIN95,
    AppTheme.MPC_HC -> ThemeSplashArchetype.CLASSIC_WIN32

    AppTheme.MACOS_AQUA,
    AppTheme.MEDIA_CENTER_AERO,
    AppTheme.FRUTIGER_AERO,
    AppTheme.WMP_9 -> ThemeSplashArchetype.AERO_AQUA

    AppTheme.Y2K_CHROME,
    AppTheme.GENX_SOFT_CLUB -> ThemeSplashArchetype.Y2K_SOFTCLUB
}

enum class VaultButtonShapeStyle {
    SHARP,
    SOFT_RECT,
    PILL
}

fun AppTheme.buttonShapeStyle(): VaultButtonShapeStyle = when (this) {
    AppTheme.TELETEXT_GREEN,
    AppTheme.VHS_BLUE,
    AppTheme.AMBER_STUDIO,
    AppTheme.WIN95,
    AppTheme.MPC_HC -> VaultButtonShapeStyle.SHARP

    AppTheme.MACOS_AQUA,
    AppTheme.FRUTIGER_AERO,
    AppTheme.MEDIA_CENTER_AERO,
    AppTheme.WMP_9,
    AppTheme.Y2K_CHROME,
    AppTheme.GENX_SOFT_CLUB -> VaultButtonShapeStyle.PILL

    else -> VaultButtonShapeStyle.SOFT_RECT
}

enum class RetroFilterIntensity(
    val storageKey: String,
    val multiplier: Float
) {
    SUBTLE("subtle", 0.65f),
    MEDIUM("medium", 1.0f),
    STRONG("strong", 1.35f);

    fun step(delta: Int): RetroFilterIntensity {
        val list = entries
        return list[(ordinal + delta).coerceIn(0, list.lastIndex)]
    }

    companion object {
        fun fromKey(key: String?): RetroFilterIntensity =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: MEDIUM
    }
}

enum class ScanlineMode(
    val storageKey: String,
    val shaderModeId: Int,
    val shortBadge: String,
    val osdStampText: String,
    val vignetteAlpha: Float,
    val tintColorArgb: Long = 0L,
    val usesGpuShader: Boolean = false,
    val legacyKeys: Set<String> = emptySet()
) {
    OFF("off", 0, "OFF", "", 0f, usesGpuShader = false),
    SCANLINE_240P_PX("scanline-240p-px", 0, "SL 240p", "SCANLINES · 240p", 0f, usesGpuShader = false, legacyKeys = setOf("240p")),
    SCANLINE_480I_PX("scanline-480i-px", 0, "SL FINE", "SCANLINES · FINE", 0f, usesGpuShader = false),
    SCANLINE_RGB_PX("scanline-rgb-px", 0, "SL RGB", "SCANLINES · RGB", 0f, usesGpuShader = false),
    CRT_TV_480I("crt-480i", 1, "CRT 90s", "AV1 · TV 90s", 0.34f, 0x0C_FFA854L, usesGpuShader = true, legacyKeys = setOf("shadow-mask", "slot-mask", "480i")),
    ARCADE_CRT_80S("arcade-80s", 2, "ARCADE", "ARCADE · 15kHz", 0.32f, 0L, usesGpuShader = true),
    VHS_TAPE("vhs-tape", 3, "VHS", "PLAY ▶ SP · VHS", 0.36f, 0x16_FF9E3DL, usesGpuShader = true, legacyKeys = setOf("vhs-warm")),
    RF_ANTENNA("rf-antenna", 4, "RF VHF", "CH 03 · VHF", 0.30f, 0x10_FFB060L, usesGpuShader = true),
    PHOSPHOR_GREEN("phosphor-green", 5, "P39", "MON P39 · MONO", 0.38f, 0x55_19FF4AL, usesGpuShader = true),
    PHOSPHOR_AMBER("phosphor-amber", 6, "AMBER", "MON P3 · AMBER", 0.38f, 0x55_FF9B1AL, usesGpuShader = true),
    CINEMA_16MM("cinema-16mm", 7, "16MM", "16MM · REEL 01", 0.44f, 0x3A_D4C4A8L, usesGpuShader = true),
    FILM_70S_COLOR("film-70s", 8, "70s FILM", "SUPER 8 · 24FPS", 0.36f, 0x1C_FF9E44L, usesGpuShader = true),
    BROADCAST_PVM("broadcast-pvm", 9, "PVM", "LINE A · RGB", 0.22f, 0L, usesGpuShader = true, legacyKeys = setOf("sony-pvm", "rgb"));

    fun next(): ScanlineMode {
        val list = entries
        return list[(ordinal + 1) % list.size]
    }

    companion object {
        fun fromKey(key: String?): ScanlineMode {
            val clean = key?.trim()?.lowercase() ?: return OFF
            return entries.firstOrNull { mode ->
                mode.storageKey.equals(clean, ignoreCase = true) ||
                    mode.legacyKeys.any { it.equals(clean, ignoreCase = true) }
            } ?: OFF
        }
    }
}

enum class MediaKind {
    VIDEO,
    AUDIO,
    COLLECTION;

    companion object {
        fun fromArchiveMediaType(raw: String?): MediaKind = when (raw?.trim()?.lowercase()) {
            "collection", "account" -> COLLECTION
            "audio", "etree" -> AUDIO
            else -> VIDEO
        }
    }
}

data class YearRange(
    val startYear: Int? = null,
    val endYear: Int? = null
) {
    val isActive: Boolean
        get() = startYear != null || endYear != null

    fun toSolrClause(): String? {
        if (!isActive) return null
        val start = startYear?.toString() ?: "*"
        val end = endYear?.toString() ?: "*"
        return "year:[$start TO $end]"
    }
}

enum class YearRangePreset(val range: YearRange) {
    ALL(YearRange(null, null)),
    PRE_1970(YearRange(1890, 1969)),
    SEVENTIES(YearRange(1970, 1979)),
    EIGHTIES(YearRange(1980, 1989)),
    NINETIES(YearRange(1990, 1999)),
    TWO_THOUSANDS_PLUS(YearRange(2000, 2026))
}

data class MediaFilterCriteria(
    val yearRange: YearRange = YearRange(),
    val collection: String = "",
    val subject: String = "",
    val language: String = "",
    val creator: String = "",
    val mediaKind: MediaKind? = null
) {
    val isActive: Boolean
        get() = yearRange.isActive ||
            collection.isNotBlank() ||
            subject.isNotBlank() ||
            language.isNotBlank() ||
            creator.isNotBlank() ||
            mediaKind != null

    val activeCount: Int
        get() = listOf(
            yearRange.isActive,
            collection.isNotBlank(),
            subject.isNotBlank(),
            language.isNotBlank(),
            creator.isNotBlank(),
            mediaKind != null
        ).count { it }

    fun toSolrClauses(includeCollection: Boolean = true): List<String> {
        val clauses = mutableListOf<String>()
        yearRange.toSolrClause()?.let { clauses += it }
        if (includeCollection) {
            sanitizeSolrToken(collection)?.let { clauses += "collection:($it)" }
        }
        sanitizeSolrToken(subject)?.let { clauses += "subject:($it)" }
        sanitizeSolrToken(language)?.let { clauses += "language:($it)" }
        sanitizeSolrToken(creator)?.let { clauses += "creator:($it)" }
        return clauses
    }

    companion object {
        fun sanitizeSolrToken(raw: String): String? {
            val cleaned = raw.trim()
                .replace(Regex("[()\\[\\]{}\"^~?:\\\\]"), " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            return cleaned.takeIf { it.isNotEmpty() }
        }
    }
}

fun <T> sortHomeRailsByOrder(
    items: List<T>,
    savedOrder: List<String>,
    keySelector: (T) -> String
): List<T> {
    if (savedOrder.isEmpty() || items.size <= 1) return items
    val indexByKey = savedOrder.withIndex().associate { (idx, key) -> key to idx }
    return items.withIndex()
        .sortedWith(
            compareBy<IndexedValue<T>>(
                { indexByKey[keySelector(it.value)] ?: Int.MAX_VALUE },
                { it.index }
            )
        )
        .map { it.value }
}

data class UserPreferences(
    val preferredQuality: PlaybackQuality = PlaybackQuality.P720,
    val preferredSubtitle: SubtitlePreference = SubtitlePreference.OFF,
    val iaUsername: String = "",
    val hiddenHomeCollectionIds: Set<String> = emptySet(),
    val appTheme: AppTheme = AppTheme.CABO_90S,
    val scanlineMode: ScanlineMode = ScanlineMode.OFF,
    val scanlineIntensity: RetroFilterIntensity = RetroFilterIntensity.MEDIUM,
    val gpuRetroFiltersEnabled: Boolean = false,
    val homeRailOrder: List<String> = emptyList(),
    val retroVolumeOsdEnabled: Boolean = false,
    val showLocalFavoritesOnHome: Boolean = true,
    val showPublicFavoritesOnHome: Boolean = true,
    val autoPlayNextEnabled: Boolean = true,
    val playerClockEnabled: Boolean = true,
    val splashStyle: SplashStyle = SplashStyle.THEME_ADAPTIVE,
    val appLanguage: AppLanguage = AppLanguage.SYSTEM
)

data class ArchiveMediaSummary(
    val identifier: String,
    val title: String,
    val year: String?,
    val cleanSynopsis: String,
    val primaryCollection: String,
    val thumbnailUrl: String,
    val isFromRss: Boolean = false,
    val mediaKind: MediaKind = MediaKind.VIDEO,
    val collections: List<String> = emptyList(),
    val subjects: List<String> = emptyList(),
    val creators: List<String> = emptyList()
)

data class FilterFacetOptions(
    val collections: List<String> = emptyList(),
    val subjects: List<String> = emptyList(),
    val creators: List<String> = emptyList()
) {
    val hasAny: Boolean
        get() = collections.isNotEmpty() || subjects.isNotEmpty() || creators.isNotEmpty()
}

private val GENERIC_FACET_COLLECTIONS = setOf(
    "movies",
    "audio",
    "etree",
    "opensource_movies",
    "opensource_audio",
    "community_video",
    "community_audio",
    "additional_collections"
)

private val NON_NAVIGABLE_COLLECTIONS = GENERIC_FACET_COLLECTIONS + "users"
private val FACET_WHITESPACE_REGEX = Regex("\\s+")

private fun isMeaningfulCollectionKey(key: String, excludedKey: String?): Boolean =
    key != excludedKey && key !in NON_NAVIGABLE_COLLECTIONS && !key.startsWith("fav-")

fun filterMeaningfulCollections(
    collections: List<String>,
    excludeId: String? = null,
    limit: Int = 4
): List<String> {
    if (collections.isEmpty() || limit <= 0) return emptyList()
    val excludedKey = excludeId?.trim()?.lowercase()
    return collections
        .asSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .filter { isMeaningfulCollectionKey(it.lowercase(), excludedKey) }
        .distinctBy { it.lowercase() }
        .take(limit)
        .toList()
}

fun extractFilterFacets(
    items: List<ArchiveMediaSummary>,
    limit: Int = 10
): FilterFacetOptions {
    if (items.isEmpty() || limit <= 0) return FilterFacetOptions()

    return FilterFacetOptions(
        collections = rankFacetValues(
            rawValues = items.asSequence().flatMap { it.collections.asSequence() },
            limit = limit,
            excludeGenericCollections = true
        ),
        subjects = rankFacetValues(
            rawValues = items.asSequence().flatMap { it.subjects.asSequence() },
            limit = limit
        ),
        creators = rankFacetValues(
            rawValues = items.asSequence().flatMap { it.creators.asSequence() },
            limit = limit
        )
    )
}

private fun rankFacetValues(
    rawValues: Sequence<String>,
    limit: Int,
    excludeGenericCollections: Boolean = false
): List<String> {
    val counts = LinkedHashMap<String, Pair<String, Int>>()
    rawValues
        .mapNotNull { normalizeFacetToken(it, excludeGenericCollections) }
        .forEach { incrementFacetCount(counts, it) }

    return counts.values
        .sortedWith(compareByDescending<Pair<String, Int>> { it.second }.thenBy { it.first.lowercase() })
        .take(limit)
        .map { it.first }
}

private fun normalizeFacetToken(raw: String, excludeGenericCollections: Boolean): String? {
    val cleaned = raw.trim().replace(FACET_WHITESPACE_REGEX, " ")
    if (cleaned.length !in 2..48) return null
    if (excludeGenericCollections && isExcludedFacetCollection(cleaned.lowercase())) return null
    return cleaned
}

private fun isExcludedFacetCollection(key: String): Boolean =
    key in GENERIC_FACET_COLLECTIONS || key.startsWith("fav-")

private fun incrementFacetCount(counts: LinkedHashMap<String, Pair<String, Int>>, token: String) {
    val key = token.lowercase()
    val existing = counts[key]
    counts[key] = if (existing == null) token to 1 else existing.first to (existing.second + 1)
}

data class ArchiveFileEntry(
    val name: String,
    val source: String? = null,
    val format: String? = null,
    val title: String? = null,
    val track: String? = null,
    val width: Int? = null,
    val height: Int? = null,
    val durationSeconds: Double? = null,
    val sizeBytes: Long? = null
)

data class ArchiveMediaDetails(
    val identifier: String,
    val title: String,
    val year: String?,
    val creator: String?,
    val uploader: String? = null,
    val runtimeFormatted: String?,
    val cleanSynopsis: String,
    val collections: List<String>,
    val thumbnailUrl: String,
    val mediaKind: MediaKind = MediaKind.VIDEO,
    val files: List<ArchiveFileEntry>
) {
    val uploaderDisplayName: String?
        get() = formatUploaderDisplayName(uploader)

    val uploaderProfileId: String?
        get() = buildUploaderProfileId(uploader)

    companion object {
        const val UPLOADER_PREFIX = "uploader:"

        fun formatUploaderDisplayName(rawUploader: String?): String? {
            val clean = rawUploader?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            val withoutPrefix = if (clean.startsWith(UPLOADER_PREFIX, ignoreCase = true)) {
                clean.substring(UPLOADER_PREFIX.length).trim()
            } else {
                clean
            }
            if (withoutPrefix.isEmpty()) return null
            return when {
                withoutPrefix.startsWith("@") -> withoutPrefix
                withoutPrefix.contains("@") -> withoutPrefix.substringBefore("@").trim().ifEmpty { withoutPrefix }
                else -> withoutPrefix
            }
        }

        fun buildUploaderProfileId(rawUploader: String?): String? {
            val clean = rawUploader?.trim()?.takeIf { it.isNotEmpty() } ?: return null
            return when {
                clean.startsWith(UPLOADER_PREFIX, ignoreCase = true) -> clean
                clean.startsWith("@") -> clean
                else -> "$UPLOADER_PREFIX$clean"
            }
        }
    }
}

data class SubtitleTrack(
    val id: String,
    val url: String,
    val mimeType: String,
    val languageCode: String,
    val label: String,
    val isDefault: Boolean
)

data class SelectedStream(
    val identifier: String,
    val videoUrl: String,
    val fileName: String,
    val formatBadge: String,
    val resolutionBadge: String?,
    val subtitles: List<SubtitleTrack>,
    val isOriginalFallback: Boolean,
    val durationSeconds: Double? = null,
    val sizeBytes: Long? = null,
    val title: String? = null
) {
    val displayTitle: String
        get() = title?.trim()?.takeIf { it.isNotEmpty() }
            ?: fileName
                .substringAfterLast('/')
                .substringBeforeLast('.')
                .replace('_', ' ')
                .trim()
                .ifEmpty { fileName }
}

data class AudioTrackItem(
    val id: String,
    val title: String,
    val fileName: String,
    val streamUrl: String,
    val formatBadge: String,
    val mimeType: String,
    val durationSeconds: Double?,
    val trackNumber: Int
)

sealed interface StreamSelectionResult {
    data class VideoSuccess(
        val stream: SelectedStream,
        val availableVideos: List<SelectedStream> = listOf(stream)
    ) : StreamSelectionResult
    data class AudioPlaylistSuccess(
        val identifier: String,
        val formatBadge: String,
        val tracks: List<AudioTrackItem>
    ) : StreamSelectionResult
    data class UnsupportedFormat(val availableFormats: List<String>) : StreamSelectionResult
}

data class CuratedCollectionSpec(
    val collectionId: String,
    val codeBadge: String,
    val defaultTitle: String
)

data class FavoriteCollection(
    val collectionId: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val showOnHome: Boolean
)

/**
 * A public list from an archive.org account ("Lists" tab of `archive.org/details/@username`).
 * [identifiers] keeps the order the list has on archive.org, without duplicates.
 */
data class ArchiveUserList(
    val id: Long,
    val username: String,
    val name: String,
    val description: String,
    val identifiers: List<String>
) {
    val homeRailKey: String get() = homeRailKeyFor(id)

    companion object {
        const val HOME_RAIL_KEY_PREFIX = "ialist_"

        fun homeRailKeyFor(listId: Long): String = "$HOME_RAIL_KEY_PREFIX$listId"
    }
}

data class RssChannel(
    val id: Long,
    val title: String,
    val feedUrl: String
)

data class PlaybackHistoryItem(
    val identifier: String,
    val title: String,
    val thumbnailUrl: String,
    val mediaKind: MediaKind,
    val positionMs: Long,
    val durationMs: Long,
    val fileName: String? = null,
    val trackIndex: Int = 0,
    val isCompleted: Boolean = false,
    val updatedAtEpochMs: Long = 0L
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f

    val isResumeCandidate: Boolean
        get() = !isCompleted && positionMs >= 10_000L

    fun toSummary(collectionLabel: String): ArchiveMediaSummary = ArchiveMediaSummary(
        identifier = identifier,
        title = title,
        year = null,
        cleanSynopsis = "",
        primaryCollection = collectionLabel,
        thumbnailUrl = thumbnailUrl,
        isFromRss = false,
        mediaKind = mediaKind
    )

    companion object {
        fun shouldMarkCompleted(positionMs: Long, durationMs: Long): Boolean {
            if (durationMs <= 0L) return false
            return positionMs.toFloat() / durationMs.toFloat() >= 0.92f
        }
    }
}
