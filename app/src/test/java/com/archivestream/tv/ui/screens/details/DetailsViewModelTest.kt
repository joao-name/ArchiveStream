package com.archivestream.tv.ui.screens.details

import androidx.lifecycle.SavedStateHandle
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.usecase.StreamSelector
import com.archivestream.tv.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `redirects to collection screen when metadata mediatype is collection`() = runTest {
        val fakeCatalog = object : CatalogRepository {
            override suspend fun getCollectionItems(
                collectionId: String,
                displayLabel: String,
                page: Int,
                rows: Int,
                yearRange: YearRange?,
                mediaFilter: MediaKind?,
                textFilter: String?,
                filters: MediaFilterCriteria
            ) = Result.success(emptyList<ArchiveMediaSummary>())

            override suspend fun getSubCollections(
                collectionId: String,
                page: Int,
                rows: Int,
                textFilter: String?
            ) = Result.success(emptyList<ArchiveMediaSummary>())

            override suspend fun searchMedia(
                query: String,
                page: Int,
                rows: Int,
                yearRange: YearRange?,
                collectionsOnly: Boolean,
                filters: MediaFilterCriteria
            ) = Result.success(emptyList<ArchiveMediaSummary>())

            override suspend fun getMovieDetails(identifier: String, forceRefresh: Boolean) =
                Result.success(
                    ArchiveMediaDetails(
                        identifier = identifier,
                        title = "Grateful Dead",
                        year = null,
                        creator = null,
                        runtimeFormatted = null,
                        cleanSynopsis = "Live collection",
                        collections = listOf("etree"),
                        thumbnailUrl = "https://archive.org/services/img/$identifier",
                        mediaKind = MediaKind.COLLECTION,
                        files = emptyList()
                    )
                )

            override suspend fun getSimilarItems(identifier: String, fallbackCollection: String?) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }

        val fakeFavorites = object : FavoritesRepository {
            override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> = flowOf(emptyList())
            override fun observeIsFavorite(identifier: String): Flow<Boolean> = flowOf(false)
            override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = Unit
            override suspend fun getPublicUserFavorites(username: String, page: Int, rows: Int) =
                Result.success(emptyList<ArchiveMediaSummary>())
            override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> = flowOf(emptyList())
            override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> = flowOf(emptyList())
            override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> = flowOf(false)
            override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = Unit
            override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) = Unit
        }

        val fakePrefs = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = flowOf(UserPreferences())
            override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
            override suspend fun setIaUsername(rawUsername: String) = Unit
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
        }

        val fakeHistory = object : PlaybackHistoryRepository {
            override fun observeContinueWatching(): Flow<List<PlaybackHistoryItem>> = flowOf(emptyList())
            override fun observeAllHistory(): Flow<List<PlaybackHistoryItem>> = flowOf(emptyList())
            override suspend fun getProgress(identifier: String): PlaybackHistoryItem? = null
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
            ) = Unit
            override suspend fun removeItem(identifier: String) = Unit
            override suspend fun clearAll() = Unit
        }

        val vm = DetailsViewModel(
            savedStateHandle = SavedStateHandle(mapOf("identifier" to "GratefulDead")),
            catalogRepository = fakeCatalog,
            favoritesRepository = fakeFavorites,
            preferencesRepository = fakePrefs,
            playbackHistoryRepository = fakeHistory,
            streamSelector = StreamSelector()
        )

        val event = vm.navigationEvents.first()
        assertEquals(DetailsNavigationEvent.RedirectToCollection("GratefulDead"), event)
    }

    @Test
    fun `details bring-into-view returns zero when hero is focused and button fits in viewport`() {
        val distance = calculateDetailsBringIntoViewDistance(
            isHeroFocused = true,
            offset = 240f,
            size = 44f,
            containerSize = 515f,
            defaultScrollDistance = 125f
        )

        assertEquals(0f, distance, 0.001f)
    }

    @Test
    fun `details bring-into-view scrolls only minimal bottom overflow when hero button exceeds viewport`() {
        val distance = calculateDetailsBringIntoViewDistance(
            isHeroFocused = true,
            offset = 490f,
            size = 50f,
            containerSize = 515f,
            defaultScrollDistance = 300f
        )

        assertEquals(25f, distance, 0.001f)
    }

    @Test
    fun `details bring-into-view delegates to default spec when focus leaves hero`() {
        val distance = calculateDetailsBringIntoViewDistance(
            isHeroFocused = false,
            offset = 400f,
            size = 80f,
            containerSize = 515f,
            defaultScrollDistance = 180f
        )

        assertEquals(180f, distance, 0.001f)
    }
}
