package com.archivestream.tv.ui.screens.collection

import androidx.lifecycle.SavedStateHandle
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.model.filterMeaningfulCollections
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CollectionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `user profile detects profile mode and lazily loads public favorites when Favorites tab is selected`() = runTest {
        var favoritesCalls = 0
        val expectedFav = ArchiveMediaSummary(
            identifier = "fav_movie_1",
            title = "Metropolis (1927)",
            year = "1927",
            cleanSynopsis = "Classic sci-fi",
            primaryCollection = "FAVORITOS PÚBLICOS",
            thumbnailUrl = "https://archive.org/services/img/fav_movie_1"
        )
        val fakeCatalog = fakeCatalogRepository(
            details = ArchiveMediaDetails(
                identifier = "@archive_fan",
                title = "Archive Fan",
                year = "2018",
                creator = "@archive_fan",
                runtimeFormatted = null,
                cleanSynopsis = "Curator",
                collections = listOf("users"),
                thumbnailUrl = "",
                mediaKind = MediaKind.COLLECTION,
                files = emptyList()
            ),
            onFavorites = { profileId ->
                favoritesCalls++
                assertEquals("@archive_fan", profileId)
                listOf(expectedFav)
            }
        )

        val vm = CollectionViewModel(
            savedStateHandle = SavedStateHandle(mapOf("collectionId" to "@archive_fan")),
            catalogRepository = fakeCatalog,
            favoritesRepository = fakeFavoritesRepository()
        )
        advanceUntilIdle()

        assertTrue(vm.uiState.value.isUserProfile)
        assertEquals(ProfileTab.UPLOADS, vm.uiState.value.activeProfileTab)
        assertEquals(0, favoritesCalls)

        vm.selectProfileTab(ProfileTab.COLLECTIONS)
        advanceUntilIdle()
        assertEquals(ProfileTab.COLLECTIONS, vm.uiState.value.activeProfileTab)
        assertEquals(0, favoritesCalls)

        vm.selectProfileTab(ProfileTab.FAVORITES)
        advanceUntilIdle()
        assertEquals(ProfileTab.FAVORITES, vm.uiState.value.activeProfileTab)
        assertTrue(vm.uiState.value.favoritesLoaded)
        assertEquals(listOf(expectedFav), vm.uiState.value.profileFavorites)
        assertEquals(1, favoritesCalls)

        // Switching back and forth does not refetch favorites unnecessarily
        vm.selectProfileTab(ProfileTab.UPLOADS)
        vm.selectProfileTab(ProfileTab.FAVORITES)
        advanceUntilIdle()
        assertEquals(1, favoritesCalls)
    }

    @Test
    fun `normal collection filters generic and self parent collections`() = runTest {
        val fakeCatalog = fakeCatalogRepository(
            details = ArchiveMediaDetails(
                identifier = "classic_cartoons",
                title = "Classic Cartoons",
                year = null,
                creator = null,
                runtimeFormatted = null,
                cleanSynopsis = "",
                collections = listOf(
                    "movies",
                    "classic_cartoons",
                    "animationandcartoons",
                    "fav-someuser",
                    "users",
                    "feature_films",
                    "opensource_movies"
                ),
                thumbnailUrl = "",
                mediaKind = MediaKind.COLLECTION,
                files = emptyList()
            )
        )

        val vm = CollectionViewModel(
            savedStateHandle = SavedStateHandle(mapOf("collectionId" to "classic_cartoons")),
            catalogRepository = fakeCatalog,
            favoritesRepository = fakeFavoritesRepository()
        )
        advanceUntilIdle()

        assertFalse(vm.uiState.value.isUserProfile)
        assertEquals(
            listOf("animationandcartoons", "feature_films"),
            vm.uiState.value.visibleParentCollections
        )
        assertEquals(
            listOf("animationandcartoons", "feature_films"),
            filterMeaningfulCollections(
                collections = listOf("movies", "classic_cartoons", "animationandcartoons", "ANIMATIONANDCARTOONS", "feature_films"),
                excludeId = "classic_cartoons",
                limit = 3
            )
        )
    }

    @Test
    fun `individual filter clearing removes one criterion while keeping remaining filters active`() = runTest {
        val fakeCatalog = fakeCatalogRepository(
            details = ArchiveMediaDetails(
                identifier = "vhsvault",
                title = "The VHS Vault",
                year = null,
                creator = null,
                runtimeFormatted = null,
                cleanSynopsis = "",
                collections = listOf("movies"),
                thumbnailUrl = "",
                mediaKind = MediaKind.COLLECTION,
                files = emptyList()
            )
        )

        val vm = CollectionViewModel(
            savedStateHandle = SavedStateHandle(mapOf("collectionId" to "vhsvault")),
            catalogRepository = fakeCatalog,
            favoritesRepository = fakeFavoritesRepository()
        )
        advanceUntilIdle()

        vm.onTextFilterChanged("rock")
        vm.selectYearPreset(com.archivestream.tv.domain.model.YearRangePreset.NINETIES)
        vm.onSubjectFilterChanged("music")
        vm.onCreatorFilterChanged("Sony")
        vm.applyFilters()
        advanceUntilIdle()

        assertEquals("rock", vm.uiState.value.textFilter)
        assertEquals(3, vm.uiState.value.filters.activeCount)

        vm.clearTextFilter()
        advanceUntilIdle()
        assertEquals("", vm.uiState.value.textFilter)
        assertEquals(3, vm.uiState.value.filters.activeCount)

        vm.clearSubjectFilter()
        advanceUntilIdle()
        assertEquals("", vm.uiState.value.filters.subject)
        assertEquals("Sony", vm.uiState.value.filters.creator)

        vm.clearCreatorFilter()
        vm.clearYearRange()
        advanceUntilIdle()
        assertEquals(0, vm.uiState.value.filters.activeCount)
        assertFalse(vm.uiState.value.filters.isActive)
    }

    private fun fakeCatalogRepository(
        details: ArchiveMediaDetails,
        onFavorites: (String) -> List<ArchiveMediaSummary> = { emptyList() }
    ) = object : CatalogRepository {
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
            Result.success(details)

        override suspend fun getSimilarItems(identifier: String, fallbackCollection: String?) =
            Result.success(emptyList<ArchiveMediaSummary>())

        override suspend fun getUserPublicFavorites(profileId: String, page: Int, rows: Int) =
            Result.success(onFavorites(profileId))
    }

    private fun fakeFavoritesRepository() = object : FavoritesRepository {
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
}
