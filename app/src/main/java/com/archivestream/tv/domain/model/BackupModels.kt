package com.archivestream.tv.domain.model

import kotlinx.serialization.Serializable

enum class BackupImportMode {
    MERGE,
    REPLACE
}

data class BackupImportSummary(
    val favoriteItemsCount: Int,
    val favoriteCollectionsCount: Int,
    val rssChannelsCount: Int,
    val historyItemsCount: Int
)

@Serializable
data class ArchiveStreamBackup(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val exportedAtEpochMs: Long = 0L,
    val appVersion: String = "",
    val preferences: BackupPreferencesDto = BackupPreferencesDto(),
    val favoriteItems: List<BackupFavoriteItemDto> = emptyList(),
    val favoriteCollections: List<BackupFavoriteCollectionDto> = emptyList(),
    val rssChannels: List<BackupRssChannelDto> = emptyList(),
    val playbackHistory: List<BackupHistoryItemDto> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

@Serializable
data class BackupPreferencesDto(
    val preferredQuality: String = PlaybackQuality.P720.storageKey,
    val preferredSubtitle: String = SubtitlePreference.OFF.code,
    val iaUsername: String = "",
    val hiddenHomeCollectionIds: List<String> = emptyList(),
    val appTheme: String = AppTheme.CABO_90S.storageKey,
    val scanlineMode: String = ScanlineMode.OFF.storageKey,
    val scanlineIntensity: String = RetroFilterIntensity.MEDIUM.storageKey,
    val gpuRetroFiltersEnabled: Boolean = false,
    val homeRailOrder: List<String> = emptyList(),
    val retroVolumeOsdEnabled: Boolean = false,
    val showLocalFavoritesOnHome: Boolean = true,
    val showPublicFavoritesOnHome: Boolean = true,
    val autoPlayNextEnabled: Boolean = true,
    val playerClockEnabled: Boolean = true,
    val splashStyle: String = SplashStyle.THEME_ADAPTIVE.storageKey,
    val appLanguage: String = AppLanguage.SYSTEM.storageKey
) {
    fun toUserPreferences(): UserPreferences = UserPreferences(
        preferredQuality = PlaybackQuality.fromKey(preferredQuality),
        preferredSubtitle = SubtitlePreference.fromCode(preferredSubtitle),
        iaUsername = iaUsername,
        hiddenHomeCollectionIds = hiddenHomeCollectionIds
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toSet(),
        appTheme = AppTheme.fromKey(appTheme),
        scanlineMode = ScanlineMode.fromKey(scanlineMode),
        scanlineIntensity = RetroFilterIntensity.fromKey(scanlineIntensity),
        gpuRetroFiltersEnabled = gpuRetroFiltersEnabled,
        homeRailOrder = homeRailOrder
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .distinct(),
        retroVolumeOsdEnabled = retroVolumeOsdEnabled,
        showLocalFavoritesOnHome = showLocalFavoritesOnHome,
        showPublicFavoritesOnHome = showPublicFavoritesOnHome,
        autoPlayNextEnabled = autoPlayNextEnabled,
        playerClockEnabled = playerClockEnabled,
        splashStyle = SplashStyle.fromKey(splashStyle),
        appLanguage = AppLanguage.fromKey(appLanguage)
    )

    companion object {
        fun fromUserPreferences(prefs: UserPreferences): BackupPreferencesDto = BackupPreferencesDto(
            preferredQuality = prefs.preferredQuality.storageKey,
            preferredSubtitle = prefs.preferredSubtitle.code,
            iaUsername = prefs.iaUsername,
            hiddenHomeCollectionIds = prefs.hiddenHomeCollectionIds.sorted(),
            appTheme = prefs.appTheme.storageKey,
            scanlineMode = prefs.scanlineMode.storageKey,
            scanlineIntensity = prefs.scanlineIntensity.storageKey,
            gpuRetroFiltersEnabled = prefs.gpuRetroFiltersEnabled,
            homeRailOrder = prefs.homeRailOrder,
            retroVolumeOsdEnabled = prefs.retroVolumeOsdEnabled,
            showLocalFavoritesOnHome = prefs.showLocalFavoritesOnHome,
            showPublicFavoritesOnHome = prefs.showPublicFavoritesOnHome,
            autoPlayNextEnabled = prefs.autoPlayNextEnabled,
            playerClockEnabled = prefs.playerClockEnabled,
            splashStyle = prefs.splashStyle.storageKey,
            appLanguage = prefs.appLanguage.storageKey
        )
    }
}

@Serializable
data class BackupFavoriteItemDto(
    val identifier: String,
    val title: String,
    val year: String? = null,
    val synopsis: String = "",
    val primaryCollection: String = "",
    val thumbnailUrl: String = "",
    val mediaKind: String = MediaKind.VIDEO.name,
    val addedAtEpochMs: Long = 0L
)

@Serializable
data class BackupFavoriteCollectionDto(
    val collectionId: String,
    val title: String,
    val description: String = "",
    val thumbnailUrl: String = "",
    val showOnHome: Boolean = false,
    val addedAtEpochMs: Long = 0L
)

@Serializable
data class BackupRssChannelDto(
    val title: String,
    val feedUrl: String,
    val addedAtEpochMs: Long = 0L
)

@Serializable
data class BackupHistoryItemDto(
    val identifier: String,
    val title: String,
    val thumbnailUrl: String = "",
    val mediaKind: String = MediaKind.VIDEO.name,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val fileName: String? = null,
    val trackIndex: Int = 0,
    val isCompleted: Boolean = false,
    val updatedAtEpochMs: Long = 0L
)
