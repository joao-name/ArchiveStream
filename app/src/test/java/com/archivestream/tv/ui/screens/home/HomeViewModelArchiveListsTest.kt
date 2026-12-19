package com.archivestream.tv.ui.screens.home

import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.ArchiveUserList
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
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelArchiveListsTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val westerns = ArchiveUserList(
        id = 1L,
        username = "blueoracle",
        name = "Westerns",
        description = "",
        identifiers = (1..25).map { "western_$it" }
    )
    private val noir = ArchiveUserList(
        id = 2L,
        username = "blueoracle",
        name = "Noir",
        description = "",
        identifiers = listOf("noir_1", "noir_2")
    )
    private val allCuratedHidden = HomeViewModel.CURATED_SPECS.map { it.collectionId }.toSet()

    @Test
    fun `shows each public archive list as a home rail in list order`() = runTest {
        val prefs = MutableStateFlow(UserPreferences(iaUsername = "blueoracle", hiddenHomeCollectionIds = allCuratedHidden))
        val vm = buildViewModel(prefs, FakeUserListsRepository(listOf(westerns, noir)))
        advanceUntilIdle()

        val rails = vm.uiState.value.rails.filter { it.isArchiveListRail }
        assertEquals(listOf("ialist_1", "ialist_2"), rails.map { it.railKey })
        assertEquals(20, rails[0].items.size)
        assertEquals("western_1", rails[0].items.first().identifier)
        assertEquals(false, rails[0].endReached)
        assertEquals(listOf("noir_1", "noir_2"), rails[1].items.map { it.identifier })
        assertTrue(rails[1].endReached)
    }

    @Test
    fun `loads the next page of a list rail when focus nears its end`() = runTest {
        val prefs = MutableStateFlow(UserPreferences(iaUsername = "blueoracle", hiddenHomeCollectionIds = allCuratedHidden))
        val lists = FakeUserListsRepository(listOf(westerns))
        val vm = buildViewModel(prefs, lists)
        advanceUntilIdle()

        val rail = vm.uiState.value.rails.first { it.railKey == "ialist_1" }
        vm.onCardFocused(rail.items.last(), rail.railKey, rail.items.lastIndex)
        advanceUntilIdle()

        val updated = vm.uiState.value.rails.first { it.railKey == "ialist_1" }
        assertEquals(25, updated.items.size)
        assertTrue(updated.endReached)
        assertEquals(listOf(1L to 1, 1L to 2), lists.requestedPages)
    }

    @Test
    fun `hidden lists stay off home and clearing the username removes list rails`() = runTest {
        val prefs = MutableStateFlow(
            UserPreferences(iaUsername = "blueoracle", hiddenHomeCollectionIds = allCuratedHidden + "ialist_1")
        )
        val vm = buildViewModel(prefs, FakeUserListsRepository(listOf(westerns, noir)))
        advanceUntilIdle()
        assertEquals(listOf("ialist_2"), vm.uiState.value.rails.filter { it.isArchiveListRail }.map { it.railKey })

        prefs.value = prefs.value.copy(iaUsername = "")
        advanceUntilIdle()
        assertTrue(vm.uiState.value.rails.none { it.isArchiveListRail })
    }

    private fun buildViewModel(
        prefs: MutableStateFlow<UserPreferences>,
        lists: FakeUserListsRepository
    ) = HomeViewModel(
        catalogRepository = EmptyCatalog,
        rssChannelRepository = EmptyRss,
        favoritesRepository = EmptyFavorites,
        preferencesRepository = PrefsFrom(prefs),
        playbackHistoryRepository = EmptyHistory,
        userListsRepository = lists
    )

    private object EmptyCatalog : CatalogRepository {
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

        override suspend fun getSubCollections(collectionId: String, page: Int, rows: Int, textFilter: String?) =
            Result.success(emptyList<ArchiveMediaSummary>())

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

    private object EmptyRss : RssChannelRepository {
        override fun observeSavedChannels(): Flow<List<RssChannel>> = MutableStateFlow(emptyList())
        override suspend fun addChannel(title: String?, rawUrlOrCollection: String) =
            Result.failure<RssChannel>(UnsupportedOperationException())
        override suspend fun removeChannel(channelId: Long) = Unit
        override suspend fun fetchChannelItems(channel: RssChannel) = Result.success(emptyList<ArchiveMediaSummary>())
    }

    private object EmptyFavorites : FavoritesRepository {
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

    private class PrefsFrom(flow: MutableStateFlow<UserPreferences>) : PreferencesRepository {
        override val userPreferences: Flow<UserPreferences> = flow
        override suspend fun setPreferredQuality(quality: PlaybackQuality) = Unit
        override suspend fun setPreferredSubtitle(preference: SubtitlePreference) = Unit
        override suspend fun setIaUsername(rawUsername: String) = Unit
        override suspend fun setHomeCollectionVisible(collectionId: String, visible: Boolean) = Unit
    }

    private object EmptyHistory : PlaybackHistoryRepository {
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
}
