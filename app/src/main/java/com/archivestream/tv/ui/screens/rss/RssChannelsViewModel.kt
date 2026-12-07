package com.archivestream.tv.ui.screens.rss

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.archivestream.tv.R
import com.archivestream.tv.domain.model.RssChannel
import com.archivestream.tv.domain.repository.RssChannelRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SuggestedRssFeed(
    val title: String,
    val badge: String,
    val feedUrl: String,
    @StringRes val titleRes: Int? = null
)

data class RssChannelsUiState(
    val inputUrlOrCollection: String = "",
    val savedChannels: List<RssChannel> = emptyList(),
    val isAdding: Boolean = false,
    val errorMessage: Boolean = false
)

@HiltViewModel
class RssChannelsViewModel @Inject constructor(
    private val rssChannelRepository: RssChannelRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RssChannelsUiState())
    val uiState: StateFlow<RssChannelsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            rssChannelRepository.observeSavedChannels().collectLatest { list ->
                _uiState.update { it.copy(savedChannels = list) }
            }
        }
    }

    fun onInputChanged(value: String) {
        _uiState.update { it.copy(inputUrlOrCollection = value, errorMessage = false) }
    }

    fun addFromInput() {
        val raw = _uiState.value.inputUrlOrCollection.trim()
        if (raw.isEmpty() || _uiState.value.isAdding) return
        addChannelInternal(title = null, urlOrCollection = raw, clearInputOnSuccess = true)
    }

    fun addSuggested(suggestion: SuggestedRssFeed) {
        if (_uiState.value.isAdding) return
        addChannelInternal(
            title = suggestion.title,
            urlOrCollection = suggestion.feedUrl,
            clearInputOnSuccess = false
        )
    }

    fun removeChannel(channelId: Long) {
        viewModelScope.launch {
            rssChannelRepository.removeChannel(channelId)
        }
    }

    private fun addChannelInternal(
        title: String?,
        urlOrCollection: String,
        clearInputOnSuccess: Boolean
    ) {
        _uiState.update { it.copy(isAdding = true, errorMessage = false) }
        viewModelScope.launch {
            rssChannelRepository.addChannel(title, urlOrCollection).fold(
                onSuccess = {
                    _uiState.update { prev ->
                        prev.copy(
                            isAdding = false,
                            inputUrlOrCollection = if (clearInputOnSuccess) "" else prev.inputUrlOrCollection,
                            errorMessage = false
                        )
                    }
                },
                onFailure = {
                    _uiState.update { prev ->
                        prev.copy(isAdding = false, errorMessage = true)
                    }
                }
            )
        }
    }

    companion object {
        val SUGGESTIONS = listOf(
            SuggestedRssFeed(
                title = "Classic Film Noir",
                badge = "FILM_NOIR",
                feedUrl = "https://archive.org/services/collection-rss.php?collection=Film_Noir&mediatype=movies",
                titleRes = R.string.rss_suggestion_film_noir
            ),
            SuggestedRssFeed(
                title = "NASA Audio & Video",
                badge = "NASA",
                feedUrl = "https://archive.org/services/collection-rss.php?collection=nasa&mediatype=movies"
            ),
            SuggestedRssFeed(
                title = "A/V Geeks Educational",
                badge = "AVGEEKS",
                feedUrl = "https://archive.org/services/collection-rss.php?collection=avgeeks&mediatype=movies"
            ),
            SuggestedRssFeed(
                title = "Drive-In & Trailers",
                badge = "TRAILERS",
                feedUrl = "https://archive.org/services/collection-rss.php?collection=movie_trailers&mediatype=movies"
            )
        )
    }
}
