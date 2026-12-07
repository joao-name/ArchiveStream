package com.archivestream.tv.ui.screens.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.domain.model.ArchiveMediaSummary
import com.archivestream.tv.domain.model.FavoriteCollection
import com.archivestream.tv.domain.repository.FavoritesRepository
import com.archivestream.tv.domain.repository.PreferencesRepository
import com.archivestream.tv.domain.util.RssUrlBuilder
import com.archivestream.tv.domain.util.isPortugueseLocale
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val favoriteCollections: List<FavoriteCollection> = emptyList(),
    val localFavorites: List<ArchiveMediaSummary> = emptyList(),
    val iaUsername: String = "",
    val publicIaFavorites: List<ArchiveMediaSummary> = emptyList(),
    val isLoadingPublic: Boolean = false,
    val publicError: String? = null
)

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val favoritesRepository: FavoritesRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoritesUiState())
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    init {
        observeFavoriteCollections()
        observeLocalFavorites()
        observePublicAccountFavorites()
    }

    fun togglePinCollectionToHome(collection: FavoriteCollection) {
        viewModelScope.launch {
            favoritesRepository.setCollectionShowOnHome(
                collectionId = collection.collectionId,
                showOnHome = !collection.showOnHome
            )
        }
    }

    fun refreshPublicFavorites() {
        val username = _uiState.value.iaUsername
        if (username.isNotBlank()) {
            loadPublicFavorites(username)
        }
    }

    private fun observeFavoriteCollections() {
        viewModelScope.launch {
            favoritesRepository.observeFavoriteCollections().collectLatest { collections ->
                _uiState.update { it.copy(favoriteCollections = collections) }
            }
        }
    }

    private fun observeLocalFavorites() {
        viewModelScope.launch {
            favoritesRepository.observeLocalFavorites().collectLatest { items ->
                _uiState.update { it.copy(localFavorites = items) }
            }
        }
    }

    private fun observePublicAccountFavorites() {
        viewModelScope.launch {
            preferencesRepository.userPreferences
                .map { it.iaUsername }
                .distinctUntilChanged()
                .collectLatest { username ->
                    _uiState.update { it.copy(iaUsername = username) }
                    if (username.isBlank()) {
                        _uiState.update {
                            it.copy(
                                publicIaFavorites = emptyList(),
                                isLoadingPublic = false,
                                publicError = null
                            )
                        }
                    } else {
                        loadPublicFavorites(username)
                    }
                }
        }
    }

    private fun loadPublicFavorites(username: String) {
        _uiState.update { it.copy(isLoadingPublic = true, publicError = null) }
        viewModelScope.launch {
            favoritesRepository.getPublicUserFavorites(username = username).fold(
                onSuccess = { list ->
                    _uiState.update {
                        it.copy(
                            publicIaFavorites = list,
                            isLoadingPublic = false,
                            publicError = null
                        )
                    }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoadingPublic = false,
                            publicError = err.message
                                ?: if (isPortugueseLocale()) "Erro ao consultar fav-$username" else "Error loading fav-$username"
                        )
                    }
                }
            )
        }
    }
}
