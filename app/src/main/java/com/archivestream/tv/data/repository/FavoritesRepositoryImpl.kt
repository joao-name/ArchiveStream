package com.archivestream.tv.data.repository

import com.archivestream.tv.data.local.db.FavoriteCollectionDao
import com.archivestream.tv.data.local.db.FavoriteCollectionEntity
import com.archivestream.tv.data.local.db.FavoriteDao
import com.archivestream.tv.data.local.db.FavoriteEntity
import com.archivestream.tv.data.remote.InternetArchiveService
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

@Singleton
class FavoritesRepositoryImpl @Inject constructor(
    private val favoriteDao: FavoriteDao,
    private val favoriteCollectionDao: FavoriteCollectionDao,
    private val archiveService: InternetArchiveService
) : FavoritesRepository {

    override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> =
        favoriteDao.observeAll().map { entities ->
            entities.map { entity ->
                ArchiveMediaSummary(
                    identifier = entity.identifier,
                    title = entity.title,
                    year = entity.year,
                    cleanSynopsis = entity.synopsis,
                    primaryCollection = entity.primaryCollection,
                    thumbnailUrl = entity.thumbnailUrl,
                    isFromRss = false,
                    mediaKind = runCatching { MediaKind.valueOf(entity.mediaKind) }.getOrDefault(MediaKind.VIDEO)
                )
            }
        }

    override fun observeIsFavorite(identifier: String): Flow<Boolean> =
        favoriteDao.observeExists(identifier.trim())

    override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = withContext(Dispatchers.IO) {
        val cleanId = item.identifier.trim()
        if (favoriteDao.exists(cleanId)) {
            favoriteDao.deleteById(cleanId)
        } else {
            favoriteDao.upsert(
                FavoriteEntity(
                    identifier = cleanId,
                    title = item.title,
                    year = item.year,
                    synopsis = item.cleanSynopsis,
                    primaryCollection = item.primaryCollection,
                    thumbnailUrl = item.thumbnailUrl,
                    mediaKind = item.mediaKind.name,
                    addedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun getPublicUserFavorites(
        username: String,
        page: Int,
        rows: Int
    ): Result<List<ArchiveMediaSummary>> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUser = ArchiveMetadataSanitizer.normalizeUsername(username)
            if (cleanUser.isBlank()) return@runCatching emptyList()

            val query = "collection:(fav-$cleanUser) AND mediatype:(movies OR audio OR etree)"
            val response = archiveService.searchMovies(
                query = query,
                sort = listOf("publicdate desc"),
                rows = rows,
                page = page
            )
            response.response.docs
                .filter { it.identifier.isNotBlank() }
                .map { doc ->
                    val cleanId = doc.identifier.trim()
                    ArchiveMediaSummary(
                        identifier = cleanId,
                        title = doc.title?.trim()?.takeIf { it.isNotEmpty() } ?: cleanId,
                        year = ArchiveMetadataSanitizer.cleanYear(doc.year),
                        cleanSynopsis = ArchiveMetadataSanitizer.cleanDescription(doc.description),
                        primaryCollection = "@$cleanUser",
                        thumbnailUrl = ArchiveMetadataSanitizer.buildThumbnailUrl(cleanId),
                        isFromRss = false,
                        mediaKind = MediaKind.fromArchiveMediaType(doc.mediatype)
                    )
                }
        }
    }

    override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> =
        favoriteCollectionDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> =
        favoriteCollectionDao.observeHomePinned().map { entities ->
            entities.map { it.toDomain() }
        }

    override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> =
        favoriteCollectionDao.observeExists(collectionId.trim())

    override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = withContext(Dispatchers.IO) {
        val cleanId = collection.collectionId.trim()
        if (favoriteCollectionDao.exists(cleanId)) {
            favoriteCollectionDao.deleteById(cleanId)
        } else {
            favoriteCollectionDao.upsert(
                FavoriteCollectionEntity(
                    collectionId = cleanId,
                    title = collection.title,
                    description = collection.description,
                    thumbnailUrl = collection.thumbnailUrl,
                    showOnHome = collection.showOnHome,
                    addedAtEpochMs = System.currentTimeMillis()
                )
            )
        }
    }

    override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) =
        withContext(Dispatchers.IO) {
            favoriteCollectionDao.updateShowOnHome(collectionId.trim(), showOnHome)
        }

    private fun FavoriteCollectionEntity.toDomain() = FavoriteCollection(
        collectionId = collectionId,
        title = title,
        description = description,
        thumbnailUrl = thumbnailUrl,
        showOnHome = showOnHome
    )
}
