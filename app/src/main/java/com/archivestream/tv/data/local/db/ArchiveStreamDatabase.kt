package com.archivestream.tv.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        FavoriteEntity::class,
        FavoriteCollectionEntity::class,
        RssChannelEntity::class,
        MetadataCacheEntity::class,
        PlaybackHistoryEntity::class
    ],
    version = 3,
    exportSchema = true
)
abstract class ArchiveStreamDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
    abstract fun favoriteCollectionDao(): FavoriteCollectionDao
    abstract fun rssChannelDao(): RssChannelDao
    abstract fun metadataCacheDao(): MetadataCacheDao
    abstract fun playbackHistoryDao(): PlaybackHistoryDao
}
