package com.archivestream.tv.domain.repository

import com.archivestream.tv.domain.model.AppLanguage
import com.archivestream.tv.domain.model.AppTheme
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.ArchiveUserList
import com.archivestream.tv.domain.model.BackupImportMode
import com.archivestream.tv.domain.model.BackupImportSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.RetroFilterIntensity
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.domain.model.ScanlineMode
import com.archivestream.tv.domain.model.SplashStyle
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.model.YearRange
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface CatalogRepository {
    suspend fun getCollectionItems(
        collectionId: String,
        displayLabel: String,
        page: Int = 1,
        rows: Int = 20,
        yearRange: YearRange? = null,
        mediaFilter: MediaKind? = null,
        textFilter: String? = null,
        filters: MediaFilterCriteria = MediaFilterCriteria()
    ): Result<List<ArchiveMediaSummary>>

    suspend fun getSubCollections(
        collectionId: String,
        page: Int = 1,
        rows: Int = 24,
        textFilter: String? = null
    ): Result<List<ArchiveMediaSummary>>

    suspend fun searchMedia(
        query: String,
        page: Int = 1,
        rows: Int = 24,
        yearRange: YearRange? = null,
        collectionsOnly: Boolean = false,
        filters: MediaFilterCriteria = MediaFilterCriteria()
    ): Result<List<ArchiveMediaSummary>>

    suspend fun getMovieDetails(
        identifier: String,
        forceRefresh: Boolean = false
    ): Result<ArchiveMediaDetails>

    suspend fun getSimilarItems(
        identifier: String,
        fallbackCollection: String? = null
    ): Result<List<ArchiveMediaSummary>>

    suspend fun getUserPublicFavorites(
        profileId: String,
        page: Int = 1,
        rows: Int = 24
    ): Result<List<ArchiveMediaSummary>> = Result.success(emptyList())

    /**
     * Looks up items by identifier and returns them in the order given. Identifiers that no longer
     * exist, or are not playable media (texts, images...), are left out.
     */
    suspend fun getItemsByIdentifiers(
        identifiers: List<String>,
        displayLabel: String
    ): Result<List<ArchiveMediaSummary>> = Result.success(emptyList())
}

/** Public lists of an archive.org account, read-only (archive.org has no public write API for them). */
interface UserListsRepository {
    /** Last lists fetched for the current username, shared by Home and Settings. */
    val cachedLists: StateFlow<List<ArchiveUserList>>

    suspend fun fetchPublicLists(username: String): Result<List<ArchiveUserList>>

    suspend fun getListItems(
        list: ArchiveUserList,
        page: Int = 1,
        rows: Int = 20
    ): Result<List<ArchiveMediaSummary>>
}

interface FavoritesRepository {
    fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>>
    fun observeIsFavorite(identifier: String): Flow<Boolean>
    suspend fun toggleLocalFavorite(item: ArchiveMediaSummary)
    suspend fun getPublicUserFavorites(
        username: String,
        page: Int = 1,
        rows: Int = 30
    ): Result<List<ArchiveMediaSummary>>

    fun observeFavoriteCollections(): Flow<List<FavoriteCollection>>
    fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>>
    fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean>
    suspend fun toggleFavoriteCollection(collection: FavoriteCollection)
    suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean)
}

interface RssChannelRepository {
    fun observeSavedChannels(): Flow<List<RssChannel>>
    suspend fun addChannel(title: String?, rawUrlOrCollection: String): Result<RssChannel>
    suspend fun removeChannel(channelId: Long)
    suspend fun fetchChannelItems(channel: RssChannel): Result<List<ArchiveMediaSummary>>
}

interface PreferencesRepository {
    val userPreferences: Flow<UserPreferences>
    suspend fun setPreferredQuality(quality: PlaybackQuality)
    suspend fun setPreferredSubtitle(preference: SubtitlePreference)
    suspend fun setIaUsername(rawUsername: String)
    suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean)
    suspend fun setAppTheme(theme: AppTheme) {}
    suspend fun setScanlineMode(mode: ScanlineMode) {}
    suspend fun setScanlineIntensity(intensity: RetroFilterIntensity) {}
    suspend fun setGpuRetroFiltersEnabled(enabled: Boolean) {}
    suspend fun setHomeRailOrder(orderedKeys: List<String>) {}
    suspend fun setRetroVolumeOsdEnabled(enabled: Boolean) {}
    suspend fun setShowLocalFavoritesOnHome(visible: Boolean) {}
    suspend fun setShowPublicFavoritesOnHome(visible: Boolean) {}
    suspend fun setAutoPlayNextEnabled(enabled: Boolean) {}
    suspend fun setPlayerClockEnabled(enabled: Boolean) {}
    suspend fun setSplashStyle(style: SplashStyle) {}
    suspend fun setAppLanguage(language: AppLanguage) {}
    suspend fun replaceAllPreferences(preferences: UserPreferences) {}
}

interface BackupRepository {
    suspend fun exportBackupJson(): String
    suspend fun importBackupJson(
        rawJson: String,
        mode: BackupImportMode = BackupImportMode.MERGE
    ): Result<BackupImportSummary>
}

interface PlaybackHistoryRepository {
    fun observeContinueWatching(): Flow<List<PlaybackHistoryItem>>
    fun observeAllHistory(): Flow<List<PlaybackHistoryItem>>
    suspend fun getProgress(identifier: String): PlaybackHistoryItem?
    suspend fun saveProgress(
        identifier: String,
        title: String,
        thumbnailUrl: String,
        mediaKind: MediaKind,
        positionMs: Long,
        durationMs: Long,
        fileName: String?,
        trackIndex: Int,
        forceCompleted: Boolean = false
    )
    suspend fun removeItem(identifier: String)
    suspend fun clearAll()
}
