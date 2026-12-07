package com.archivestream.tv.domain.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupModelsTest {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
        coerceInputValues = true
    }

    @Test
    fun `ArchiveStreamBackup round-trips all preferences and user collections cleanly`() {
        val originalPrefs = UserPreferences(
            preferredQuality = PlaybackQuality.P1080,
            preferredSubtitle = SubtitlePreference.ENGLISH,
            iaUsername = "retro_curator",
            hiddenHomeCollectionIds = setOf("etree", "folksoundomy"),
            appTheme = AppTheme.FRUTIGER_AERO,
            scanlineMode = ScanlineMode.BROADCAST_PVM,
            scanlineIntensity = RetroFilterIntensity.STRONG,
            gpuRetroFiltersEnabled = true,
            homeRailOrder = listOf("favorites_local", "curated_vhsvault"),
            retroVolumeOsdEnabled = true,
            showLocalFavoritesOnHome = true,
            showPublicFavoritesOnHome = false,
            splashStyle = SplashStyle.BRAND_SMPTE,
            appLanguage = AppLanguage.PORTUGUESE
        )

        val backup = ArchiveStreamBackup(
            schemaVersion = ArchiveStreamBackup.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = 1_764_430_000_000L,
            appVersion = "4.2.0",
            preferences = BackupPreferencesDto.fromUserPreferences(originalPrefs),
            favoriteItems = listOf(
                BackupFavoriteItemDto(
                    identifier = "night_of_the_living_dead",
                    title = "Night of the Living Dead",
                    year = "1968",
                    mediaKind = MediaKind.VIDEO.name
                )
            ),
            favoriteCollections = listOf(
                BackupFavoriteCollectionDto(
                    collectionId = "classic_cartoons",
                    title = "Animações Clássicas",
                    showOnHome = true
                )
            ),
            rssChannels = listOf(
                BackupRssChannelDto(
                    title = "Film Noir",
                    feedUrl = "https://archive.org/services/collection-rss.php?collection=Film_Noir"
                )
            ),
            playbackHistory = listOf(
                BackupHistoryItemDto(
                    identifier = "night_of_the_living_dead",
                    title = "Night of the Living Dead",
                    positionMs = 120_000L,
                    durationMs = 5_760_000L,
                    isCompleted = false
                )
            )
        )

        val encoded = json.encodeToString(backup)
        val decoded = json.decodeFromString<ArchiveStreamBackup>(encoded)

        assertEquals(ArchiveStreamBackup.CURRENT_SCHEMA_VERSION, decoded.schemaVersion)
        assertEquals(originalPrefs, decoded.preferences.toUserPreferences())
        assertEquals(1, decoded.favoriteItems.size)
        assertEquals("night_of_the_living_dead", decoded.favoriteItems.first().identifier)
        assertEquals(1, decoded.favoriteCollections.size)
        assertTrue(decoded.favoriteCollections.first().showOnHome)
        assertEquals(1, decoded.rssChannels.size)
        assertEquals(1, decoded.playbackHistory.size)
        assertFalse(decoded.playbackHistory.first().isCompleted)
    }

    @Test
    fun `BackupPreferencesDto falls back safely on unknown enum keys and ignores extra JSON fields`() {
        val raw = """
            {
              "schemaVersion": 1,
              "futureField": "ignored",
              "preferences": {
                "preferredQuality": "8k_unknown",
                "preferredSubtitle": "zz",
                "appTheme": "nonexistent-theme",
                "scanlineMode": "unknown-crt",
                "splashStyle": "unknown-splash",
                "appLanguage": "unknown-lang",
                "hiddenHomeCollectionIds": [" etree ", ""],
                "homeRailOrder": ["favorites_local", "favorites_local", " "]
              }
            }
        """.trimIndent()

        val decoded = json.decodeFromString<ArchiveStreamBackup>(raw)
        val prefs = decoded.preferences.toUserPreferences()

        assertEquals(PlaybackQuality.P720, prefs.preferredQuality)
        assertEquals(SubtitlePreference.OFF, prefs.preferredSubtitle)
        assertEquals(AppTheme.CABO_90S, prefs.appTheme)
        assertEquals(ScanlineMode.OFF, prefs.scanlineMode)
        assertEquals(RetroFilterIntensity.MEDIUM, prefs.scanlineIntensity)
        assertFalse(prefs.gpuRetroFiltersEnabled)
        assertEquals(SplashStyle.THEME_ADAPTIVE, prefs.splashStyle)
        assertEquals(AppLanguage.SYSTEM, prefs.appLanguage)
        assertEquals(setOf("etree"), prefs.hiddenHomeCollectionIds)
        assertEquals(listOf("favorites_local"), prefs.homeRailOrder)
    }

    @Test
    fun `BackupPreferencesDto migrates legacy scanline keys and defaults missing intensity`() {
        val raw = """
            {
              "schemaVersion": 1,
              "preferences": {
                "scanlineMode": "vhs-warm"
              }
            }
        """.trimIndent()

        val decoded = json.decodeFromString<ArchiveStreamBackup>(raw)
        val prefs = decoded.preferences.toUserPreferences()

        assertEquals(ScanlineMode.VHS_TAPE, prefs.scanlineMode)
        assertEquals(RetroFilterIntensity.MEDIUM, prefs.scanlineIntensity)
        assertFalse(prefs.gpuRetroFiltersEnabled)
    }
}
