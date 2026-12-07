package com.archivestream.tv.ui.screens.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.domain.model.ArchiveMediaDetails
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.MediaKind
import com.archivestream.tv.domain.model.PlaybackHistoryItem
import com.archivestream.tv.domain.model.StreamSelectionResult
import com.archivestream.tv.domain.model.SubtitlePreference
import com.archivestream.tv.domain.repository.CatalogRepository
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PlaybackHistoryRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.usecase.StreamSelector
import com.archivestream.tv.domain.util.ArchiveMetadataSanitizer
import com.archivestream.tv.domain.util.RssUrlBuilder
import com.archivestream.tv.domain.util.isPortugueseLocale
import com.archivestream.tv.domain.util.resolveSystemLanguageCode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DetailsNavigationEvent {
    data class RedirectToCollection(val collectionId: String) : DetailsNavigationEvent
}

data class DetailsUiState(
    val identifier: String = "",
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    val details: ArchiveMediaDetails? = null,
    val streamSelection: StreamSelectionResult? = null,
    val savedProgress: PlaybackHistoryItem? = null,
    val similarItems: List<ArchiveMediaSummary> = emptyList(),
    val isFavorite: Boolean = false
)

@HiltViewModel
class DetailsViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val catalogRepository: CatalogRepository,
    private val favoritesRepository: FavoritesRepository,
    private val preferencesRepository: PreferencesRepository,
    private val playbackHistoryRepository: PlaybackHistoryRepository,
    private val streamSelector: StreamSelector
) : ViewModel() {

    private val identifier: String = checkNotNull(savedStateHandle["identifier"])

    private val _uiState = MutableStateFlow(
        DetailsUiState(identifier = identifier)
    )
    val uiState: StateFlow<DetailsUiState> = _uiState.asStateFlow()

    private val _navigationEvents = Channel<DetailsNavigationEvent>(Channel.BUFFERED)
    val navigationEvents: Flow<DetailsNavigationEvent> = _navigationEvents.receiveAsFlow()

    init {
        observeFavoriteStatus()
        loadDetails()
    }

    fun retry() {
        loadDetails(forceRefresh = true)
    }

    fun toggleFavorite() {
        val details = _uiState.value.details ?: return
        val primaryCol = details.collections.firstOrNull {
            !it.equals("movies", ignoreCase = true) && !it.equals("audio", ignoreCase = true)
        } ?: details.collections.firstOrNull() ?: "archive.org"

        viewModelScope.launch {
            favoritesRepository.toggleLocalFavorite(
                ArchiveMediaSummary(
                    identifier = details.identifier,
                    title = details.title,
                    year = details.year,
                    cleanSynopsis = details.cleanSynopsis,
                    primaryCollection = ArchiveMetadataSanitizer.humanizeCollectionLabel(primaryCol),
                    thumbnailUrl = details.thumbnailUrl,
                    mediaKind = details.mediaKind
                )
            )
        }
    }

    private fun observeFavoriteStatus() {
        viewModelScope.launch {
            favoritesRepository.observeIsFavorite(identifier).collectLatest { fav ->
                _uiState.update { it.copy(isFavorite = fav) }
            }
        }
    }

    private fun loadDetails(forceRefresh: Boolean = false) {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val prefs = preferencesRepository.userPreferences.first()
            val detailsDeferred = async {
                catalogRepository.getMovieDetails(identifier, forceRefresh = forceRefresh)
            }
            val result = detailsDeferred.await()

            result.fold(
                onSuccess = { details ->
                    // Se o item for uma collection ou sub-collection, nunca tenta reproduzir:
                    // redireciona automaticamente para a CollectionScreen para listar seus arquivos.
                    if (details.mediaKind == MediaKind.COLLECTION) {
                        _navigationEvents.send(DetailsNavigationEvent.RedirectToCollection(details.identifier))
                        return@launch
                    }

                    val selection = streamSelector.select(
                        identifier = details.identifier,
                        files = details.files,
                        preferredQuality = prefs.preferredQuality,
                        subtitlePreference = SubtitlePreference.OFF,
                        mediaKindHint = details.mediaKind,
                        preferredLanguageCode = resolveSystemLanguageCode(languageOverride = prefs.appLanguage)
                    )
                    val primaryCol = details.collections.firstOrNull {
                        !it.equals("movies", ignoreCase = true) && !it.equals("audio", ignoreCase = true)
                    }

                    val savedProgress = playbackHistoryRepository.getProgress(details.identifier)

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            details = details,
                            streamSelection = selection,
                            savedProgress = savedProgress,
                            errorMessage = null
                        )
                    }

                    val similar = catalogRepository.getSimilarItems(
                        identifier = details.identifier,
                        fallbackCollection = primaryCol
                    ).getOrNull().orEmpty()
                    _uiState.update { it.copy(similarItems = similar) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message
                                ?: if (isPortugueseLocale()) "Erro de conexão" else "Connection error"
                        )
                    }
                }
            )
        }
    }
}
