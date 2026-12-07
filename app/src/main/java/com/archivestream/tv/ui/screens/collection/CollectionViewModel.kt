package com.archivestream.tv.ui.screens.collection

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.model.FilterFacetOptions
import com.archivestream.tv.domain.model.MediaFilterCriteria
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.YearRange
import com.archivestream.tv.domain.model.YearRangePreset
import com.archivestream.tv.domain.model.extractFilterFacets
import com.archivestream.tv.domain.model.filterMeaningfulCollections
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import com.archivestream.tv.domain.util.RssUrlBuilder
import com.archivestream.tv.domain.util.isPortugueseLocale
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class CollectionViewMode {
    GRID,
    PLAYLIST
}

enum class ProfileTab {
    UPLOADS,
    COLLECTIONS,
    FAVORITES
}

data class CollectionUiState(
    val collectionId: String = "",
    val title: String = "",
    val description: String = "",
    val thumbnailUrl: String = "",
    val isUserProfile: Boolean = false,
    val activeProfileTab: ProfileTab = ProfileTab.UPLOADS,
    val profileFavorites: List<ArchiveMediaSummary> = emptyList(),
    val isLoadingFavorites: Boolean = false,
    val favoritesLoaded: Boolean = false,
    val uploaderProfileId: String? = null,
    val uploaderDisplayName: String? = null,
    val parentCollections: List<String> = emptyList(),
    val subCollections: List<ArchiveMediaSummary> = emptyList(),
    val items: List<ArchiveMediaSummary> = emptyList(),
    val viewMode: CollectionViewMode = CollectionViewMode.PLAYLIST,
    val selectedPreset: YearRangePreset? = YearRangePreset.ALL,
    val activeYearRange: YearRange = YearRange(),
    val filters: MediaFilterCriteria = MediaFilterCriteria(),
    val availableFacets: FilterFacetOptions = FilterFacetOptions(),
    val textFilter: String = "",
    val isFavorite: Boolean = false,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val currentPage: Int = 1,
    val endReached: Boolean = false,
    val errorMessage: String? = null
) {
    val visibleParentCollections: List<String>
        get() = filterMeaningfulCollections(
            collections = parentCollections,
            excludeId = collectionId,
            limit = 4
        )
}

@HiltViewModel
class CollectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val favoritesRepository: FavoritesRepository
) : ViewModel() {

    private val collectionId: String = checkNotNull(savedStateHandle["collectionId"])

    private val isProfileId: Boolean =
        collectionId.startsWith("@") ||
            collectionId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true)

    private val _uiState = MutableStateFlow(
        CollectionUiState(
            collectionId = collectionId,
            isUserProfile = isProfileId,
            title = if (collectionId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true)) {
                val handle = ArchiveMediaDetails.formatUploaderDisplayName(collectionId) ?: collectionId
                if (isPortugueseLocale()) "Uploads de $handle" else "Uploads by $handle"
            } else {
                ArchiveMetadataSanitizer.humanizeCollectionLabel(collectionId)
            },
            thumbnailUrl = if (collectionId.startsWith(ArchiveMediaDetails.UPLOADER_PREFIX, ignoreCase = true)) {
                ""
            } else {
                ArchiveMetadataSanitizer.buildThumbnailUrl(collectionId)
            }
        )
    )
    val uiState: StateFlow<CollectionUiState> = _uiState.asStateFlow()

    private var filterDebounceJob: Job? = null

    init {
        observeFavoriteCollection()
        loadCollectionInitial()
    }

    fun selectProfileTab(tab: ProfileTab) {
        if (!_uiState.value.isUserProfile) return
        _uiState.update { it.copy(activeProfileTab = tab) }
        if (tab == ProfileTab.FAVORITES && !_uiState.value.favoritesLoaded && !_uiState.value.isLoadingFavorites) {
            loadProfileFavorites()
        }
    }

    private fun loadProfileFavorites() {
        _uiState.update { it.copy(isLoadingFavorites = true) }
        viewModelScope.launch {
            val result = catalogRepository.getUserPublicFavorites(collectionId, page = 1, rows = PAGE_SIZE)
            result.fold(
                onSuccess = { favs ->
                    _uiState.update {
                        it.copy(
                            profileFavorites = favs,
                            isLoadingFavorites = false,
                            favoritesLoaded = true
                        )
                    }
                },
                onFailure = {
                    _uiState.update {
                        it.copy(
                            isLoadingFavorites = false,
                            favoritesLoaded = true
                        )
                    }
                }
            )
        }
    }

    fun toggleViewMode() {
        _uiState.update {
            val next = if (it.viewMode == CollectionViewMode.GRID) {
                CollectionViewMode.PLAYLIST
            } else {
                CollectionViewMode.GRID
            }
            it.copy(viewMode = next)
        }
    }

    fun toggleFavoriteCollection() {
        val state = _uiState.value
        viewModelScope.launch {
            favoritesRepository.toggleFavoriteCollection(
                FavoriteCollection(
                    collectionId = state.collectionId,
                    title = state.title,
                    description = state.description,
                    thumbnailUrl = state.thumbnailUrl,
                    showOnHome = true
                )
            )
        }
    }

    fun onTextFilterChanged(value: String) {
        _uiState.update { it.copy(textFilter = value) }
        filterDebounceJob?.cancel()
        filterDebounceJob = viewModelScope.launch {
            delay(420L)
            reloadSubAndItems()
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
        reloadItemsOnly(page = 1)
    }

    fun applyCustomYearRange(range: YearRange) {
        _uiState.update {
            it.copy(
                selectedPreset = null,
                activeYearRange = range,
                filters = it.filters.copy(yearRange = range)
            )
        }
        reloadItemsOnly(page = 1)
    }

    fun selectMediaKind(kind: MediaKind?) {
        _uiState.update { it.copy(filters = it.filters.copy(mediaKind = kind)) }
        reloadItemsOnly(page = 1)
    }

    fun selectLanguage(language: String) {
        _uiState.update { it.copy(filters = it.filters.copy(language = language)) }
        reloadItemsOnly(page = 1)
    }

    fun onSubjectFilterChanged(value: String) {
        _uiState.update { it.copy(filters = it.filters.copy(subject = value)) }
    }

    fun onCreatorFilterChanged(value: String) {
        _uiState.update { it.copy(filters = it.filters.copy(creator = value)) }
    }

    fun clearTextFilter() {
        filterDebounceJob?.cancel()
        _uiState.update { it.copy(textFilter = "") }
        reloadSubAndItems()
    }

    fun clearYearRange() {
        _uiState.update {
            it.copy(
                selectedPreset = YearRangePreset.ALL,
                activeYearRange = YearRange(),
                filters = it.filters.copy(yearRange = YearRange())
            )
        }
        reloadItemsOnly(page = 1)
    }

    fun clearSubjectFilter() {
        _uiState.update { it.copy(filters = it.filters.copy(subject = "")) }
        reloadItemsOnly(page = 1)
    }

    fun clearCreatorFilter() {
        _uiState.update { it.copy(filters = it.filters.copy(creator = "")) }
        reloadItemsOnly(page = 1)
    }

    fun applyFilters() {
        reloadItemsOnly(page = 1)
    }

    fun onItemFocused(index: Int) {
        val state = _uiState.value
        if (!state.isLoading &&
            !state.isLoadingMore &&
            !state.endReached &&
            index >= state.items.size - 6
        ) {
            reloadItemsOnly(page = state.currentPage + 1)
        }
    }

    fun retry() {
        loadCollectionInitial()
    }

    fun clearFilters() {
        filterDebounceJob?.cancel()
        _uiState.update {
            it.copy(
                textFilter = "",
                selectedPreset = YearRangePreset.ALL,
                activeYearRange = YearRange(),
                filters = MediaFilterCriteria()
            )
        }
        reloadSubAndItems()
    }

    private fun observeFavoriteCollection() {
        viewModelScope.launch {
            favoritesRepository.observeIsCollectionFavorite(collectionId).collectLatest { fav ->
                _uiState.update { it.copy(isFavorite = fav) }
            }
        }
    }

    private fun loadCollectionInitial() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val metaDeferred = async { catalogRepository.getMovieDetails(collectionId) }
            val subDeferred = async { catalogRepository.getSubCollections(collectionId, page = 1, rows = 24) }
            val itemsDeferred = async {
                catalogRepository.getCollectionItems(
                    collectionId = collectionId,
                    displayLabel = _uiState.value.title,
                    page = 1,
                    rows = PAGE_SIZE,
                    yearRange = _uiState.value.activeYearRange
                )
            }

            val meta = metaDeferred.await().getOrNull()
            val subs = subDeferred.await().getOrNull().orEmpty()
            val itemsResult = itemsDeferred.await()

            val resolvedTitle = meta?.title?.takeIf { it.isNotBlank() } ?: _uiState.value.title
            _uiState.update { prev ->
                val items = itemsResult.getOrNull().orEmpty()
                prev.copy(
                    title = resolvedTitle,
                    description = meta?.cleanSynopsis.orEmpty(),
                    uploaderProfileId = meta?.uploaderProfileId,
                    uploaderDisplayName = meta?.uploaderDisplayName,
                    parentCollections = meta?.collections.orEmpty(),
                    subCollections = subs,
                    items = items,
                    availableFacets = extractFilterFacets(items),
                    isLoading = false,
                    currentPage = 1,
                    endReached = items.size < PAGE_SIZE,
                    errorMessage = if (itemsResult.isFailure && subs.isEmpty()) {
                        itemsResult.exceptionOrNull()?.message
                            ?: if (isPortugueseLocale()) "Erro de rede" else "Network error"
                    } else {
                        null
                    }
                )
            }
        }
    }

    private fun reloadSubAndItems() {
        val state = _uiState.value
        val filter = state.textFilter.trim().takeIf { it.isNotEmpty() }
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val subDeferred = async {
                catalogRepository.getSubCollections(collectionId, page = 1, rows = 24, textFilter = filter)
            }
            val itemsDeferred = async {
                catalogRepository.getCollectionItems(
                    collectionId = collectionId,
                    displayLabel = state.title,
                    page = 1,
                    rows = PAGE_SIZE,
                    yearRange = state.activeYearRange,
                    textFilter = filter,
                    filters = state.filters
                )
            }
            val subs = subDeferred.await().getOrNull().orEmpty()
            val itemsResult = itemsDeferred.await()
            _uiState.update { prev ->
                val items = itemsResult.getOrNull().orEmpty()
                prev.copy(
                    subCollections = subs,
                    items = items,
                    availableFacets = extractFilterFacets(items),
                    isLoading = false,
                    currentPage = 1,
                    endReached = items.size < PAGE_SIZE,
                    errorMessage = itemsResult.exceptionOrNull()?.message
                )
            }
        }
    }

    private fun reloadItemsOnly(page: Int) {
        val state = _uiState.value
        val filter = state.textFilter.trim().takeIf { it.isNotEmpty() }
        _uiState.update { prev ->
            if (page == 1) prev.copy(isLoading = true, errorMessage = null)
            else prev.copy(isLoadingMore = true)
        }
        viewModelScope.launch {
            catalogRepository.getCollectionItems(
                collectionId = collectionId,
                displayLabel = state.title,
                page = page,
                rows = PAGE_SIZE,
                yearRange = state.activeYearRange,
                textFilter = filter,
                filters = state.filters
            ).fold(
                onSuccess = { loaded -> applyItemsReloadSuccess(loaded, page) },
                onFailure = { err -> applyItemsReloadFailure(err, page) }
            )
        }
    }

    private fun applyItemsReloadSuccess(loaded: List<ArchiveMediaSummary>, page: Int) {
        _uiState.update { prev ->
            val merged = if (page == 1) loaded else (prev.items + loaded).distinctBy { it.identifier }
            prev.copy(
                items = merged,
                availableFacets = mergeCollectionFacets(prev, merged),
                isLoading = false,
                isLoadingMore = false,
                currentPage = page,
                endReached = loaded.size < PAGE_SIZE,
                errorMessage = null
            )
        }
    }

    private fun mergeCollectionFacets(
        prev: CollectionUiState,
        merged: List<ArchiveMediaSummary>
    ): FilterFacetOptions {
        val fresh = extractFilterFacets(merged)
        return FilterFacetOptions(
            collections = (fresh.collections + prev.availableFacets.collections).distinct().take(12),
            subjects = (fresh.subjects + prev.availableFacets.subjects).distinct().take(12),
            creators = (fresh.creators + prev.availableFacets.creators).distinct().take(12)
        )
    }

    private fun applyItemsReloadFailure(err: Throwable, page: Int) {
        _uiState.update { prev ->
            prev.copy(
                isLoading = false,
                isLoadingMore = false,
                errorMessage = if (page == 1) err.message else prev.errorMessage
            )
        }
    }

    private companion object {
        const val PAGE_SIZE = 24
    }
}
