package com.archivestream.tv.ui.screens.search

import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.model.YearRangePreset
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(testDispatcher)

    private val fakeCatalog = object : CatalogRepository {
        var lastQuery: String? = null
        var lastYearRange: YearRange? = null
        var lastCollectionsOnly: Boolean = false

        override suspend fun getCollectionItems(
            collectionId: String,
            displayLabel: String,
            page: Int,
            rows: Int,
            yearRange: YearRange?,
            mediaFilter: MediaKind?,
            textFilter: String?,
            filters: MediaFilterCriteria
        ): Result<List<ArchiveMediaSummary>> = Result.success(emptyList())

        override suspend fun getSubCollections(
            collectionId: String,
            page: Int,
            rows: Int,
            textFilter: String?
        ): Result<List<ArchiveMediaSummary>> = Result.success(emptyList())

        override suspend fun searchMedia(
            query: String,
            page: Int,
            rows: Int,
            yearRange: YearRange?,
            collectionsOnly: Boolean,
            filters: MediaFilterCriteria
        ): Result<List<ArchiveMediaSummary>> {
            lastQuery = query
            lastYearRange = yearRange
            lastCollectionsOnly = collectionsOnly
            return Result.success(
                listOf(
                    ArchiveMediaSummary(
                        identifier = "nosferatu_1922",
                        title = "Nosferatu",
                        year = "1922",
                        cleanSynopsis = "Silent vampire classic.",
                        primaryCollection = "SILENT FILMS",
                        thumbnailUrl = "https://archive.org/services/img/nosferatu_1922"
                    )
                )
            )
        }

        override suspend fun getMovieDetails(
            identifier: String,
            forceRefresh: Boolean
        ): Result<ArchiveMediaDetails> = Result.failure(UnsupportedOperationException())

        override suspend fun getSimilarItems(
            identifier: String,
            fallbackCollection: String?
        ): Result<List<ArchiveMediaSummary>> = Result.success(emptyList())
    }

    @Test
    fun `debounces text search executes immediate search and applies year preset`() = runTest(testDispatcher) {
        val vm = SearchViewModel(fakeCatalog)

        vm.onQueryChanged("nosf")
        advanceTimeBy(200L)
        assertEquals(null, fakeCatalog.lastQuery)

        advanceTimeBy(300L)
        advanceUntilIdle()
        assertEquals("nosf", fakeCatalog.lastQuery)
        assertEquals(1, vm.uiState.value.results.size)

        vm.selectYearPreset(YearRangePreset.EIGHTIES)
        advanceUntilIdle()
        assertEquals(1980, fakeCatalog.lastYearRange?.startYear)
        assertEquals(1989, fakeCatalog.lastYearRange?.endYear)

        vm.submitImmediateSearch("metropolis")
        advanceUntilIdle()
        assertEquals("metropolis", fakeCatalog.lastQuery)
        assertTrue(vm.uiState.value.hasSearched)
    }

    @Test
    fun `activeCount, quick explore and individual filter clearing preserve remaining filters`() = runTest(testDispatcher) {
        assertEquals(0, MediaFilterCriteria().activeCount)
        assertEquals(
            4,
            MediaFilterCriteria(
                yearRange = YearRange(1980, 1989),
                collection = "vhsvault",
                subject = "rock",
                language = "Portuguese"
            ).activeCount
        )

        val vm = SearchViewModel(fakeCatalog)
        vm.applyQuickExplore(query = "concert", preset = YearRangePreset.EIGHTIES, collection = "saturdaymorningcartoons")
        advanceUntilIdle()

        assertTrue(vm.uiState.value.hasSearched)
        assertEquals("concert", vm.uiState.value.query)
        assertEquals(YearRangePreset.EIGHTIES, vm.uiState.value.selectedPreset)
        assertEquals("saturdaymorningcartoons", vm.uiState.value.filters.collection)

        vm.onSubjectFilterChanged("live")
        vm.onCreatorFilterChanged("MTV")
        vm.submitImmediateSearch()
        advanceUntilIdle()
        assertEquals(4, vm.uiState.value.filters.activeCount)

        vm.clearCollectionFilter()
        advanceUntilIdle()
        assertEquals("", vm.uiState.value.filters.collection)
        assertEquals("live", vm.uiState.value.filters.subject)

        vm.clearSubjectFilter()
        vm.clearCreatorFilter()
        vm.clearYearRange()
        advanceUntilIdle()
        assertEquals(0, vm.uiState.value.filters.activeCount)
        assertTrue(vm.uiState.value.hasSearched) // query "concert" is still active

        vm.clearQuery()
        advanceUntilIdle()
        assertEquals("", vm.uiState.value.query)
        assertFalse(vm.uiState.value.hasSearched)
        assertTrue(vm.uiState.value.results.isEmpty())
    }
}
