package com.archivestream.tv.data.repository

import com.archivestream.tv.data.local.db.PlaybackHistoryDao
import com.archivestream.tv.data.local.db.PlaybackHistoryEntity
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class PlaybackHistoryRepositoryImpl @Inject constructor(
    private val dao: PlaybackHistoryDao
) : PlaybackHistoryRepository {

    override fun observeContinueWatching(): Flow<List<PlaybackHistoryItem>> =
        dao.observeContinueWatching().map { list -> list.map { it.toDomain() } }

    override fun observeAllHistory(): Flow<List<PlaybackHistoryItem>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override suspend fun getProgress(identifier: String): PlaybackHistoryItem? =
        withContext(Dispatchers.IO) {
            dao.getById(identifier.trim())?.toDomain()
        }

    override suspend fun saveProgress(
        identifier: String,
        title: String,
        thumbnailUrl: String,
        mediaKind: MediaKind,
        positionMs: Long,
        durationMs: Long,
        fileName: String?,
        trackIndex: Int,
        forceCompleted: Boolean
    ) = withContext(Dispatchers.IO) {
        val cleanId = identifier.trim()
        if (cleanId.isEmpty()) return@withContext
        val completed = forceCompleted || PlaybackHistoryItem.shouldMarkCompleted(positionMs, durationMs)
        val safeThumb = thumbnailUrl.ifBlank { ArchiveMetadataSanitizer.buildThumbnailUrl(cleanId) }
        dao.upsert(
            PlaybackHistoryEntity(
                identifier = cleanId,
                title = title.ifBlank { cleanId },
                thumbnailUrl = safeThumb,
                mediaKind = mediaKind.name,
                positionMs = positionMs.coerceAtLeast(0L),
                durationMs = durationMs.coerceAtLeast(0L),
                fileName = fileName?.takeIf { it.isNotBlank() },
                trackIndex = trackIndex.coerceAtLeast(0),
                isCompleted = completed,
                updatedAtEpochMs = System.currentTimeMillis()
            )
        )
    }

    override suspend fun removeItem(identifier: String) = withContext(Dispatchers.IO) {
        dao.deleteById(identifier.trim())
    }

    override suspend fun clearAll() = withContext(Dispatchers.IO) {
        dao.clearAll()
    }

    private fun PlaybackHistoryEntity.toDomain() = PlaybackHistoryItem(
        identifier = identifier,
        title = title,
        thumbnailUrl = thumbnailUrl.ifBlank { ArchiveMetadataSanitizer.buildThumbnailUrl(identifier) },
        mediaKind = runCatching { MediaKind.valueOf(mediaKind) }.getOrDefault(MediaKind.VIDEO),
        positionMs = positionMs,
        durationMs = durationMs,
        fileName = fileName,
        trackIndex = trackIndex,
        isCompleted = isCompleted,
        updatedAtEpochMs = updatedAtEpochMs
    )
}
