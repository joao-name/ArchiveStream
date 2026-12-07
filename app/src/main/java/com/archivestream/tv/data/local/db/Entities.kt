package com.archivestream.tv.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "local_favorites")
data class FavoriteEntity(
    @PrimaryKey
    val identifier: String,
    val title: String,
    val year: String?,
    val synopsis: String,
    val primaryCollection: String,
    val thumbnailUrl: String,
    val mediaKind: String = "VIDEO",
    val addedAtEpochMs: Long
)

@Entity(tableName = "favorite_collections")
data class FavoriteCollectionEntity(
    @PrimaryKey
    val collectionId: String,
    val title: String,
    val description: String,
    val thumbnailUrl: String,
    val showOnHome: Boolean,
    val addedAtEpochMs: Long
)

@Entity(tableName = "rss_channels")
data class RssChannelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val title: String,
    val feedUrl: String,
    val addedAtEpochMs: Long
)

@Entity(tableName = "metadata_cache")
data class MetadataCacheEntity(
    @PrimaryKey
    val identifier: String,
    val payloadJson: String,
    val cachedAtEpochMs: Long
)

@Entity(tableName = "playback_history")
data class PlaybackHistoryEntity(
    @PrimaryKey
    val identifier: String,
    val title: String,
    val thumbnailUrl: String = "",
    val mediaKind: String,
    val positionMs: Long,
    val durationMs: Long,
    val fileName: String? = null,
    val trackIndex: Int,
    val isCompleted: Boolean = false,
    val updatedAtEpochMs: Long
)
