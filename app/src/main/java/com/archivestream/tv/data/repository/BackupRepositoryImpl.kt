package com.archivestream.tv.data.repository

import androidx.room.withTransaction
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.data.local.db.ArchiveStreamDatabase
import com.archivestream.tv.data.local.db.FavoriteCollectionDao
import com.archivestream.tv.data.local.db.FavoriteCollectionEntity
import com.archivestream.tv.data.local.db.FavoriteDao
import com.archivestream.tv.data.local.db.FavoriteEntity
import com.archivestream.tv.data.local.db.PlaybackHistoryDao
import com.archivestream.tv.data.local.db.PlaybackHistoryEntity
import com.archivestream.tv.data.local.db.RssChannelDao
import com.archivestream.tv.data.local.db.RssChannelEntity
import com.archivestream.tv.domain.model.ArchiveStreamBackup
import com.archivestream.tv.domain.model.BackupFavoriteCollectionDto
import com.archivestream.tv.domain.model.BackupFavoriteItemDto
import com.archivestream.tv.domain.model.BackupHistoryItemDto
import com.archivestream.tv.domain.model.BackupImportMode
import com.archivestream.tv.domain.model.BackupImportSummary
import com.archivestream.tv.domain.model.BackupPreferencesDto
import com.archivestream.tv.domain.model.BackupRssChannelDto
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.repository.BackupRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.util.isPortugueseLocale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Singleton
class BackupRepositoryImpl @Inject constructor(
    private val database: ArchiveStreamDatabase,
    private val preferencesRepository: PreferencesRepository,
    private val favoriteDao: FavoriteDao,
    private val favoriteCollectionDao: FavoriteCollectionDao,
    private val rssChannelDao: RssChannelDao,
    private val playbackHistoryDao: PlaybackHistoryDao
) : BackupRepository {

    private val backupJson = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
        isLenient = true
        coerceInputValues = true
    }

    override suspend fun exportBackupJson(): String {
        val prefs = preferencesRepository.userPreferences.first()
        val favItems = favoriteDao.getAll().map { entity ->
            BackupFavoriteItemDto(
                identifier = entity.identifier,
                title = entity.title,
                year = entity.year,
                synopsis = entity.synopsis,
                primaryCollection = entity.primaryCollection,
                thumbnailUrl = entity.thumbnailUrl,
                mediaKind = entity.mediaKind,
                addedAtEpochMs = entity.addedAtEpochMs
            )
        }
        val favCollections = favoriteCollectionDao.getAll().map { entity ->
            BackupFavoriteCollectionDto(
                collectionId = entity.collectionId,
                title = entity.title,
                description = entity.description,
                thumbnailUrl = entity.thumbnailUrl,
                showOnHome = entity.showOnHome,
                addedAtEpochMs = entity.addedAtEpochMs
            )
        }
        val rssChannels = rssChannelDao.getAll().map { entity ->
            BackupRssChannelDto(
                title = entity.title,
                feedUrl = entity.feedUrl,
                addedAtEpochMs = entity.addedAtEpochMs
            )
        }
        val history = playbackHistoryDao.getAll().map { entity ->
            BackupHistoryItemDto(
                identifier = entity.identifier,
                title = entity.title,
                thumbnailUrl = entity.thumbnailUrl,
                mediaKind = entity.mediaKind,
                positionMs = entity.positionMs,
                durationMs = entity.durationMs,
                fileName = entity.fileName,
                trackIndex = entity.trackIndex,
                isCompleted = entity.isCompleted,
                updatedAtEpochMs = entity.updatedAtEpochMs
            )
        }

        val payload = ArchiveStreamBackup(
            schemaVersion = ArchiveStreamBackup.CURRENT_SCHEMA_VERSION,
            exportedAtEpochMs = System.currentTimeMillis(),
            appVersion = BuildConfig.VERSION_NAME,
            preferences = BackupPreferencesDto.fromUserPreferences(prefs),
            favoriteItems = favItems,
            favoriteCollections = favCollections,
            rssChannels = rssChannels,
            playbackHistory = history
        )
        return backupJson.encodeToString(payload)
    }

    override suspend fun importBackupJson(
        rawJson: String,
        mode: BackupImportMode
    ): Result<BackupImportSummary> = runCatching {
        executeImportBackup(rawJson, mode)
    }

    private suspend fun executeImportBackup(
        rawJson: String,
        mode: BackupImportMode
    ): BackupImportSummary {
        val trimmed = rawJson.trim()
        val pt = isPortugueseLocale()
        require(trimmed.isNotEmpty()) {
            if (pt) "Arquivo de backup vazio." else "Backup file is empty."
        }

        val parsed = backupJson.decodeFromString<ArchiveStreamBackup>(trimmed)
        require(parsed.schemaVersion in 1..ArchiveStreamBackup.CURRENT_SCHEMA_VERSION) {
            if (pt) {
                "Versão de backup não suportada (v${parsed.schemaVersion})."
            } else {
                "Unsupported backup version (v${parsed.schemaVersion})."
            }
        }

        val now = System.currentTimeMillis()
        preferencesRepository.replaceAllPreferences(parsed.preferences.toUserPreferences())

        return database.withTransaction {
            importBackupEntities(parsed, mode, now)
        }
    }

    private suspend fun importBackupEntities(
        parsed: ArchiveStreamBackup,
        mode: BackupImportMode,
        now: Long
    ): BackupImportSummary {
        if (mode == BackupImportMode.REPLACE) {
            clearAllBackupTables()
        }
        return BackupImportSummary(
            favoriteItemsCount = importFavoriteItems(parsed.favoriteItems, now),
            favoriteCollectionsCount = importFavoriteCollections(parsed.favoriteCollections, now),
            rssChannelsCount = importRssChannels(parsed.rssChannels, now),
            historyItemsCount = importPlaybackHistory(parsed.playbackHistory, now)
        )
    }

    private suspend fun clearAllBackupTables() {
        favoriteDao.clearAll()
        favoriteCollectionDao.clearAll()
        rssChannelDao.clearAll()
        playbackHistoryDao.clearAll()
    }

    private suspend fun importFavoriteItems(
        items: List<BackupFavoriteItemDto>,
        now: Long
    ): Int {
        var count = 0
        for (dto in items) {
            val entity = dto.toFavoriteEntityOrNull(now) ?: continue
            favoriteDao.upsert(entity)
            count++
        }
        return count
    }

    private suspend fun importFavoriteCollections(
        collections: List<BackupFavoriteCollectionDto>,
        now: Long
    ): Int {
        var count = 0
        for (dto in collections) {
            val entity = dto.toFavoriteCollectionEntityOrNull(now) ?: continue
            favoriteCollectionDao.upsert(entity)
            count++
        }
        return count
    }

    private suspend fun importRssChannels(
        channels: List<BackupRssChannelDto>,
        now: Long
    ): Int {
        var count = 0
        for (dto in channels) {
            val url = dto.feedUrl.trim()
            if (url.isEmpty() || rssChannelDao.findByUrl(url) != null) continue
            rssChannelDao.insert(
                RssChannelEntity(
                    title = dto.title.ifBlank { if (isPortugueseLocale()) "Canal RSS" else "RSS Channel" },
                    feedUrl = url,
                    addedAtEpochMs = dto.addedAtEpochMs.takeIf { it > 0L } ?: now
                )
            )
            count++
        }
        return count
    }

    private suspend fun importPlaybackHistory(
        history: List<BackupHistoryItemDto>,
        now: Long
    ): Int {
        var count = 0
        for (dto in history) {
            val entity = dto.toPlaybackHistoryEntityOrNull(now) ?: continue
            playbackHistoryDao.upsert(entity)
            count++
        }
        return count
    }

    private fun BackupFavoriteItemDto.toFavoriteEntityOrNull(now: Long): FavoriteEntity? {
        val id = identifier.trim()
        if (id.isEmpty()) return null
        return FavoriteEntity(
            identifier = id,
            title = title.ifBlank { id },
            year = year?.takeIf { it.isNotBlank() },
            synopsis = synopsis,
            primaryCollection = primaryCollection,
            thumbnailUrl = thumbnailUrl.ifBlank { defaultThumbnailUrl(id) },
            mediaKind = parseSafeMediaKind(mediaKind).name,
            addedAtEpochMs = addedAtEpochMs.takeIf { it > 0L } ?: now
        )
    }

    private fun BackupFavoriteCollectionDto.toFavoriteCollectionEntityOrNull(now: Long): FavoriteCollectionEntity? {
        val colId = collectionId.trim()
        if (colId.isEmpty()) return null
        return FavoriteCollectionEntity(
            collectionId = colId,
            title = title.ifBlank { colId },
            description = description,
            thumbnailUrl = thumbnailUrl.ifBlank { defaultThumbnailUrl(colId) },
            showOnHome = showOnHome,
            addedAtEpochMs = addedAtEpochMs.takeIf { it > 0L } ?: now
        )
    }

    private fun BackupHistoryItemDto.toPlaybackHistoryEntityOrNull(now: Long): PlaybackHistoryEntity? {
        val id = identifier.trim()
        if (id.isEmpty()) return null
        return PlaybackHistoryEntity(
            identifier = id,
            title = title.ifBlank { id },
            thumbnailUrl = thumbnailUrl.ifBlank { defaultThumbnailUrl(id) },
            mediaKind = parseSafeMediaKind(mediaKind).name,
            positionMs = positionMs.coerceAtLeast(0L),
            durationMs = durationMs.coerceAtLeast(0L),
            fileName = fileName?.takeIf { it.isNotBlank() },
            trackIndex = trackIndex.coerceAtLeast(0),
            isCompleted = isCompleted,
            updatedAtEpochMs = updatedAtEpochMs.takeIf { it > 0L } ?: now
        )
    }

    private fun parseSafeMediaKind(raw: String): MediaKind =
        runCatching { MediaKind.valueOf(raw.uppercase()) }.getOrDefault(MediaKind.VIDEO)

    private fun defaultThumbnailUrl(id: String): String =
        "https://archive.org/services/img/$id"
}
