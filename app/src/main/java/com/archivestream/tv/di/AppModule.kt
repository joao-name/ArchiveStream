package com.archivestream.tv.di

import android.content.Context
import androidx.room.Room
import com.archivestream.tv.BuildConfig
import com.archivestream.tv.data.local.datastore.PreferencesRepositoryImpl
import com.archivestream.tv.data.local.db.ArchiveStreamDatabase
import com.archivestream.tv.data.local.db.FavoriteCollectionDao
import com.archivestream.tv.data.local.db.FavoriteDao
import com.archivestream.tv.data.local.db.MetadataCacheDao
import com.archivestream.tv.data.local.db.PlaybackHistoryDao
import com.archivestream.tv.data.local.db.RssChannelDao
import com.archivestream.tv.data.remote.GitHubReleaseService
import com.archivestream.tv.data.remote.InternetArchiveService
import com.archivestream.tv.data.remote.RelatedItemsService
import com.archivestream.tv.data.remote.control.RemoteControlController
import com.archivestream.tv.data.remote.control.RemoteControlManager
import com.archivestream.tv.data.repository.AppUpdateRepositoryImpl
import com.archivestream.tv.data.repository.BackupRepositoryImpl
import com.archivestream.tv.data.repository.CatalogRepositoryImpl
import com.archivestream.tv.data.repository.FavoritesRepositoryImpl
import com.archivestream.tv.data.repository.PlaybackHistoryRepositoryImpl
import com.archivestream.tv.data.repository.RssChannelRepositoryImpl
import com.archivestream.tv.data.repository.UserListsRepositoryImpl
import com.archivestream.tv.domain.repository.AppUpdateRepository
import com.archivestream.tv.domain.repository.BackupRepository
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.repository.RssChannelRepository
import com.archivestream.tv.domain.repository.UserListsRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.util.concurrent.TimeUnit
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
object NetworkAndDatabaseModule {

    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient =
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(180, TimeUnit.SECONDS)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .header("User-Agent", "ArchiveStreamTV/${BuildConfig.VERSION_NAME} (Android TV; Public Archive Client)")
                    .build()
                chain.proceed(request)
            }
            .build()

    @Provides
    @Singleton
    fun provideInternetArchiveService(
        okHttpClient: OkHttpClient,
        json: Json
    ): InternetArchiveService {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(InternetArchiveService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(InternetArchiveService::class.java)
    }

    @Provides
    @Singleton
    fun provideRelatedItemsService(
        okHttpClient: OkHttpClient,
        json: Json
    ): RelatedItemsService {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(RelatedItemsService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(RelatedItemsService::class.java)
    }

    @Provides
    @Singleton
    fun provideGitHubReleaseService(
        okHttpClient: OkHttpClient,
        json: Json
    ): GitHubReleaseService {
        val contentType = "application/json".toMediaType()
        return Retrofit.Builder()
            .baseUrl(GitHubReleaseService.BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(GitHubReleaseService::class.java)
    }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context
    ): ArchiveStreamDatabase =
        Room.databaseBuilder(
            context,
            ArchiveStreamDatabase::class.java,
            "archivestream.db"
        ).fallbackToDestructiveMigration().build()

    @Provides
    fun provideFavoriteDao(db: ArchiveStreamDatabase): FavoriteDao = db.favoriteDao()

    @Provides
    fun provideFavoriteCollectionDao(db: ArchiveStreamDatabase): FavoriteCollectionDao = db.favoriteCollectionDao()

    @Provides
    fun provideRssChannelDao(db: ArchiveStreamDatabase): RssChannelDao = db.rssChannelDao()

    @Provides
    fun provideMetadataCacheDao(db: ArchiveStreamDatabase): MetadataCacheDao = db.metadataCacheDao()

    @Provides
    fun providePlaybackHistoryDao(db: ArchiveStreamDatabase): PlaybackHistoryDao = db.playbackHistoryDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryBindingModule {

    @Binds
    @Singleton
    abstract fun bindCatalogRepository(impl: CatalogRepositoryImpl): CatalogRepository

    @Binds
    @Singleton
    abstract fun bindUserListsRepository(impl: UserListsRepositoryImpl): UserListsRepository

    @Binds
    @Singleton
    abstract fun bindFavoritesRepository(impl: FavoritesRepositoryImpl): FavoritesRepository

    @Binds
    @Singleton
    abstract fun bindRssChannelRepository(impl: RssChannelRepositoryImpl): RssChannelRepository

    @Binds
    @Singleton
    abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository

    @Binds
    @Singleton
    abstract fun bindPlaybackHistoryRepository(impl: PlaybackHistoryRepositoryImpl): PlaybackHistoryRepository

    @Binds
    @Singleton
    abstract fun bindRemoteControlController(impl: RemoteControlManager): RemoteControlController

    @Binds
    @Singleton
    abstract fun bindBackupRepository(impl: BackupRepositoryImpl): BackupRepository

    @Binds
    @Singleton
    abstract fun bindAppUpdateRepository(impl: AppUpdateRepositoryImpl): AppUpdateRepository
}
