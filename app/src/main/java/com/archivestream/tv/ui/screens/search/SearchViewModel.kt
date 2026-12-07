package com.archivestream.tv.ui.screens.search

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FilterFacetOptions
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.model.YearRangePreset
import com.archivestream.tv.domain.model.extractFilterFacets
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.util.ArchiveLinkParser
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface SearchNavigationEvent {
    data class OpenCollection(val collectionId: String) : SearchNavigationEvent
    data class OpenDetails(val identifier: String) : SearchNavigationEvent
}

data class SearchUiState(
    val query: String = "",
    val collectionsOnly: Boolean = false,
    val selectedPreset: YearRangePreset? = YearRangePreset.ALL,
    val activeYearRange: YearRange = YearRange(),
    val filters: MediaFilterCriteria = MediaFilterCriteria(),
    val availableFacets: FilterFacetOptions = FilterFacetOptions(),
    val results: List<ArchiveMediaSummary> = emptyList(),
    val isLoading: Boolean = false,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val endReached: Boolean = false,
    val hasSearched: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val catalogRepository: CatalogRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    private val _navigationEvents = MutableSharedFlow<SearchNavigationEvent>()
    val navigationEvents: SharedFlow<SearchNavigationEvent> = _navigationEvents.asSharedFlow()

    private var searchDebounceJob: Job? = null

    fun onQueryChanged(newQuery: String) {
        _uiState.update { it.copy(query = newQuery) }
        searchDebounceJob?.cancel()

        val trimmed = newQuery.trim()
        if (ArchiveLinkParser.isArchiveUrl(trimmed)) {
            return
        }

        if (trimmed.length < 2 && !_uiState.value.collectionsOnly && !_uiState.value.activeYearRange.isActive) {
            if (trimmed.isEmpty()) {
                _uiState.update {
                    it.copy(
                        results = emptyList(),
                        isLoading = false,
                        hasSearched = false,
                        errorMessage = null
                    )
                }
            }
            return
        }

        searchDebounceJob = viewModelScope.launch {
            delay(450L)
            executeSearch(trimmed, page = 1)
        }
    }

    fun setCollectionsOnly(collectionsOnly: Boolean) {
        _uiState.update { it.copy(collectionsOnly = collectionsOnly) }
        val state = _uiState.value
        if (collectionsOnly || state.query.trim().isNotEmpty() || state.activeYearRange.isActive) {
            executeSearch(state.query.trim(), page = 1)
        }
    }

    fun selectYearPreset(preset: YearRangePreset) {
        _uiState.update {
            it.copy(
                selectedPreset = preset,
                activeYearRange = preset.range,
                filters = it.filters.copy(yearRange = preset.range)
            )
        }
        val state = _uiState.value
        if (state.query.trim().isNotEmpty() || state.collectionsOnly || state.filters.isActive) {
            executeSearch(state.query.trim(), page = 1)
        }
    }

    fun applyCustomYearRange(range: YearRange) {
        _uiState.update {
            it.copy(
                selectedPreset = null,
                activeYearRange = range,
                filters = it.filters.copy(yearRange = range)
            )
        }
        val state = _uiState.value
        if (state.query.trim().isNotEmpty() || state.collectionsOnly || state.filters.isActive) {
            executeSearch(state.query.trim(), page = 1)
        }
    }

    fun selectMediaKind(kind: MediaKind?) {
        _uiState.update { it.copy(filters = it.filters.copy(mediaKind = kind)) }
        val state = _uiState.value
        if (state.query.trim().isNotEmpty() || state.collectionsOnly || state.filters.isActive) {
            executeSearch(state.query.trim(), page = 1)
        }
    }

    fun selectLanguage(language: String) {
        _uiState.update { it.copy(filters = it.filters.copy(language = language)) }
        val state = _uiState.value
        if (state.query.trim().isNotEmpty() || state.collectionsOnly || state.filters.isActive) {
            executeSearch(state.query.trim(), page = 1)
        }
    }

    fun onCollectionFilterChanged(value: String) {
        _uiState.update { it.copy(filters = it.filters.copy(collection = value)) }
    }

    fun onSubjectFilterChanged(value: String) {
        _uiState.update { it.copy(filters = it.filters.copy(subject = value)) }
    }

    fun onCreatorFilterChanged(value: String) {
        _uiState.update { it.copy(filters = it.filters.copy(creator = value)) }
    }

    fun searchByCreator(creator: String) {
        val cleanCreator = creator.trim()
        if (cleanCreator.isEmpty()) return
        searchDebounceJob?.cancel()
        _uiState.update {
            it.copy(
                query = "",
                collectionsOnly = false,
                selectedPreset = YearRangePreset.ALL,
                activeYearRange = YearRange(),
                filters = MediaFilterCriteria(creator = cleanCreator)
            )
        }
        executeSearch(cleanQuery = "", page = 1)
    }

    fun clearQuery() {
        searchDebounceJob?.cancel()
        _uiState.update { it.copy(query = "") }
        reloadOrResetAfterFilterRemoval()
    }

    fun clearYearRange() {
        _uiState.update {
            it.copy(
                selectedPreset = YearRangePreset.ALL,
                activeYearRange = YearRange(),
                filters = it.filters.copy(yearRange = YearRange())
            )
        }
        reloadOrResetAfterFilterRemoval()
    }

    fun clearCollectionFilter() {
        _uiState.update { it.copy(filters = it.filters.copy(collection = "")) }
        reloadOrResetAfterFilterRemoval()
    }

    fun clearSubjectFilter() {
        _uiState.update { it.copy(filters = it.filters.copy(subject = "")) }
        reloadOrResetAfterFilterRemoval()
    }

    fun clearCreatorFilter() {
        _uiState.update { it.copy(filters = it.filters.copy(creator = "")) }
        reloadOrResetAfterFilterRemoval()
    }

    fun applyQuickExplore(
        query: String = "",
        preset: YearRangePreset? = null,
        collection: String = ""
    ) {
        searchDebounceJob?.cancel()
        val resolvedPreset = preset ?: YearRangePreset.ALL
        val resolvedRange = resolvedPreset.range
        _uiState.update {
            it.copy(
                query = query,
                collectionsOnly = false,
                selectedPreset = resolvedPreset,
                activeYearRange = resolvedRange,
                filters = MediaFilterCriteria(
                    yearRange = resolvedRange,
                    collection = collection
                )
            )
        }
        executeSearch(cleanQuery = query.trim(), page = 1)
    }

    fun clearFilters() {
        _uiState.update {
            it.copy(
                selectedPreset = YearRangePreset.ALL,
                activeYearRange = YearRange(),
                filters = MediaFilterCriteria()
            )
        }
        reloadOrResetAfterFilterRemoval()
    }

    private fun reloadOrResetAfterFilterRemoval() {
        val state = _uiState.value
        val clean = state.query.trim()
        if (clean.isNotEmpty() || state.collectionsOnly || state.filters.isActive) {
            executeSearch(clean, page = 1)
        } else {
            _uiState.update {
                it.copy(
                    results = emptyList(),
                    isLoading = false,
                    hasSearched = false,
                    errorMessage = null
                )
            }
        }
    }

    fun submitImmediateSearch(spokenOrTypedQuery: String = _uiState.value.query) {
        searchDebounceJob?.cancel()
        val trimmed = spokenOrTypedQuery.trim()
        _uiState.update { it.copy(query = spokenOrTypedQuery) }

        val linkId = ArchiveLinkParser.extractIdentifierOrNull(trimmed)
        if (linkId != null) {
            openArchiveLinkById(linkId)
            return
        }

        if (trimmed.isNotEmpty() || _uiState.value.collectionsOnly || _uiState.value.filters.isActive) {
            executeSearch(trimmed, page = 1)
        }
    }

    fun onItemFocused(index: Int) {
        val state = _uiState.value
        if (!state.isLoading &&
            !state.isLoadingMore &&
            !state.endReached &&
            (state.query.trim().isNotEmpty() || state.collectionsOnly || state.filters.isActive) &&
            index >= state.results.size - 6
        ) {
            executeSearch(state.query.trim(), page = state.currentPage + 1)
        }
    }

    private fun openArchiveLinkById(identifier: String) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val detailsResult = catalogRepository.getMovieDetails(identifier)
            _uiState.update { it.copy(isLoading = false) }
            detailsResult.fold(
                onSuccess = { details ->
                    if (details.mediaKind == MediaKind.COLLECTION) {
                        _navigationEvents.emit(SearchNavigationEvent.OpenCollection(details.identifier))
                    } else {
                        _navigationEvents.emit(SearchNavigationEvent.OpenDetails(details.identifier))
                    }
                },
                onFailure = { err ->
                    _uiState.update { it.copy(errorMessage = err.message ?: "Erro ao abrir link") }
                }
            )
        }
    }

    private fun executeSearch(cleanQuery: String, page: Int) {
        val state = _uiState.value
        _uiState.update { prev ->
            if (page == 1) {
                prev.copy(isLoading = true, errorMessage = null, hasSearched = true)
            } else {
                prev.copy(isLoadingMore = true)
            }
        }

        viewModelScope.launch {
            catalogRepository.searchMedia(
                query = cleanQuery,
                page = page,
                rows = PAGE_SIZE,
                yearRange = state.activeYearRange,
                collectionsOnly = state.collectionsOnly,
                filters = state.filters
            ).fold(
                onSuccess = { items -> applySearchSuccess(items, page) },
                onFailure = { err -> applySearchFailure(err, page) }
            )
        }
    }

    private fun applySearchSuccess(items: List<ArchiveMediaSummary>, page: Int) {
        _uiState.update { prev ->
            val combined = if (page == 1) items else (prev.results + items).distinctBy { it.identifier }
            prev.copy(
                results = combined,
                availableFacets = mergeSearchFacets(prev, combined, page),
                isLoading = false,
                isLoadingMore = false,
                currentPage = page,
                endReached = items.size < PAGE_SIZE,
                hasSearched = true,
                errorMessage = null
            )
        }
    }

    private fun mergeSearchFacets(
        prev: SearchUiState,
        combined: List<ArchiveMediaSummary>,
        page: Int
    ): FilterFacetOptions {
        val extracted = extractFilterFacets(combined)
        if (page == 1 && !prev.filters.isActive) return extracted
        return FilterFacetOptions(
            collections = (extracted.collections + prev.availableFacets.collections).distinct().take(12),
            subjects = (extracted.subjects + prev.availableFacets.subjects).distinct().take(12),
            creators = (extracted.creators + prev.availableFacets.creators).distinct().take(12)
        )
    }

    private fun applySearchFailure(err: Throwable, page: Int) {
        _uiState.update { prev ->
            prev.copy(
                isLoading = false,
                isLoadingMore = false,
                errorMessage = if (page == 1) (err.message ?: "Erro de rede") else prev.errorMessage
            )
        }
    }

    private companion object {
        const val PAGE_SIZE = 24
    }
}
