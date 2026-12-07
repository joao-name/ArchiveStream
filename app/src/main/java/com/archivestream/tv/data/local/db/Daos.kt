package com.archivestream.tv.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM local_favorites ORDER BY addedAtEpochMs DESC")
    fun observeAll(): Flow<List<FavoriteEntity>>

    @Query("SELECT * FROM local_favorites ORDER BY addedAtEpochMs DESC")
    suspend fun getAll(): List<FavoriteEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM local_favorites WHERE identifier = :identifier)")
    fun observeExists(identifier: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM local_favorites WHERE identifier = :identifier)")
    suspend fun exists(identifier: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteEntity)

    @Query("DELETE FROM local_favorites WHERE identifier = :identifier")
    suspend fun deleteById(identifier: String)

    @Query("DELETE FROM local_favorites")
    suspend fun clearAll()
}

@Dao
interface FavoriteCollectionDao {
    @Query("SELECT * FROM favorite_collections ORDER BY addedAtEpochMs DESC")
    fun observeAll(): Flow<List<FavoriteCollectionEntity>>

    @Query("SELECT * FROM favorite_collections ORDER BY addedAtEpochMs DESC")
    suspend fun getAll(): List<FavoriteCollectionEntity>

    @Query("SELECT * FROM favorite_collections WHERE showOnHome = 1 ORDER BY addedAtEpochMs ASC")
    fun observeHomePinned(): Flow<List<FavoriteCollectionEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_collections WHERE collectionId = :collectionId)")
    fun observeExists(collectionId: String): Flow<Boolean>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_collections WHERE collectionId = :collectionId)")
    suspend fun exists(collectionId: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: FavoriteCollectionEntity)

    @Query("UPDATE favorite_collections SET showOnHome = :showOnHome WHERE collectionId = :collectionId")
    suspend fun updateShowOnHome(collectionId: String, showOnHome: Boolean)

    @Query("DELETE FROM favorite_collections WHERE collectionId = :collectionId")
    suspend fun deleteById(collectionId: String)

    @Query("DELETE FROM favorite_collections")
    suspend fun clearAll()
}

@Dao
interface RssChannelDao {
    @Query("SELECT * FROM rss_channels ORDER BY addedAtEpochMs ASC")
    fun observeAll(): Flow<List<RssChannelEntity>>

    @Query("SELECT * FROM rss_channels ORDER BY addedAtEpochMs ASC")
    suspend fun getAll(): List<RssChannelEntity>

    @Query("SELECT * FROM rss_channels WHERE feedUrl = :feedUrl LIMIT 1")
    suspend fun findByUrl(feedUrl: String): RssChannelEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: RssChannelEntity): Long

    @Query("DELETE FROM rss_channels WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM rss_channels")
    suspend fun clearAll()
}

@Dao
interface MetadataCacheDao {
    @Query("SELECT * FROM metadata_cache WHERE identifier = :identifier LIMIT 1")
    suspend fun getById(identifier: String): MetadataCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MetadataCacheEntity)

    @Query("DELETE FROM metadata_cache WHERE cachedAtEpochMs < :cutoffEpochMs")
    suspend fun pruneOlderThan(cutoffEpochMs: Long)
}

@Dao
interface PlaybackHistoryDao {
    @Query("SELECT * FROM playback_history WHERE isCompleted = 0 AND positionMs >= 10000 ORDER BY updatedAtEpochMs DESC LIMIT 20")
    fun observeContinueWatching(): Flow<List<PlaybackHistoryEntity>>

    @Query("SELECT * FROM playback_history ORDER BY updatedAtEpochMs DESC LIMIT 100")
    fun observeAll(): Flow<List<PlaybackHistoryEntity>>

    @Query("SELECT * FROM playback_history ORDER BY updatedAtEpochMs DESC")
    suspend fun getAll(): List<PlaybackHistoryEntity>

    @Query("SELECT * FROM playback_history WHERE identifier = :identifier LIMIT 1")
    suspend fun getById(identifier: String): PlaybackHistoryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: PlaybackHistoryEntity)

    @Query("DELETE FROM playback_history WHERE identifier = :identifier")
    suspend fun deleteById(identifier: String)

    @Query("DELETE FROM playback_history")
    suspend fun clearAll()
}
