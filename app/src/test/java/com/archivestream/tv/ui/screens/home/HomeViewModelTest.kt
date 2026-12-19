package com.archivestream.tv.ui.screens.home

import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.PlaybackQuality
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.model.UserPreferences
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.repository.RssChannelRepository
import com.archivestream.tv.testing.FakeUserListsRepository
import com.archivestream.tv.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `respects hiddenHomeCollectionIds appends pinned favorite collections and rss channels`() = runTest {
        val rssFlow = MutableStateFlow(
            listOf(RssChannel(id = 7L, title = "Film Noir Clássico", feedUrl = "https://archive.org/services/collection-rss.php?collection=Film_Noir"))
        )
        val pinnedFlow = MutableStateFlow(
            listOf(
                FavoriteCollection(
                    collectionId = "vhscommercials",
                    title = "Comerciais VHS",
                    description = "Intervalos",
                    thumbnailUrl = "https://archive.org/services/img/vhscommercials",
                    showOnHome = true
                )
            )
        )
        val prefsFlow = MutableStateFlow(
            UserPreferences(hiddenHomeCollectionIds = setOf("dvdtray", "etree"))
        )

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
            ): Result<List<ArchiveMediaSummary>> {
                if (collectionId == "classic_tv_1990s") {
                    return Result.failure(RuntimeException("Temporary timeout"))
                }
                return Result.success(
                    listOf(
                        ArchiveMediaSummary(
                            identifier = "${collectionId}_1",
                            title = "Sample $displayLabel",
                            year = "1985",
                            cleanSynopsis = "Synopsis",
                            primaryCollection = displayLabel,
                            thumbnailUrl = "https://archive.org/services/img/${collectionId}_1"
                        )
                    )
                )
            }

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
                Result.failure<ArchiveMediaDetails>(UnsupportedOperationException())

            override suspend fun getSimilarItems(identifier: String, fallbackCollection: String?) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }

        val fakeRss = object : RssChannelRepository {
            override fun observeSavedChannels(): Flow<List<RssChannel>> = rssFlow
            override suspend fun addChannel(title: String?, rawUrlOrCollection: String) =
                Result.failure<RssChannel>(UnsupportedOperationException())
            override suspend fun removeChannel(channelId: Long) = Unit
            override suspend fun fetchChannelItems(channel: RssChannel) = Result.success(
                listOf(
                    ArchiveMediaSummary(
                        identifier = "detour_1945",
                        title = "Detour",
                        year = "1945",
                        cleanSynopsis = "Noir",
                        primaryCollection = channel.title,
                        thumbnailUrl = "https://archive.org/services/img/detour_1945",
                        isFromRss = true
                    )
                )
            )
        }

        val fakeFavorites = object : FavoritesRepository {
            override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> = MutableStateFlow(emptyList())
            override fun observeIsFavorite(identifier: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = Unit
            override suspend fun getPublicUserFavorites(username: String, page: Int, rows: Int) =
                Result.success(emptyList<ArchiveMediaSummary>())
            override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> = pinnedFlow
            override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> = pinnedFlow
            override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = Unit
            override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) = Unit
        }

        val fakePrefs = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = prefsFlow
            override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
            override suspend fun setIaUsername(rawUsername: String) = Unit
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
        }

        val fakeHistory = object : PlaybackHistoryRepository {
            override fun observeContinueWatching(): Flow<List<PlaybackHistoryItem>> = MutableStateFlow(
                listOf(
                    PlaybackHistoryItem(
                        identifier = "resume_item_1",
                        title = "Show em andamento",
                        thumbnailUrl = "https://archive.org/services/img/resume_item_1",
                        mediaKind = MediaKind.VIDEO,
                        positionMs = 45_000L,
                        durationMs = 100_000L
                    )
                )
            )
            override fun observeAllHistory(): Flow<List<PlaybackHistoryItem>> = MutableStateFlow(emptyList())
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

        val vm = HomeViewModel(fakeCatalog, fakeRss, fakeFavorites, fakePrefs, fakeHistory, FakeUserListsRepository())
        val state = vm.uiState.value

        // 14 curated - 2 hidden + 1 pinned favorite collection + 1 rss = 14 rails
        assertEquals(14, state.rails.size)
        assertEquals(1, state.continueWatching.size)
        assertFalse(state.isGlobalOffline)
        assertTrue(state.rails.none { it.collectionId == "etree" || it.collectionId == "dvdtray" })
        assertTrue(state.rails.any { it.isPinnedFavoriteCollection && it.collectionId == "vhscommercials" })
        assertTrue(state.rails.first { it.collectionId == "classic_tv_1990s" }.hasError)
        assertTrue(state.rails.last().isRss)
    }

    @Test
    fun `includes local and public favorites rails on home and respects custom rail order`() = runTest {
        val localFav = ArchiveMediaSummary(
            identifier = "my_fav_1",
            title = "Filme Favorito Local",
            year = "1984",
            cleanSynopsis = "Favorito local",
            primaryCollection = "Favoritos",
            thumbnailUrl = "https://archive.org/services/img/my_fav_1"
        )
        val publicFav = ArchiveMediaSummary(
            identifier = "ia_fav_1",
            title = "Favorito Publico IA",
            year = "1991",
            cleanSynopsis = "Favorito IA",
            primaryCollection = "fav-retrofan",
            thumbnailUrl = "https://archive.org/services/img/ia_fav_1"
        )
        val prefsFlow = MutableStateFlow(
            UserPreferences(
                iaUsername = "retrofan",
                hiddenHomeCollectionIds = HomeViewModel.CURATED_SPECS.map { it.collectionId }.toSet(),
                homeRailOrder = listOf(
                    HomeViewModel.RAIL_KEY_LOCAL_FAVORITES,
                    HomeViewModel.RAIL_KEY_PUBLIC_FAVORITES
                ),
                showLocalFavoritesOnHome = true,
                showPublicFavoritesOnHome = true
            )
        )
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
                Result.failure<ArchiveMediaDetails>(UnsupportedOperationException())

            override suspend fun getSimilarItems(identifier: String, fallbackCollection: String?) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }
        val fakeRss = object : RssChannelRepository {
            override fun observeSavedChannels(): Flow<List<RssChannel>> = MutableStateFlow(emptyList())
            override suspend fun addChannel(title: String?, rawUrlOrCollection: String) =
                Result.failure<RssChannel>(UnsupportedOperationException())
            override suspend fun removeChannel(channelId: Long) = Unit
            override suspend fun fetchChannelItems(channel: RssChannel) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }
        val fakeFavorites = object : FavoritesRepository {
            override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> = MutableStateFlow(listOf(localFav))
            override fun observeIsFavorite(identifier: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = Unit
            override suspend fun getPublicUserFavorites(username: String, page: Int, rows: Int) =
                Result.success(listOf(publicFav))
            override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = Unit
            override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) = Unit
        }
        val fakePrefs = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = prefsFlow
            override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
            override suspend fun setIaUsername(rawUsername: String) = Unit
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
        }
        val fakeHistory = object : PlaybackHistoryRepository {
            override fun observeContinueWatching(): Flow<List<PlaybackHistoryItem>> = MutableStateFlow(emptyList())
            override fun observeAllHistory(): Flow<List<PlaybackHistoryItem>> = MutableStateFlow(emptyList())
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

        val vm = HomeViewModel(fakeCatalog, fakeRss, fakeFavorites, fakePrefs, fakeHistory, FakeUserListsRepository())
        val rails = vm.uiState.value.rails

        assertEquals(2, rails.size)
        assertEquals(HomeViewModel.RAIL_KEY_LOCAL_FAVORITES, rails[0].railKey)
        assertEquals(listOf(localFav), rails[0].items)
        assertEquals(HomeViewModel.RAIL_KEY_PUBLIC_FAVORITES, rails[1].railKey)
        assertEquals(listOf(publicFav), rails[1].items)
    }

    @Test
    fun `resolveHomeSectionIndex offsets rail index when continue watching rail is visible`() {
        assertEquals(0, resolveHomeSectionIndex(hasContinueWatching = false, railIndex = 0))
        assertEquals(2, resolveHomeSectionIndex(hasContinueWatching = false, railIndex = 2))
        assertEquals(1, resolveHomeSectionIndex(hasContinueWatching = true, railIndex = 0))
        assertEquals(3, resolveHomeSectionIndex(hasContinueWatching = true, railIndex = 2))
    }

    @Test
    fun `resolveHomeReturnFocusKey prioritizes attached last focus then fallback then first attached`() {
        val attached = linkedSetOf("rail_a_1", "rail_a_2", "rail_b_1")
        assertEquals(
            "rail_a_2",
            resolveHomeReturnFocusKey("rail_a_2", attached, "rail_a_1")
        )
        assertEquals(
            "rail_a_1",
            resolveHomeReturnFocusKey("recycled_key", attached, "rail_a_1")
        )
        assertEquals(
            "rail_a_1",
            resolveHomeReturnFocusKey("recycled_key", attached, "missing_fallback")
        )
        assertNull(resolveHomeReturnFocusKey("rail_a_2", emptySet(), "rail_a_1"))
    }

    @Test
    fun `isHomePartiallyReadyForSplash waits for at least 2 network rails or completion or offline`() {
        val localItem = ArchiveMediaSummary(
            identifier = "local_1",
            title = "Local",
            year = "1985",
            cleanSynopsis = "",
            primaryCollection = "Favoritos",
            thumbnailUrl = ""
        )
        val resumeItem = PlaybackHistoryItem(
            identifier = "resume_1",
            title = "Resume",
            thumbnailUrl = "",
            mediaKind = MediaKind.VIDEO,
            positionMs = 10_000L,
            durationMs = 100_000L
        )
        val localOnlyPending = HomeUiState(
            continueWatching = listOf(resumeItem),
            rails = listOf(
                HomeRailState(HomeViewModel.RAIL_KEY_LOCAL_FAVORITES, "Fav", "FAV", false, items = listOf(localItem), isLoading = false),
                HomeRailState("curated_1", "C1", "C1", false, items = emptyList(), isLoading = true),
                HomeRailState("curated_2", "C2", "C2", false, items = emptyList(), isLoading = true)
            ),
            isInitialLoading = true
        )
        assertFalse(isHomePartiallyReadyForSplash(localOnlyPending))

        val oneNetworkReady = localOnlyPending.copy(
            rails = listOf(
                localOnlyPending.rails[0],
                localOnlyPending.rails[1].copy(items = listOf(localItem.copy(identifier = "n1")), isLoading = false),
                localOnlyPending.rails[2]
            )
        )
        assertFalse(isHomePartiallyReadyForSplash(oneNetworkReady))

        val twoNetworkReady = oneNetworkReady.copy(
            rails = listOf(
                oneNetworkReady.rails[0],
                oneNetworkReady.rails[1],
                oneNetworkReady.rails[2].copy(items = listOf(localItem.copy(identifier = "n2")), isLoading = false)
            )
        )
        assertTrue(isHomePartiallyReadyForSplash(twoNetworkReady))

        val finishedLocalOnly = HomeUiState(
            rails = listOf(localOnlyPending.rails[0]),
            isInitialLoading = false
        )
        assertTrue(isHomePartiallyReadyForSplash(finishedLocalOnly))

        assertTrue(isHomePartiallyReadyForSplash(HomeUiState(isInitialLoading = true, isGlobalOffline = true)))
    }

    @Test
    fun `loadCuratedRails emits fast rails progressively before slow rail finishes`() = runTest {
        val slowGate = CompletableDeferred<Unit>()
        val hiddenAllExceptTwo = HomeViewModel.CURATED_SPECS
            .map { it.collectionId }
            .filterNot { it == "dvdtray" || it == "vhsvault" }
            .toSet()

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
            ): Result<List<ArchiveMediaSummary>> {
                if (collectionId == "vhsvault") {
                    slowGate.await()
                }
                return Result.success(
                    listOf(
                        ArchiveMediaSummary(
                            identifier = "${collectionId}_item",
                            title = "Item $collectionId",
                            year = "1989",
                            cleanSynopsis = "",
                            primaryCollection = displayLabel,
                            thumbnailUrl = ""
                        )
                    )
                )
            }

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
                Result.failure<ArchiveMediaDetails>(UnsupportedOperationException())

            override suspend fun getSimilarItems(identifier: String, fallbackCollection: String?) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }
        val fakeRss = object : RssChannelRepository {
            override fun observeSavedChannels(): Flow<List<RssChannel>> = MutableStateFlow(emptyList())
            override suspend fun addChannel(title: String?, rawUrlOrCollection: String) =
                Result.failure<RssChannel>(UnsupportedOperationException())
            override suspend fun removeChannel(channelId: Long) = Unit
            override suspend fun fetchChannelItems(channel: RssChannel) =
                Result.success(emptyList<ArchiveMediaSummary>())
        }
        val fakeFavorites = object : FavoritesRepository {
            override fun observeLocalFavorites(): Flow<List<ArchiveMediaSummary>> = MutableStateFlow(emptyList())
            override fun observeIsFavorite(identifier: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleLocalFavorite(item: ArchiveMediaSummary) = Unit
            override suspend fun getPublicUserFavorites(username: String, page: Int, rows: Int) =
                Result.success(emptyList<ArchiveMediaSummary>())
            override fun observeFavoriteCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeHomePinnedCollections(): Flow<List<FavoriteCollection>> = MutableStateFlow(emptyList())
            override fun observeIsCollectionFavorite(collectionId: String): Flow<Boolean> = MutableStateFlow(false)
            override suspend fun toggleFavoriteCollection(collection: FavoriteCollection) = Unit
            override suspend fun setCollectionShowOnHome(collectionId: String, showOnHome: Boolean) = Unit
        }
        val fakePrefs = object : PreferencesRepository {
            override val userPreferences: Flow<UserPreferences> = MutableStateFlow(
                UserPreferences(hiddenHomeCollectionIds = hiddenAllExceptTwo)
            )
            override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
            override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
            override suspend fun setIaUsername(rawUsername: String) = Unit
            override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
        }
        val fakeHistory = object : PlaybackHistoryRepository {
            override fun observeContinueWatching(): Flow<List<PlaybackHistoryItem>> = MutableStateFlow(emptyList())
            override fun observeAllHistory(): Flow<List<PlaybackHistoryItem>> = MutableStateFlow(emptyList())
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

        val vm = HomeViewModel(fakeCatalog, fakeRss, fakeFavorites, fakePrefs, fakeHistory, FakeUserListsRepository())
        advanceUntilIdle()

        val midState = vm.uiState.value
        val fastRail = midState.rails.first { it.collectionId == "dvdtray" }
        val slowRail = midState.rails.first { it.collectionId == "vhsvault" }
        assertFalse(fastRail.isLoading)
        assertEquals(1, fastRail.items.size)
        assertTrue(slowRail.isLoading)
        assertTrue(midState.isInitialLoading)
        assertFalse(isHomePartiallyReadyForSplash(midState))

        slowGate.complete(Unit)
        advanceUntilIdle()

        val finalState = vm.uiState.value
        assertFalse(finalState.isInitialLoading)
        assertFalse(finalState.rails.first { it.collectionId == "vhsvault" }.isLoading)
        assertTrue(isHomePartiallyReadyForSplash(finalState))
    }

    @Test
    fun `curated specs match expected 14 collections in exact order`() {
        val expectedIds = listOf(
            "vhsvault",
            "dvdtray",
            "musictelevision",
            "anime",
            "saturdaymorningcartoons",
            "classic_tv_1990s",
            "classic_tv_1980s",
            "vhskids",
            "anime_miscellaneous",
            "vhsmovies",
            "musicvideobin",
            "additional_collections_video",
            "classic_cartoons",
            "etree"
        )
        val actualIds = HomeViewModel.CURATED_SPECS.map { it.collectionId }
        assertEquals(expectedIds, actualIds)
        assertEquals(actualIds.size, actualIds.distinct().size)
    }
}
